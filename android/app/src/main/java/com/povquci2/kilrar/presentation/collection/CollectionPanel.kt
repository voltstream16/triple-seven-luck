package com.povquci2.kilrar.presentation.collection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.GlyphTile
import com.povquci2.kilrar.core.ui.HudHeader
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.core.ui.glyphAccent
import com.povquci2.kilrar.domain.model.SignalCard

@Composable
fun CollectionRoute(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = AppViewModelFactory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        collectionViewModel.refresh()
    }
    CollectionPanel(
        state = state,
        onCard = collectionViewModel::expand,
        onMenu = onMenu
    )
}

@Composable
fun CollectionPanel(
    state: CollectionUiState,
    onCard: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val lockedLabel = stringResource(R.string.collection_locked)
    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.88f),
                CircuitDeep.copy(alpha = 0.72f),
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
                title = stringResource(R.string.collection_title),
                trailing = stringResource(
                    R.string.collection_decoded,
                    state.decoded.size,
                    GameConfig.NODE_COUNT
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (state.decoded.isEmpty()) {
                Text(
                    text = stringResource(R.string.collection_empty),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.cards.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { card ->
                            CardTile(
                                card = card,
                                decoded = state.decoded.contains(card.id),
                                lockedLabel = lockedLabel,
                                onClick = { onCard(card.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            AnimatedVisibility(
                visible = state.expanded > 0,
                enter = fadeIn(tween(240)) + expandVertically(tween(240)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                val selected = state.cards.firstOrNull { it.id == state.expanded }
                HudSurface(
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                    accent = CircuitGold,
                    borderAlpha = 0.4f
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        Text(
                            text = if (selected == null) {
                                stringResource(R.string.collection_locked)
                            } else {
                                stringResource(selected.titleRes)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            color = CircuitGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (selected != null) {
                            Text(
                                text = stringResource(selected.loreRes),
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 12.sp,
                                color = TextSecondary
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
}

@Composable
private fun CardTile(
    card: SignalCard,
    decoded: Boolean,
    lockedLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudSurface(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick)
            .semantics { if (!decoded) stateDescription = lockedLabel },
        accent = if (decoded) glyphAccent(card.glyph) else TextMuted,
        borderAlpha = if (decoded) 0.5f else 0.22f,
        fillAlpha = if (decoded) 0.84f else 0.55f,
        brackets = decoded
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlyphTile(
                glyph = card.glyph,
                artSize = 46.dp,
                showLabel = false,
                alpha = if (decoded) 1f else 0.18f,
                decorative = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (decoded) stringResource(card.titleRes) else lockedLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = if (decoded) TextPrimary else TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
