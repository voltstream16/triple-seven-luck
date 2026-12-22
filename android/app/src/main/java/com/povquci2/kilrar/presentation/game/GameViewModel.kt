package com.povquci2.kilrar.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.domain.model.Glyph
import com.povquci2.kilrar.domain.model.Lane
import com.povquci2.kilrar.domain.model.LevelNode
import com.povquci2.kilrar.domain.model.MissionProgress
import com.povquci2.kilrar.domain.model.RoundRecord
import com.povquci2.kilrar.domain.repository.MissionRepository
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.repository.SettingsRepository
import com.povquci2.kilrar.domain.usecase.DrawGatesUseCase
import com.povquci2.kilrar.domain.usecase.EvaluateStageUseCase
import com.povquci2.kilrar.domain.usecase.LevelTable
import com.povquci2.kilrar.domain.usecase.ScoreRoundUseCase
import com.povquci2.kilrar.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val missionRepository: MissionRepository,
    private val settingsRepository: SettingsRepository,
    private val drawGates: DrawGatesUseCase,
    private val scoreRound: ScoreRoundUseCase,
    private val evaluateStage: EvaluateStageUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var random: Random = Random(1)
    private var node: LevelNode = LevelTable.node(1)
    private var rolls: List<Int> = emptyList()
    private val records = mutableListOf<RoundRecord>()
    private var missionState: List<MissionProgress> = emptyList()
    private var missionStart: List<MissionProgress> = emptyList()
    private var bestStreak = 0
    private var attempt = 0
    private var stageActive = false
    private var backstopFired = false
    private var staggerMs = 450L
    private var transmitJob: Job? = null
    private var backstopJob: Job? = null

    fun prepareStage(nodeId: Int) {
        applySettings()
        if (stageActive && _state.value.nodeId == nodeId) {
            armBackstop(backstopDelay())
            return
        }
        beginStage(nodeId)
    }

    fun applySettings() {
        val settings = settingsRepository.load()
        staggerMs = if (settings.reducedMotion) {
            GameConfig.REDUCED_MOTION_STAGGER_MS
        } else {
            settings.gateSpeed.staggerMs
        }
        _state.update {
            it.copy(
                glyphLabels = settings.glyphLabels,
                highContrast = settings.highContrast,
                reducedMotion = settings.reducedMotion
            )
        }
    }

    private fun beginStage(nodeId: Int) {
        transmitJob?.cancel()
        backstopJob?.cancel()
        backstopJob = null
        node = LevelTable.node(nodeId)
        attempt += 1
        random = Random(evaluateStage.reachableSeed(node, attempt))
        records.clear()
        bestStreak = 0
        backstopFired = false
        stageActive = true
        missionState = missionRepository.progress()
        missionStart = missionState
        progressRepository.setCurrentNode(nodeId)
        var credits = progressRepository.credits()
        var restored = false
        if (credits < GameConfig.STAKE) {
            credits = GameConfig.SOFT_RESET_CREDITS
            progressRepository.setCredits(credits)
            restored = true
        }
        val settings = settingsRepository.load()
        staggerMs = if (settings.reducedMotion) {
            GameConfig.REDUCED_MOTION_STAGGER_MS
        } else {
            settings.gateSpeed.staggerMs
        }
        val active = Glyph.entries.take(node.glyphCount)
        rolls = drawGates.rollRound(random)
        _state.value = GameUiState(
            nodeId = nodeId,
            round = 1,
            activeGlyphs = active,
            prediction = List(3) { index -> active[index % active.size] },
            lane = Lane.AXIS,
            credits = credits,
            target = node.target,
            fusesLeft = GameConfig.FUSES_PER_STAGE,
            glyphLabels = settings.glyphLabels,
            highContrast = settings.highContrast,
            reducedMotion = settings.reducedMotion,
            reserveRestored = restored
        )
        armBackstop(GameConfig.IDLE_BACKSTOP_MS)
    }

    fun cycleSlot(index: Int) {
        val current = _state.value
        if (current.phase != GamePhase.READY || current.paused || current.finished) return
        val active = current.activeGlyphs
        if (active.isEmpty()) return
        val next = active[(active.indexOf(current.prediction[index]) + 1) % active.size]
        val updated = current.prediction.toMutableList()
        updated[index] = next
        _state.update { it.copy(prediction = updated, autoTransmit = false) }
        refreshScanPreview()
        armBackstop(backstopDelay())
    }

    fun selectLane(lane: Lane) {
        val current = _state.value
        if (current.phase != GamePhase.READY || current.paused || current.finished) return
        if (current.lane == lane) return
        _state.update { it.copy(lane = lane, autoTransmit = false) }
        refreshScanPreview()
        armBackstop(backstopDelay())
    }

    fun useScan(gate: Int) {
        val current = _state.value
        if (!current.scanAvailable || current.phase != GamePhase.READY) return
        if (current.paused || current.finished) return
        _state.update { it.copy(scanAvailable = false, scanGate = gate, autoTransmit = false) }
        refreshScanPreview()
        armBackstop(backstopDelay())
    }

    private fun refreshScanPreview() {
        val current = _state.value
        if (current.scanGate < 0) return
        val preview = drawGates.resolveGate(
            gate = current.scanGate,
            rolls = rolls,
            active = current.activeGlyphs,
            prediction = current.prediction,
            lane = current.lane,
            overdrive = current.overdrive
        )
        _state.update { it.copy(scanPreview = preview) }
    }

    fun transmit() {
        val current = _state.value
        if (current.phase != GamePhase.READY || current.paused || current.finished) return
        if (!stageActive) return
        backstopJob?.cancel()
        backstopJob = null
        val lane = current.lane
        val prediction = current.prediction
        val overdrive = current.overdrive
        val locked = drawGates(rolls, current.activeGlyphs, prediction, lane, overdrive)
        val stake = GameConfig.STAKE
        _state.update {
            it.copy(
                phase = GamePhase.TRANSMITTING,
                credits = (it.credits - stake).coerceAtLeast(0),
                locked = listOf(null, null, null),
                matched = listOf(false, false, false),
                lastDelta = 0
            )
        }
        transmitJob = viewModelScope.launch {
            for (gate in locked.indices) {
                delay(staggerMs)
                _state.update { snapshot ->
                    val next = snapshot.locked.toMutableList()
                    next[gate] = locked[gate]
                    snapshot.copy(locked = next)
                }
            }
            delay(GameConfig.REVEAL_MS)
            resolveRound(locked, prediction, lane, overdrive)
        }
    }

    private suspend fun resolveRound(
        locked: List<Glyph>,
        prediction: List<Glyph>,
        lane: Lane,
        overdrive: Boolean
    ) {
        val score = scoreRound(prediction, locked, lane, overdrive)
        val matched = locked.indices.map { prediction.getOrNull(it) == locked[it] }
        val previous = _state.value
        val nextStreak = when {
            overdrive -> 0
            score.matches > 0 -> min(previous.streak + 1, GameConfig.STREAK_TARGET)
            else -> 0
        }
        if (nextStreak > bestStreak) bestStreak = nextStreak
        val fuses = if (score.matches == 0) previous.fusesLeft - 1 else previous.fusesLeft
        val record = RoundRecord(
            round = previous.round,
            prediction = prediction,
            locked = locked,
            lane = lane,
            matches = score.matches,
            credits = score.credits,
            overdrive = overdrive
        )
        records.add(record)
        missionState = updateMissions.afterRound(missionState, record, nextStreak)
        missionRepository.save(missionState)
        val credits = previous.credits + score.credits
        progressRepository.setCredits(credits)
        _state.update {
            it.copy(
                phase = GamePhase.RESOLVED,
                matched = matched,
                credits = credits,
                banked = records.sumOf { entry -> entry.credits },
                streak = nextStreak,
                overdrive = nextStreak >= GameConfig.STREAK_TARGET,
                fusesLeft = fuses,
                lastDelta = score.credits
            )
        }
        delay(GameConfig.MATCH_FLASH_MS.toLong() + 500L)
        val lastRound = previous.round >= GameConfig.ROUNDS_PER_STAGE || fuses <= 0
        if (lastRound) {
            delay(GameConfig.STAGE_END_DELAY_MS)
            finishStage(fuses)
            return
        }
        rolls = drawGates.rollRound(random)
        _state.update {
            it.copy(
                phase = GamePhase.READY,
                round = it.round + 1,
                locked = listOf(null, null, null),
                matched = listOf(false, false, false),
                scanGate = -1,
                scanPreview = null,
                autoTransmit = false
            )
        }
        armBackstop(backstopDelay())
    }

    private fun finishStage(fusesLeft: Int) {
        if (!stageActive) return
        stageActive = false
        backstopJob?.cancel()
        backstopJob = null
        val banked = records.sumOf { it.credits }
        val cleared = banked >= node.target
        val decodedBefore = progressRepository.decodedCards()
        val decodedCard = if (cleared) node.cardId else 0
        val decodedCount =
            if (decodedCard > 0) (decodedBefore + decodedCard).size else decodedBefore.size
        missionState = updateMissions.afterStage(
            current = missionState,
            banked = banked,
            cleared = cleared,
            fusesLeft = fusesLeft,
            decodedCards = decodedCount
        )
        missionRepository.save(missionState)
        val missionCleared =
            updateMissions.newlyCompleted(missionStart, missionState, SampleData.missions)
        val unlocked = if (cleared) {
            min(node.id + 1, GameConfig.NODE_COUNT)
        } else {
            progressRepository.unlockedNode()
        }
        val outcome = evaluateStage.outcome(
            node = node,
            rounds = records.toList(),
            fusesLeft = fusesLeft,
            bestStreak = bestStreak,
            credits = _state.value.credits,
            unlockedNode = unlocked,
            decodedCard = decodedCard,
            missionCleared = missionCleared
        )
        progressRepository.storeOutcome(outcome)
        progressRepository.setCurrentNode(if (cleared) unlocked else node.id)
        _state.update { it.copy(finished = true, phase = GamePhase.READY, banked = banked) }
        _events.trySend(GameEvent.StageFinished)
    }

    fun pauseCircuit() {
        if (_state.value.phase != GamePhase.READY) return
        backstopJob?.cancel()
        backstopJob = null
        _state.update { it.copy(paused = true) }
    }

    fun resumeCircuit() {
        _state.update { it.copy(paused = false) }
        armBackstop(backstopDelay())
    }

    fun quitCircuit() {
        _state.update { it.copy(paused = false) }
        transmitJob?.cancel()
        finishStage(_state.value.fusesLeft)
    }

    fun suspendCircuit() {
        backstopJob?.cancel()
        backstopJob = null
        transmitJob?.cancel()
        transmitJob = null
        if (_state.value.phase == GamePhase.TRANSMITTING) {
            _state.update {
                it.copy(
                    phase = GamePhase.READY,
                    locked = listOf(null, null, null),
                    matched = listOf(false, false, false)
                )
            }
        }
    }

    private fun backstopDelay(): Long =
        if (backstopFired) GameConfig.IDLE_BACKSTOP_REPEAT_MS else GameConfig.IDLE_BACKSTOP_MS

    private fun armBackstop(waitMs: Long) {
        backstopJob?.cancel()
        if (!stageActive) {
            backstopJob = null
            return
        }
        backstopJob = viewModelScope.launch {
            delay(waitMs)
            backstopJob = null
            val snapshot = _state.value
            if (snapshot.phase == GamePhase.READY && !snapshot.paused && stageActive) {
                backstopFired = true
                _state.update { it.copy(autoTransmit = true) }
                transmit()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        backstopJob?.cancel()
        transmitJob?.cancel()
    }
}
