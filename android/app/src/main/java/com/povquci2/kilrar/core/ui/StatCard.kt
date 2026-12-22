package com.povquci2.kilrar.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.povquci2.kilrar.core.theme.MonoNumeric
import com.povquci2.kilrar.core.theme.TextMuted
import com.povquci2.kilrar.core.theme.TextSecondary

data class StatItem(
    val caption: String,
    val value: String,
    val weightRaw: Int,
    val accent: Color
)

@Composable
fun StatCard(
    caption: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    HudSurface(
        modifier = modifier.height(58.dp),
        accent = accent,
        borderAlpha = 0.38f,
        brackets = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = value,
                    style = MonoNumeric,
                    fontSize = 18.sp,
                    color = accent,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.size(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatRow(
    items: List<StatItem>,
    emptyHint: String,
    modifier: Modifier = Modifier
) {
    val visible = items.filter { it.weightRaw > 0 }
    if (visible.size < 2) {
        HudSurface(
            modifier = modifier.fillMaxWidth().height(58.dp),
            accent = TextMuted,
            borderAlpha = 0.35f,
            brackets = false
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyHint,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        visible.forEach { item ->
            StatCard(
                caption = item.caption,
                value = item.value,
                accent = item.accent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
