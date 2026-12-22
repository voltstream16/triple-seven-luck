package com.povquci2.kilrar.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import com.povquci2.kilrar.core.theme.CircuitGold
import com.povquci2.kilrar.core.theme.CircuitLine
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.NeonMagentaDeep
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextPrimary
import com.povquci2.kilrar.core.theme.TextSecondary

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonHeight: Dp = 76.dp,
    labelSize: TextUnit = 20.sp,
    labelSpacing: TextUnit = 3.sp,
    gradient: List<Color> = listOf(NeonMagenta, NeonMagentaDeep),
    accent: Color = CircuitGold,
    iconRes: Int? = null,
    stateLabel: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "ctaPress"
    )
    val semanticModifier = if (stateLabel == null) {
        Modifier
    } else {
        Modifier.semantics { stateDescription = stateLabel }
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = CtaShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextPrimary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = TextMuted
        ),
        elevation = null,
        modifier = modifier
            .height(buttonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(if (enabled) 10.dp else 0.dp, CtaShape, spotColor = gradient.first())
            .then(semanticModifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) Brush.horizontalGradient(gradient) else SolidColor(CircuitLine)
                )
                .border(
                    width = 1.dp,
                    color = if (enabled) accent.copy(alpha = 0.55f) else TextMuted.copy(alpha = 0.4f),
                    shape = CtaShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (iconRes != null) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(
                            if (enabled) TextPrimary else TextMuted,
                            BlendMode.SrcIn
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = labelSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = labelSpacing,
                    color = if (enabled) TextPrimary else TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonHeight: Dp = 48.dp,
    labelSize: TextUnit = 14.sp,
    leadingRes: Int? = null,
    accent: Color = TextMuted
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = HudShape,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = TextSecondary,
            disabledContentColor = TextMuted
        ),
        modifier = modifier.height(buttonHeight)
    ) {
        if (leadingRes != null) {
            Image(
                painter = painterResource(leadingRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontSize = labelSize,
            maxLines = 1,
            color = if (enabled) TextSecondary else TextMuted
        )
    }
}
