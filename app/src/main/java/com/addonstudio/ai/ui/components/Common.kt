package com.addonstudio.ai.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.generator.PixelArtGenerator
import com.addonstudio.ai.generator.PixelArtSpec
import com.addonstudio.ai.ui.theme.CardBackground
import com.addonstudio.ai.ui.theme.CardBorder

@Composable
fun AddonCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardBackground,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        content = { content() }
    )
}

@Composable
fun PixelArtIcon(
    archetype: String,
    modifier: Modifier = Modifier,
    primaryColor: String = "#22C55E",
    secondaryColor: String = "#0E1712"
) {
    val bitmap = remember(archetype, primaryColor, secondaryColor) {
        PixelArtGenerator().generate(PixelArtSpec(archetype, primaryColor, secondaryColor))
    }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = archetype,
        modifier = modifier.size(48.dp),
        filterQuality = FilterQuality.None
    )
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun GradientBorderBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(ColorValues.Green, ColorValues.Emerald)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(1.dp)
    ) {
        content()
    }
}

private object ColorValues {
    val Green = androidx.compose.ui.graphics.Color(0xFF22C55E)
    val Emerald = androidx.compose.ui.graphics.Color(0xFF4ADE80)
}
