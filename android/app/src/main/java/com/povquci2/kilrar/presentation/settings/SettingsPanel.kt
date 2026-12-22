package com.povquci2.kilrar.presentation.settings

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.di.AppViewModelFactory
import com.povquci2.kilrar.core.theme.CircuitBase
import com.povquci2.kilrar.core.theme.CircuitDeep
import com.povquci2.kilrar.core.theme.CircuitLine
import com.povquci2.kilrar.core.theme.CircuitGold
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.HudHeader
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.domain.model.GateSpeed
import com.povquci2.kilrar.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsRoute(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        settingsViewModel.refresh()
    }
    SettingsPanel(
        state = state,
        onReducedMotion = settingsViewModel::toggleReducedMotion,
        onGlyphLabels = settingsViewModel::toggleGlyphLabels,
        onHighContrast = settingsViewModel::toggleHighContrast,
        onSpeed = settingsViewModel::selectSpeed,
        onAskReset = settingsViewModel::askReset,
        onCancelReset = settingsViewModel::cancelReset,
        onConfirmReset = settingsViewModel::confirmReset,
        onMenu = onMenu
    )
}

@Composable
fun SettingsPanel(
    state: SettingsUiState,
    onReducedMotion: () -> Unit,
    onGlyphLabels: () -> Unit,
    onHighContrast: () -> Unit,
    onSpeed: (GateSpeed) -> Unit,
    onAskReset: () -> Unit,
    onCancelReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onMenu: () -> Unit
) {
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
            HudHeader(title = stringResource(R.string.settings_title))
            Spacer(modifier = Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SwitchRow(
                    label = stringResource(R.string.setting_reduced_motion),
                    checked = state.settings.reducedMotion,
                    onToggle = onReducedMotion
                )
                SpeedRow(selected = state.settings.gateSpeed, onSpeed = onSpeed)
                SwitchRow(
                    label = stringResource(R.string.setting_glyph_labels),
                    checked = state.settings.glyphLabels,
                    onToggle = onGlyphLabels
                )
                SwitchRow(
                    label = stringResource(R.string.setting_high_contrast),
                    checked = state.settings.highContrast,
                    onToggle = onHighContrast
                )
                HudSurface(
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    accent = NeonMagenta,
                    borderAlpha = 0.3f,
                    brackets = false
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(onClick = onAskReset) {
                            Text(
                                text = stringResource(R.string.setting_reset),
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonMagenta
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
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
    if (state.confirmReset) {
        ConfirmResetDialog(onConfirm = onConfirmReset, onCancel = onCancelReset)
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val onLabel = stringResource(R.string.setting_on)
    val offLabel = stringResource(R.string.setting_off)
    HudSurface(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        accent = if (checked) NeonCyan else TextMuted,
        borderAlpha = 0.3f,
        brackets = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .semantics { stateDescription = if (checked) onLabel else offLabel },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CircuitBase,
                    checkedTrackColor = NeonCyan,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = CircuitLine
                )
            )
        }
    }
}

@Composable
private fun SpeedRow(
    selected: GateSpeed,
    onSpeed: (GateSpeed) -> Unit
) {
    val labels = mapOf(
        GateSpeed.SLOW to stringResource(R.string.speed_slow),
        GateSpeed.NORMAL to stringResource(R.string.speed_normal),
        GateSpeed.FAST to stringResource(R.string.speed_fast)
    )
    HudSurface(
        modifier = Modifier.fillMaxWidth().height(86.dp),
        accent = CircuitGold,
        borderAlpha = 0.3f,
        brackets = false
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.setting_gate_speed),
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GateSpeed.entries.forEach { speed ->
                    SecondaryButton(
                        label = labels.getValue(speed),
                        onClick = { onSpeed(speed) },
                        modifier = Modifier.width(96.dp),
                        buttonHeight = 38.dp,
                        labelSize = 11.sp,
                        accent = if (speed == selected) CircuitGold else TextMuted
                    )
                }
            }
        }
    }
}
