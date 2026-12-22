package com.povquci2.kilrar.presentation.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.NeonMagentaDeep
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary
import com.povquci2.kilrar.core.ui.CircuitBackground
import com.povquci2.kilrar.core.ui.GlyphTile
import com.povquci2.kilrar.core.ui.HudHeader
import com.povquci2.kilrar.core.ui.HudSurface
import com.povquci2.kilrar.core.ui.MeterStrip
import com.povquci2.kilrar.core.ui.PrimaryButton
import com.povquci2.kilrar.core.ui.SecondaryButton
import com.povquci2.kilrar.domain.model.Glyph

@Composable
fun TutorialRoute(onClose: () -> Unit) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = AppViewModelFactory)
    val step by tutorialViewModel.step.collectAsStateWithLifecycle()
    TutorialPanel(
        step = step,
        onNext = { if (step >= GameConfig.TUTORIAL_STEPS - 1) onClose() else tutorialViewModel.next() },
        onBack = tutorialViewModel::previous,
        onMenu = onClose
    )
}

@Composable
fun TutorialPanel(
    step: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onMenu: () -> Unit
) {
    val titles = listOf(
        stringResource(R.string.tutorial_title_1),
        stringResource(R.string.tutorial_title_2),
        stringResource(R.string.tutorial_title_3),
        stringResource(R.string.tutorial_title_4)
    )
    val bodies = listOf(
        stringResource(R.string.tutorial_body_1),
        stringResource(R.string.tutorial_body_2),
        stringResource(R.string.tutorial_body_3),
        stringResource(R.string.tutorial_body_4)
    )
    CircuitBackground(
        overlay = Brush.verticalGradient(
            listOf(
                CircuitBase.copy(alpha = 0.88f),
                CircuitDeep.copy(alpha = 0.74f),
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
                title = stringResource(R.string.tutorial_title),
                trailing = stringResource(
                    R.string.tutorial_step,
                    step + 1,
                    GameConfig.TUTORIAL_STEPS
                )
            )
            Spacer(modifier = Modifier.height(18.dp))
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(240))
                },
                label = "tutorialStep"
            ) { current ->
                HudSurface(
                    modifier = Modifier.fillMaxWidth().height(330.dp),
                    accent = NeonCyan,
                    borderAlpha = 0.34f
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        StepDiagram(current)
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = titles[current],
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 22.sp,
                            color = CircuitGold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = bodies[current],
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (index in 0 until GameConfig.TUTORIAL_STEPS) {
                    Box(
                        modifier = Modifier
                            .size(if (index == step) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (index == step) NeonCyan else CircuitLine)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    SecondaryButton(
                        label = stringResource(R.string.back),
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        buttonHeight = 52.dp
                    )
                }
                PrimaryButton(
                    label = if (step >= GameConfig.TUTORIAL_STEPS - 1) {
                        stringResource(R.string.close)
                    } else {
                        stringResource(R.string.next)
                    },
                    onClick = onNext,
                    modifier = Modifier.weight(1.4f),
                    buttonHeight = 66.dp,
                    labelSize = 18.sp,
                    gradient = listOf(NeonMagenta, NeonMagentaDeep)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                label = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth(),
                buttonHeight = 48.dp,
                accent = NeonCyan
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StepDiagram(step: Int) {
    when (step) {
        0 -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Glyph.SEVEN, Glyph.BOLT, Glyph.PRISM).forEach { glyph ->
                GlyphTile(glyph = glyph, artSize = 44.dp, showLabel = true, decorative = true)
            }
        }

        1 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (index in 0..2) {
                MeterStrip(
                    filled = index + 1,
                    total = 3,
                    modifier = Modifier.width(72.dp),
                    cellHeight = 14.dp
                )
            }
        }

        2 -> Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(Glyph.ORB, Glyph.HELIX, Glyph.SEVEN).forEachIndexed { index, glyph ->
                GlyphTile(
                    glyph = glyph,
                    artSize = 44.dp,
                    showLabel = false,
                    alpha = 1f - index * 0.25f,
                    decorative = true
                )
            }
        }

        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MeterStrip(
                filled = 3,
                total = 3,
                armed = true,
                modifier = Modifier.width(180.dp),
                cellHeight = 16.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(NeonMagenta)
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(CircuitLine)
                )
            }
        }
    }
}
