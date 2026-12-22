package com.povquci2.kilrar.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.povquci2.kilrar.R
import com.povquci2.kilrar.core.theme.CircuitGold
import com.povquci2.kilrar.core.theme.NeonCyan
import com.povquci2.kilrar.core.theme.NeonMagenta
import com.povquci2.kilrar.core.theme.SupportGreen
import com.povquci2.kilrar.core.theme.SupportViolet
import com.povquci2.kilrar.domain.model.Glyph

fun glyphAccent(glyph: Glyph): Color = when (glyph) {
    Glyph.SEVEN -> CircuitGold
    Glyph.BOLT -> NeonMagenta
    Glyph.PRISM -> NeonCyan
    Glyph.ORB -> SupportViolet
    Glyph.HELIX -> SupportGreen
}

fun glyphArt(glyph: Glyph): Int = when (glyph) {
    Glyph.SEVEN -> R.drawable.sprite_1
    Glyph.BOLT -> R.drawable.sprite_2
    Glyph.PRISM -> R.drawable.sprite_3
    Glyph.ORB -> R.drawable.sprite_4
    Glyph.HELIX -> R.drawable.sprite_5
}

fun glyphLabel(glyph: Glyph): Int = when (glyph) {
    Glyph.SEVEN -> R.string.glyph_seven
    Glyph.BOLT -> R.string.glyph_bolt
    Glyph.PRISM -> R.string.glyph_prism
    Glyph.ORB -> R.string.glyph_orb
    Glyph.HELIX -> R.string.glyph_helix
}

@Composable
fun GlyphTile(
    glyph: Glyph,
    artSize: Dp,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false,
    alpha: Float = 1f,
    labelSize: Int = 9,
    decorative: Boolean = false
) {
    val name = stringResource(glyphLabel(glyph))
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(glyphArt(glyph)),
            contentDescription = if (decorative) null else stringResource(R.string.desc_glyph, name),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(artSize)
                .graphicsLayer { this.alpha = alpha }
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                fontSize = labelSize.sp,
                color = glyphAccent(glyph).copy(alpha = alpha),
                maxLines = 1
            )
        }
    }
}
