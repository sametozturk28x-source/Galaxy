package com.global.prayer.qibla.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaCompass(
    azimuth: Float,
    qiblaDirection: Float
) {
    val animatedAzimuth by animateFloatAsState(targetValue = azimuth, label = "azimuth")

    Box(
        modifier = Modifier.size(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.width / 2 - 20

            // Draw Compass Circle
            drawCircle(
                color = Color.Gray,
                radius = radius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Rotate based on azimuth to point North
            rotate(degrees = -animatedAzimuth, pivot = center) {
                // North Marker
                drawLine(
                    color = Color.Red,
                    start = center,
                    end = Offset(center.x, center.y - radius),
                    strokeWidth = 8f
                )

                // South Marker
                drawLine(
                    color = Color.Black,
                    start = center,
                    end = Offset(center.x, center.y + radius),
                    strokeWidth = 4f
                )

                // Qibla Direction Marker
                rotate(degrees = qiblaDirection, pivot = center) {
                    drawLine(
                        color = Color(0xFF00695C), // Emerald Green
                        start = center,
                        end = Offset(center.x, center.y - radius),
                        strokeWidth = 12f
                    )
                    // Kaaba Indicator (simplified as a circle at the end)
                    drawCircle(
                        color = Color(0xFFFFD700), // Gold
                        radius = 15f,
                        center = Offset(center.x, center.y - radius)
                    )
                }
            }
        }
    }
}
