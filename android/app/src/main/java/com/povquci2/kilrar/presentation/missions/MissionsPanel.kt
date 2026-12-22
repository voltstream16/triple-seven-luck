package com.povquci2.kilrar.presentation.missions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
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
import com.povquci2.kilrar.core.theme.MonoNumeric
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.HudHeader
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.ProgressBarStrip
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.core.ui.formatCredits
import com.povquci2.kilrar.domain.model.Mission
import com.povquci2.kilrar.domain.model.MissionProgress

@Composable
fun MissionsRoute(onMenu: () -> Unit) {
    val missionsViewModel: MissionsViewModel = viewModel(factory = AppViewModelFactory)
    val state by missionsViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        missionsViewModel.refresh()
    }
    MissionsPanel(
        state = state,
        onClaim = missionsViewModel::claim,
        onMenu = onMenu
    )
}

@Composable
fun MissionsPanel(
    state: MissionsUiState,
    onClaim: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val open = state.missions.count { mission ->
        state.progress.firstOrNull { it.id == mission.id }?.claimed != true
    }
    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.90f),
                CircuitDeep.copy(alpha = 0.68f),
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
            HudHeader(
                title = stringResource(R.string.missions_title),
                trailing = stringResource(
                    R.string.count_active,
                    open,
                    GameConfig.MISSION_COUNT
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.missions.forEach { mission ->
                    MissionRow(
                        mission = mission,
                        progress = state.progress.firstOrNull { it.id == mission.id },
                        onClaim = { onClaim(mission.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.game_credits, formatCredits(state.credits)),
                style = MonoNumeric,
                fontSize = 15.sp,
                color = CircuitGold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                label = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth(),
                buttonHeight = 52.dp,
                accent = NeonCyan
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun MissionRow(
    mission: Mission,
    progress: MissionProgress?,
    onClaim: () -> Unit
) {
    val value = progress?.value ?: 0
    val claimed = progress?.claimed == true
    val complete = value >= mission.target
    val accent = when {
        claimed -> TextMuted
        complete -> CircuitGold
        else -> NeonCyan
    }
    HudSurface(
        modifier = Modifier.fillMaxWidth().height(80.dp),
        accent = accent,
        borderAlpha = if (claimed) 0.2f else 0.4f,
        fillAlpha = if (claimed) 0.55f else 0.82f,
        brackets = complete && !claimed
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(mission.titleRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp,
                    color = if (claimed) TextMuted else TextPrimary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                ProgressBarStrip(
                    fraction = value.toFloat() / mission.target.toFloat(),
                    accent = accent,
                    barHeight = 6.dp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            R.string.mission_progress,
                            value.coerceAtMost(mission.target),
                            mission.target
                        ),
                        style = MonoNumeric,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.mission_reward, mission.reward),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = CircuitGold
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (claimed) {
                Text(
                    text = stringResource(R.string.claimed),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextMuted,
                    modifier = Modifier.width(84.dp)
                )
            } else {
                SecondaryButton(
                    label = stringResource(R.string.claim),
                    onClick = onClaim,
                    enabled = complete,
                    buttonHeight = 48.dp,
                    modifier = Modifier.width(96.dp),
                    accent = if (complete) CircuitGold else NeonMagenta
                )
            }
        }
    }
}
