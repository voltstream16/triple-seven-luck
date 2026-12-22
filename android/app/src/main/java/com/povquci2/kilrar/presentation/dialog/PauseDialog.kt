package com.povquci2.kilrar.presentation.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.theme.CircuitRaised
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.HudShape
import com.povquci2.kilrar.core.ui.formatCredits

@Composable
fun PauseDialog(
    round: Int,
    totalRounds: Int,
    banked: Int,
    fusesLeft: Int,
    onResume: () -> Unit,
    onQuit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = HudShape,
        containerColor = CircuitRaised,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 22.sp,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.pause_body,
                    round,
                    totalRounds,
                    formatCredits(banked),
                    fusesLeft
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onQuit) {
                Text(
                    text = stringResource(R.string.quit_circuit),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonMagenta
                )
            }
        }
    )
}
