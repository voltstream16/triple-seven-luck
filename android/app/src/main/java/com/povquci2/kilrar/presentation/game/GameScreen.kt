package com.povquci2.kilrar.presentation.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.core.di.AppViewModelFactory
import com.povquci2.kilrar.core.theme.CircuitBase
import com.povquci2.kilrar.core.theme.CircuitDeep
import com.povquci2.kilrar.core.theme.CircuitGold
import com.povquci2.kilrar.core.theme.CircuitLine
import com.povquci2.kilrar.core.theme.CircuitRaised
import com.povquci2.kilrar.core.theme.MonoNumeric
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.NeonMagentaDeep
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.GlyphTile
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.MeterStrip
import com.povquci2.kilrar.core.ui.PrimaryButton
import com.povquci2.kilrar.core.ui.formatCredits
import com.povquci2.kilrar.core.ui.glyphAccent
import com.povquci2.kilrar.core.ui.glyphLabel
import com.povquci2.kilrar.domain.model.Lane
import com.povquci2.kilrar.presentation.dialog.PauseDialog

@Composable
fun GameRoute(
    nodeId: Int,
    onStageFinished: () -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(nodeId) {
        gameViewModel.prepareStage(nodeId)
    }
    LaunchedEffect(gameViewModel) {
        gameViewModel.events.collect { event ->
            when (event) {
                GameEvent.StageFinished -> onStageFinished()
            }
        }
    }
    DisposableEffect(nodeId) {
        onDispose { gameViewModel.suspendCircuit() }
    }
    GameScreen(
        state = state,
        onSlot = gameViewModel::cycleSlot,
        onLane = gameViewModel::selectLane,
        onScan = gameViewModel::useScan,
        onTransmit = gameViewModel::transmit,
        onPause = gameViewModel::pauseCircuit,
        onResume = gameViewModel::resumeCircuit,
        onQuit = gameViewModel::quitCircuit,
        onMenu = onMenu
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onSlot: (Int) -> Unit,
    onLane: (Lane) -> Unit,
    onScan: (Int) -> Unit,
    onTransmit: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    onMenu: () -> Unit
) {
    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.92f),
                CircuitDeep.copy(alpha = 0.72f),
                CircuitBase.copy(alpha = 0.90f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            GameHeader(state = state, onMenu = onMenu, onPause = onPause)
            Spacer(modifier = Modifier.height(6.dp))
            ControlHint()
            Spacer(modifier = Modifier.height(8.dp))
            GateBoard(state = state, onScan = onScan)
            Spacer(modifier = Modifier.height(8.dp))
            PredictionRow(state = state, onSlot = onSlot)
            Spacer(modifier = Modifier.height(8.dp))
            PaytableCard(lane = state.lane)
            Spacer(modifier = Modifier.height(8.dp))
            LaneRow(state = state, onLane = onLane)
            Spacer(modifier = Modifier.height(8.dp))
            StreakStrip(state = state)
            Spacer(modifier = Modifier.weight(1f))
            if (state.autoTransmit) {
                Text(
                    text = stringResource(R.string.auto_transmit),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = CircuitGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            PrimaryButton(
                label = stringResource(R.string.go),
                onClick = onTransmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.phase == GamePhase.READY && !state.finished,
                buttonHeight = 76.dp,
                labelSize = 22.sp,
                labelSpacing = 6.sp,
                gradient = if (state.overdrive) {
                    listOf(NeonMagenta, CircuitGold)
                } else {
                    listOf(NeonMagenta, NeonMagentaDeep)
                },
                stateLabel = if (state.phase == GamePhase.READY) {
                    null
                } else {
                    stringResource(R.string.desc_transmitting)
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
    if (state.paused) {
        PauseDialog(
            round = state.round,
            totalRounds = GameConfig.ROUNDS_PER_STAGE,
            banked = state.banked,
            fusesLeft = state.fusesLeft,
            onResume = onResume,
            onQuit = onQuit
        )
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    val credits by animateIntAsState(
        targetValue = state.credits,
        animationSpec = tween(GameConfig.CREDIT_TICK_MS),
        label = "credits"
    )
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GlyphButton(
            art = R.drawable.icon_home,
            description = stringResource(R.string.desc_back_home),
            onClick = onMenu
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(
                    R.string.game_round,
                    state.round,
                    GameConfig.ROUNDS_PER_STAGE
                ),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 16.sp,
                color = TextPrimary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Text(
                text = stringResource(R.string.game_node, state.nodeId),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextSecondary
            )
            Text(
                text = stringResource(R.string.game_credits, formatCredits(credits)),
                style = MonoNumeric,
                fontSize = 13.sp,
                color = CircuitGold
            )
        }
        GlyphButton(
            art = R.drawable.icon_pause,
            description = stringResource(R.string.desc_pause),
            onClick = onPause
        )
    }
}

@Composable
private fun GlyphButton(
    art: Int,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CutCornerShape(10.dp))
            .background(CircuitRaised.copy(alpha = 0.7f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(art),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun ControlHint() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CircuitLine))
        Text(
            text = stringResource(R.string.game_hint),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CircuitLine))
    }
}

@Composable
private fun GateBoard(
    state: GameUiState,
    onScan: (Int) -> Unit
) {
    val labels = listOf(
        stringResource(R.string.gate_one),
        stringResource(R.string.gate_two),
        stringResource(R.string.gate_three)
    )
    Row(
        modifier = Modifier.fillMaxWidth().height(146.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (gate in 0..2) {
            val boosted = gate == state.lane.boostedGate && state.lane.bias > 1
            val locked = state.locked.getOrNull(gate)
            val preview = state.scanPreview
            val reveal by animateFloatAsState(
                targetValue = if (locked == null) 0f else 1f,
                animationSpec = tween(220),
                label = "gateReveal"
            )
            val dim by animateFloatAsState(
                targetValue = when {
                    state.phase != GamePhase.RESOLVED -> 1f
                    state.matched.getOrNull(gate) == true -> 1f
                    else -> 0.35f
                },
                animationSpec = tween(GameConfig.MATCH_FLASH_MS),
                label = "gateDim"
            )
            val accent = when {
                boosted -> CircuitGold
                locked != null && state.matched.getOrNull(gate) == true -> glyphAccent(locked)
                else -> NeonCyan
            }
            HudSurface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                accent = accent,
                borderAlpha = if (state.highContrast) 0.75f else 0.4f,
                borderWidth = if (state.highContrast) 2.5.dp else 1.dp,
                fillAlpha = if (state.highContrast) 0.92f else 0.7f
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = labels[gate],
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = if (state.highContrast) TextPrimary else TextSecondary
                    )
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(CircuitLine)
                        )
                        when {
                            locked != null -> GlyphTile(
                                glyph = locked,
                                artSize = 58.dp,
                                showLabel = state.glyphLabels,
                                alpha = dim,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = 0.6f + 0.4f * reveal
                                    scaleY = 0.6f + 0.4f * reveal
                                }
                            )

                            state.scanGate == gate && preview != null -> GlyphTile(
                                glyph = preview,
                                artSize = 52.dp,
                                showLabel = false,
                                alpha = 0.35f
                            )

                            else -> Text(
                                text = stringResource(R.string.gate_armed),
                                style = MaterialTheme.typography.displaySmall,
                                fontSize = 34.sp,
                                color = NeonCyan.copy(alpha = 0.7f)
                            )
                        }
                    }
                    if (boosted) {
                        Text(
                            text = stringResource(
                                R.string.gate_boost,
                                state.lane.bias + if (state.overdrive) 2 else 0
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            color = CircuitGold
                        )
                    } else if (state.scanAvailable && state.phase == GamePhase.READY) {
                        Text(
                            text = stringResource(R.string.gate_scan),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            color = NeonCyan,
                            modifier = Modifier
                                .clickable { onScan(gate) }
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PredictionRow(
    state: GameUiState,
    onSlot: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.target_caption),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(86.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.prediction.forEachIndexed { index, glyph ->
                val name = stringResource(glyphLabel(glyph))
                HudSurface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSlot(index) }
                        .semantics { stateDescription = name },
                    accent = glyphAccent(glyph),
                    borderAlpha = 0.45f,
                    brackets = false
                ) {
                    GlyphTile(
                        glyph = glyph,
                        artSize = 48.dp,
                        showLabel = state.glyphLabels,
                        decorative = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun PaytableCard(lane: Lane) {
    HudSurface(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        accent = NeonCyan,
        borderAlpha = 0.25f,
        brackets = false
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PayColumn(stringResource(R.string.pay_one), lane.payOne, NeonCyan)
            PayColumn(stringResource(R.string.pay_two), lane.payTwo, NeonMagenta)
            PayColumn(stringResource(R.string.pay_triple), lane.payTriple, CircuitGold)
        }
    }
}

@Composable
private fun PayColumn(caption: String, value: Int, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formatCredits(value),
            style = MonoNumeric,
            fontSize = 17.sp,
            color = accent
        )
    }
}

@Composable
private fun LaneRow(
    state: GameUiState,
    onLane: (Lane) -> Unit
) {
    val names = mapOf(
        Lane.AXIS to stringResource(R.string.lane_axis),
        Lane.FLUX to stringResource(R.string.lane_flux),
        Lane.EDGE to stringResource(R.string.lane_edge)
    )
    val gates = listOf(
        stringResource(R.string.gate_one),
        stringResource(R.string.gate_two),
        stringResource(R.string.gate_three)
    )
    val selectedLabel = stringResource(R.string.desc_selected)
    val idleLabel = stringResource(R.string.desc_not_selected)
    Row(
        modifier = Modifier.fillMaxWidth().height(88.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Lane.entries.forEach { lane ->
            val selected = state.lane == lane
            val border by animateColorAsState(
                targetValue = if (selected) NeonMagenta else TextMuted.copy(alpha = 0.4f),
                animationSpec = tween(200),
                label = "laneBorder"
            )
            HudSurface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onLane(lane) }
                    .semantics { stateDescription = if (selected) selectedLabel else idleLabel },
                accent = border,
                borderAlpha = if (selected) 1f else 0.6f,
                borderWidth = if (selected) 2.dp else 1.dp,
                fillAlpha = if (selected) 0.86f else 0.66f,
                brackets = selected
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = names.getValue(lane),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        color = if (selected) TextPrimary else TextSecondary
                    )
                    Text(
                        text = if (lane.bias > 1) {
                            stringResource(R.string.lane_bias, lane.bias)
                        } else {
                            stringResource(R.string.lane_no_bias)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = CircuitGold
                    )
                    Text(
                        text = gates[lane.boostedGate],
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = TextSecondary
                    )
                    MeterStrip(
                        filled = lane.risk,
                        total = 3,
                        modifier = Modifier.fillMaxWidth(),
                        cellHeight = 5.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakStrip(state: GameUiState) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (state.overdrive) {
                    stringResource(R.string.overdrive_ready)
                } else {
                    stringResource(R.string.streak_caption)
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = if (state.overdrive) CircuitGold else TextSecondary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(5.dp))
            MeterStrip(
                filled = state.streak,
                total = GameConfig.STREAK_TARGET,
                armed = state.overdrive,
                modifier = Modifier.fillMaxWidth(),
                cellHeight = 16.dp
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.fuse_caption),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (index in 0 until GameConfig.FUSES_PER_STAGE) {
                    val spent = index >= state.fusesLeft
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CutCornerShape(5.dp))
                            .background(
                                if (spent) CircuitLine else NeonMagenta.copy(alpha = 0.85f)
                            )
                    )
                }
            }
        }
    }
}
