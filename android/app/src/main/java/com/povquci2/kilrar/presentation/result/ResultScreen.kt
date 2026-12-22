package com.povquci2.kilrar.presentation.result

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.core.di.AppViewModelFactory
import com.povquci2.kilrar.core.theme.CircuitBase
import com.povquci2.kilrar.core.theme.CircuitDeep
import com.povquci2.kilrar.core.theme.CircuitGold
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
import com.povquci2.kilrar.core.ui.PrimaryButton
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.core.ui.StatItem
import com.povquci2.kilrar.core.ui.StatRow
import com.povquci2.kilrar.core.ui.formatCredits
import com.povquci2.kilrar.domain.model.RoundRecord

@Composable
fun ResultRoute(
    onPlayAgain: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val resultViewModel: ResultViewModel = viewModel(factory = AppViewModelFactory)
    val state by resultViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        resultViewModel.refresh()
    }
    ResultScreen(
        state = state,
        onPlayAgain = { onPlayAgain(state.replayNode) },
        onMenu = onMenu
    )
}

@Composable
fun ResultScreen(
    state: ResultUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val flare by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(600),
        label = "verdictFlare"
    )
    val verdictColor = when {
        state.perfect -> CircuitGold
        state.cleared -> NeonCyan
        else -> NeonMagenta
    }
    val verdictText = when {
        state.perfect -> stringResource(R.string.result_perfect)
        state.cleared -> stringResource(R.string.result_complete)
        else -> stringResource(R.string.result_lost)
    }

    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.90f),
                CircuitDeep.copy(alpha = 0.70f),
                CircuitBase.copy(alpha = 0.92f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(86.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!state.reducedMotion) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = verdictColor.copy(alpha = 0.12f * (1f - flare * 0.4f)),
                            radius = size.minDimension * (0.35f + flare * 0.55f)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = verdictText,
                        style = MaterialTheme.typography.displaySmall,
                        fontSize = 30.sp,
                        color = verdictColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.result_sub,
                            state.nodeId,
                            formatCredits(state.target)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HudSurface(
                modifier = Modifier.fillMaxWidth().height(186.dp),
                accent = verdictColor,
                borderAlpha = 0.3f
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (index in 0 until GameConfig.ROUNDS_PER_STAGE) {
                        LedgerRow(index = index, record = state.rounds.getOrNull(index))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            StatRow(
                items = listOf(
                    StatItem(
                        caption = stringResource(R.string.stat_win),
                        value = formatCredits(state.banked),
                        weightRaw = state.banked,
                        accent = CircuitGold
                    ),
                    StatItem(
                        caption = stringResource(R.string.stat_best_streak),
                        value = state.bestStreak.toString(),
                        weightRaw = state.bestStreak,
                        accent = NeonCyan
                    ),
                    StatItem(
                        caption = stringResource(R.string.stat_matches),
                        value = state.totalMatches.toString(),
                        weightRaw = state.totalMatches,
                        accent = NeonMagenta
                    )
                ),
                emptyHint = stringResource(R.string.result_hint)
            )

            Spacer(modifier = Modifier.height(12.dp))
            UnlockBanner(state = state)

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.game_credits, formatCredits(state.credits)),
                style = MonoNumeric,
                fontSize = 16.sp,
                color = CircuitGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.reserveNeeded) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.reserve_restored,
                        GameConfig.SOFT_RESET_CREDITS
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = NeonCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                label = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth(),
                buttonHeight = 80.dp,
                labelSize = 21.sp,
                iconRes = R.drawable.ic_play,
                gradient = listOf(NeonMagenta, NeonMagentaDeep)
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                label = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth(),
                buttonHeight = 52.dp,
                leadingRes = R.drawable.icon_home,
                accent = NeonCyan
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun LedgerRow(index: Int, record: RoundRecord?) {
    Row(
        modifier = Modifier.fillMaxWidth().height(28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.result_round, index + 1),
            style = MonoNumeric,
            fontSize = 12.sp,
            color = TextMuted,
            modifier = Modifier.width(28.dp)
        )
        if (record == null) {
            Text(
                text = stringResource(R.string.result_blank),
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 13.sp,
                color = TextMuted,
                modifier = Modifier.weight(1f)
            )
            return@Row
        }
        Row(
            modifier = Modifier.width(96.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            record.locked.forEach { glyph ->
                GlyphTile(
                    glyph = glyph,
                    artSize = 24.dp,
                    showLabel = false,
                    decorative = true
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = record.lane.name,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextSecondary,
            modifier = Modifier.width(42.dp)
        )
        Text(
            text = stringResource(R.string.result_matches_of, record.matches),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (record.credits > 0) {
                stringResource(R.string.result_gain, formatCredits(record.credits))
            } else {
                stringResource(R.string.result_dead)
            },
            style = MonoNumeric,
            fontSize = 13.sp,
            color = if (record.credits > 0) NeonCyan else TextMuted,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun UnlockBanner(state: ResultUiState) {
    val label = when {
        state.decodedCard > 0 -> stringResource(R.string.unlock_card)
        state.unlockedNode > 0 -> stringResource(R.string.unlock_node, state.unlockedNode)
        state.missionCleared -> stringResource(R.string.unlock_mission)
        else -> stringResource(R.string.unlock_none)
    }
    val accent: Color = if (state.decodedCard > 0 || state.unlockedNode > 0) {
        CircuitGold
    } else {
        TextMuted
    }
    HudSurface(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        accent = accent,
        borderAlpha = 0.35f,
        brackets = false
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (state.decodedCard > 0) {
                GlyphTile(
                    glyph = SampleData.cardFor(state.nodeId).glyph,
                    artSize = 36.dp,
                    showLabel = false,
                    decorative = true,
                    modifier = Modifier.fillMaxHeight()
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                color = accent,
                textAlign = TextAlign.Center
            )
        }
    }
}
