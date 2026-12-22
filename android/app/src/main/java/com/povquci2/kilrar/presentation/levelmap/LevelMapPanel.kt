package com.povquci2.kilrar.presentation.levelmap

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.HudHeader
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.core.ui.formatCredits
import com.povquci2.kilrar.domain.model.NodeState

@Composable
fun LevelMapRoute(
    onPlayNode: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val levelMapViewModel: LevelMapViewModel = viewModel(factory = AppViewModelFactory)
    val state by levelMapViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        levelMapViewModel.refresh()
    }
    LevelMapPanel(
        state = state,
        onNode = { node ->
            if (node.unlocked) onPlayNode(node.node.id) else levelMapViewModel.warnLocked(node.node.id)
        },
        onMenu = onMenu
    )
}

@Composable
fun LevelMapPanel(
    state: LevelMapUiState,
    onNode: (NodeState) -> Unit,
    onMenu: () -> Unit
) {
    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.90f),
                CircuitDeep.copy(alpha = 0.70f),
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
            HudHeader(
                title = stringResource(R.string.level_map_title),
                trailing = stringResource(
                    R.string.level_cleared,
                    state.cleared,
                    GameConfig.NODE_COUNT
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.nodes.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        row.forEach { node ->
                            NodeBadge(
                                node = node,
                                onClick = { onNode(node) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (state.warningNode > 0) {
                Text(
                    text = stringResource(R.string.level_locked_warning, state.warningNode - 1),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = NeonMagenta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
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
}

@Composable
private fun NodeBadge(
    node: NodeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lockedLabel = stringResource(R.string.desc_locked)
    val accent = when {
        node.cleared -> NeonCyan
        node.unlocked -> NeonMagenta
        else -> CircuitLine
    }
    val shape = CutCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(CircuitRaised.copy(alpha = if (node.unlocked) 0.86f else 0.6f))
            .border(
                width = if (node.unlocked) 2.dp else 1.dp,
                color = accent.copy(alpha = if (node.unlocked) 0.85f else 0.4f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .semantics { if (!node.unlocked) stateDescription = lockedLabel }
            .height(76.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (node.unlocked) {
            Text(
                text = stringResource(R.string.level_badge, node.node.id),
                style = MonoNumeric,
                fontSize = 20.sp,
                color = if (node.cleared) NeonCyan else TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (node.best > 0) {
                    stringResource(R.string.level_best, formatCredits(node.best))
                } else {
                    stringResource(R.string.level_best, formatCredits(node.node.target))
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = if (node.best > 0) CircuitGold else TextSecondary
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_lock_node),
                contentDescription = lockedLabel,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(TextMuted),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
