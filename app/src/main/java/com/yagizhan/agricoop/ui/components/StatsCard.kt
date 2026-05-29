package com.yagizhan.agricoop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun StatsCard(
    value: String,
    label: String,
    icon: ImageVector,
    delayMillis: Int = 0,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val alpha = remember { Animatable(if (animate) 0f else 1f) }
    val translationY = remember { Animatable(if (animate) 40f else 0f) }

    LaunchedEffect(key1 = value) {
        if (animate) {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, delayMillis = delayMillis)
            )
        }
    }
    LaunchedEffect(key1 = value) {
        if (animate) {
            translationY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 200, delayMillis = delayMillis)
            )
        }
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .graphicsLayer(
                alpha = if (animate) alpha.value else 1f,
                translationY = if (animate) translationY.value else 0f
            )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
