package com.povquci2.kilrar.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.povquci2.kilrar.core.theme.CircuitGold
import com.povquci2.kilrar.core.theme.CircuitLine
import com.povquci2.kilrar.core.theme.NeonCyan

@Composable
fun MeterStrip(
    filled: Int,
    total: Int,
    modifier: Modifier = Modifier,
    armed: Boolean = false,
    cellHeight: Dp = 18.dp
) {
    Row(
        modifier = modifier.height(cellHeight),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (index in 0 until total) {
            val lit = index < filled
            val shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        if (lit) {
                            Brush.horizontalGradient(
                                listOf(
                                    NeonCyan.copy(alpha = if (armed) 0.95f else 0.85f),
                                    if (armed) CircuitGold else NeonCyan.copy(alpha = 0.55f)
                                )
                            )
                        } else {
                            Brush.horizontalGradient(listOf(CircuitLine, CircuitLine))
                        }
                    )
                    .border(
                        1.dp,
                        if (lit) CircuitGold.copy(alpha = 0.5f) else NeonCyan.copy(alpha = 0.18f),
                        shape
                    )
            )
        }
    }
}

@Composable
fun ProgressBarStrip(
    fraction: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 8.dp
) {
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(shape)
            .background(CircuitLine)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.6f), accent)))
        )
    }
}
