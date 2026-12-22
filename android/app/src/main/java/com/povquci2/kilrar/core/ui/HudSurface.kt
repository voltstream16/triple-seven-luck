package com.povquci2.kilrar.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.theme.CircuitBase
import com.povquci2.kilrar.core.theme.CircuitRaised
import com.povquci2.kilrar.core.theme.NeonCyan

val HudShape: Shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)
val CtaShape: Shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp)

@Composable
fun CornerBrackets(
    accent: Color,
    modifier: Modifier = Modifier,
    strokeDp: Dp = 2.dp,
    armDp: Dp = 12.dp
) {
    Canvas(modifier = modifier) {
        val stroke = strokeDp.toPx()
        val arm = armDp.toPx()
        val inset = stroke / 2f
        val right = size.width - inset
        val bottom = size.height - inset
        drawLine(accent, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Square)
        drawLine(accent, Offset(inset, inset), Offset(inset, inset + arm), stroke, StrokeCap.Square)
        drawLine(accent, Offset(right, inset), Offset(right - arm, inset), stroke, StrokeCap.Square)
        drawLine(accent, Offset(right, inset), Offset(right, inset + arm), stroke, StrokeCap.Square)
        drawLine(accent, Offset(inset, bottom), Offset(inset + arm, bottom), stroke, StrokeCap.Square)
        drawLine(accent, Offset(inset, bottom), Offset(inset, bottom - arm), stroke, StrokeCap.Square)
        drawLine(accent, Offset(right, bottom), Offset(right - arm, bottom), stroke, StrokeCap.Square)
        drawLine(accent, Offset(right, bottom), Offset(right, bottom - arm), stroke, StrokeCap.Square)
    }
}

@Composable
fun HudSurface(
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    fillAlpha: Float = 0.80f,
    borderAlpha: Float = 0.32f,
    borderWidth: Dp = 1.dp,
    shape: Shape = HudShape,
    brackets: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(CircuitRaised.copy(alpha = fillAlpha))
            .border(borderWidth, accent.copy(alpha = borderAlpha), shape)
    ) {
        content()
        if (brackets) {
            CornerBrackets(
                accent = accent.copy(alpha = 0.7f),
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
fun CircuitBackground(
    overlay: Brush,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize().background(CircuitBase)) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(overlay))
        content()
    }
}
