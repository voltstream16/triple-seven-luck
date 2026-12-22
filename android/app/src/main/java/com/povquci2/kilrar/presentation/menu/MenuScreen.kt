package com.povquci2.kilrar.presentation.menu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.povquci2.kilrar.core.ui.CornerBrackets
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.PrimaryButton
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.core.ui.StatItem
import com.povquci2.kilrar.core.ui.StatRow
import com.povquci2.kilrar.core.ui.formatCredits

@Composable
fun MenuRoute(
    onPlay: (Int) -> Unit,
    onLevelMap: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }
    MenuScreen(
        state = state,
        onPlay = { onPlay(state.currentNode) },
        onLevelMap = onLevelMap,
        onCollection = onCollection,
        onMissions = onMissions,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevelMap: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }

    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.82f),
                CircuitRaised.copy(alpha = 0.62f),
                CircuitDeep.copy(alpha = 0.78f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            MenuBand(appeared, 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        modifier = Modifier.width(190.dp)
                    )
                    HudSurface(
                        modifier = Modifier.width(112.dp).height(54.dp),
                        accent = CircuitGold,
                        borderAlpha = 0.45f,
                        brackets = false
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.menu_balance),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = formatCredits(state.credits),
                                style = MonoNumeric,
                                fontSize = 17.sp,
                                color = CircuitGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            MenuBand(appeared, 1) {
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            MenuBand(appeared, 2) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.reducedMotion) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = size.height / 8f
                            repeat(7) { index ->
                                val y = step * (index + 1)
                                val tint = if (index % 3 == 0) {
                                    NeonMagenta.copy(alpha = 0.18f)
                                } else {
                                    CircuitLine
                                }
                                drawLine(
                                    color = tint,
                                    start = Offset(0f, y),
                                    end = Offset(size.width * (0.35f + index * 0.09f), y),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = tint,
                                    start = Offset(size.width * (0.35f + index * 0.09f), y),
                                    end = Offset(size.width * (0.42f + index * 0.09f), y - step * 0.6f),
                                    strokeWidth = 2f
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(158.dp)
                            .border(
                                width = 1.dp,
                                color = NeonCyan.copy(alpha = 0.35f),
                                shape = CutCornerShape(22.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = stringResource(R.string.logo_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(126.dp)
                        )
                        CornerBrackets(
                            accent = CircuitGold.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            MenuBand(appeared, 3) {
                StatRow(
                    items = listOf(
                        StatItem(
                            caption = stringResource(R.string.stat_best_circuit),
                            value = formatCredits(state.bestCircuit),
                            weightRaw = state.bestCircuit,
                            accent = CircuitGold
                        ),
                        StatItem(
                            caption = stringResource(R.string.stat_top_streak),
                            value = state.topStreak.toString(),
                            weightRaw = state.topStreak,
                            accent = NeonCyan
                        ),
                        StatItem(
                            caption = stringResource(R.string.stat_cards),
                            value = state.decodedCards.toString(),
                            weightRaw = state.decodedCards,
                            accent = NeonMagenta
                        )
                    ),
                    emptyHint = stringResource(R.string.menu_stats_hint)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            MenuBand(appeared, 4) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HubTile(
                            caption = stringResource(R.string.tile_level_map),
                            footnote = stringResource(
                                R.string.count_nodes,
                                state.clearedNodes,
                                GameConfig.NODE_COUNT
                            ),
                            onClick = onLevelMap,
                            modifier = Modifier.weight(1f)
                        )
                        HubTile(
                            caption = stringResource(R.string.tile_collection),
                            footnote = stringResource(
                                R.string.count_cards,
                                state.decodedCards,
                                GameConfig.NODE_COUNT
                            ),
                            onClick = onCollection,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HubTile(
                            caption = stringResource(R.string.tile_missions),
                            footnote = stringResource(
                                R.string.count_active,
                                state.activeMissions,
                                GameConfig.MISSION_COUNT
                            ),
                            onClick = onMissions,
                            modifier = Modifier.weight(1f)
                        )
                        HubTile(
                            caption = stringResource(R.string.tile_tutorial),
                            footnote = stringResource(
                                R.string.count_steps,
                                GameConfig.TUTORIAL_STEPS
                            ),
                            onClick = onTutorial,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            MenuBand(appeared, 5) {
                SecondaryButton(
                    label = stringResource(R.string.tile_settings),
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth(),
                    buttonHeight = 48.dp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.menu_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.menu_cta_caption,
                    state.currentNode,
                    GameConfig.ROUNDS_PER_STAGE,
                    GameConfig.FUSES_PER_STAGE
                ),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = NeonCyan,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            MenuBand(appeared, 6) {
                PrimaryButton(
                    label = stringResource(R.string.play),
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth(),
                    buttonHeight = 84.dp,
                    labelSize = 22.sp,
                    iconRes = R.drawable.ic_play,
                    gradient = listOf(NeonMagenta, NeonMagentaDeep)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuBand(
    appeared: Boolean,
    index: Int,
    content: @Composable () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(
            durationMillis = GameConfig.ENTRANCE_MS,
            delayMillis = index * GameConfig.ENTRANCE_STAGGER_MS
        ),
        label = "menuBand"
    )
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 32f
        }
    ) {
        content()
    }
}

@Composable
private fun HubTile(
    caption: String,
    footnote: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudSurface(
        modifier = modifier.height(76.dp).clickable(onClick = onClick),
        accent = NeonCyan,
        borderAlpha = 0.28f,
        fillAlpha = 0.82f,
        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 15.sp,
                color = TextPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = footnote,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = NeonCyan.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
