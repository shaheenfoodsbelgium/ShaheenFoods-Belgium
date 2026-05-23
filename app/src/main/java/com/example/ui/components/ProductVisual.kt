package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ProductVisual(
    imageKey: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawProductVisual(imageKey)
        }
    }
}

fun DrawScope.drawProductVisual(key: String) {
    val w = size.width
    val h = size.height
    
    // Draw background subtle premium gradient
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFDFA), Color(0xFFF3EFE9)),
            center = Offset(w / 2, h / 2),
            radius = w * 0.7f
        ),
        size = size,
        cornerRadius = CornerRadius(24f, 24f)
    )

    when (key) {
        "ic_rice" -> {
            // Draw SACK OF RICE (Basmati)
            val sackPath = Path().apply {
                moveTo(w * 0.3f, h * 0.85f)
                cubicTo(w * 0.25f, h * 0.55f, w * 0.28f, h * 0.35f, w * 0.35f, h * 0.25f)
                lineTo(w * 0.65f, h * 0.25f)
                cubicTo(w * 0.72f, h * 0.35f, w * 0.75f, h * 0.55f, w * 0.7f, h * 0.85f)
                close()
            }
            drawPath(
                path = sackPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE6D7C3), Color(0xFFC8B39B))
                )
            )
            // Tie string
            drawRoundRect(
                color = Color(0xFFBD9E7E),
                topLeft = Offset(w * 0.33f, h * 0.28f),
                size = Size(w * 0.34f, h * 0.05f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Premium Gold Label
            drawRect(
                color = Color(0xFFD48C00),
                topLeft = Offset(w * 0.38f, h * 0.42f),
                size = Size(w * 0.24f, h * 0.25f)
            )
            // Inside Label detail (Rice details)
            drawCircle(
                color = Color.White,
                radius = w * 0.08f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            // Small rice grains at bottom
            drawOval(
                color = Color.White,
                topLeft = Offset(w * 0.47f, h * 0.75f),
                size = Size(w * 0.06f, h * 0.03f)
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(w * 0.53f, h * 0.77f),
                size = Size(w * 0.05f, h * 0.025f)
            )
        }
        "ic_sella" -> {
            // Sella Rice Sack (Golden theme)
            val sackPath = Path().apply {
                moveTo(w * 0.3f, h * 0.85f)
                cubicTo(w * 0.25f, h * 0.55f, w * 0.28f, h * 0.35f, w * 0.35f, h * 0.25f)
                lineTo(w * 0.65f, h * 0.25f)
                cubicTo(w * 0.72f, h * 0.35f, w * 0.75f, h * 0.55f, w * 0.7f, h * 0.85f)
                close()
            }
            drawPath(
                path = sackPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF1C40F), Color(0xFFD68910))
                )
            )
            // Tie string
            drawRoundRect(
                color = Color(0xFF7E5109),
                topLeft = Offset(w * 0.33f, h * 0.28f),
                size = Size(w * 0.34f, h * 0.05f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Royal Medallion
            drawCircle(
                color = Color(0xFF1B4D3E),
                radius = w * 0.11f,
                center = Offset(w * 0.5f, h * 0.53f)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.09f,
                center = Offset(w * 0.5f, h * 0.53f),
                style = Stroke(width = 4f)
            )
        }
        "ic_chili" -> {
            // Kashmiri Chili Spice Basket
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
                ),
                radius = w * 0.35f,
                center = Offset(w * 0.5f, h * 0.55f)
            )
            // Basket rim
            drawOval(
                color = Color(0xFF78281F),
                topLeft = Offset(w * 0.15f, h * 0.35f),
                size = Size(w * 0.7f, h * 0.15f)
            )
            // Hot chili pepper sketch
            val chiliPath = Path().apply {
                moveTo(w * 0.42f, h * 0.3f)
                quadraticTo(w * 0.45f, h * 0.5f, w * 0.65f, h * 0.65f)
                quadraticTo(w * 0.58f, h * 0.55f, w * 0.48f, h * 0.32f)
                close()
            }
            drawPath(chiliPath, Color(0xFF922B21))
            // Green stem
            drawCircle(
                color = Color(0xFF1E8449),
                radius = w * 0.03f,
                center = Offset(w * 0.43f, h * 0.29f)
            )
        }
        "ic_turmeric" -> {
            // Turmeric Basket (Vibrant Yellow)
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF39C12), Color(0xFFD35400))
                ),
                radius = w * 0.35f,
                center = Offset(w * 0.5f, h * 0.55f)
            )
            // Rim
            drawOval(
                color = Color(0xFF6E2C00),
                topLeft = Offset(w * 0.15f, h * 0.35f),
                size = Size(w * 0.7f, h * 0.15f)
            )
            // Saffron ribbon
            drawRect(
                color = Color(0xFF7D3C98),
                topLeft = Offset(w * 0.43f, h * 0.55f),
                size = Size(w * 0.14f, h * 0.25f)
            )
        }
        "ic_dates" -> {
            // Wooden Date Box
            drawRoundRect(
                color = Color(0xFF5C3A21),
                topLeft = Offset(w * 0.2f, h * 0.32f),
                size = Size(w * 0.6f, h * 0.45f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            // Plump dates inside dates box
            drawOval(
                color = Color(0xFF2C160F),
                topLeft = Offset(w * 0.28f, h * 0.38f),
                size = Size(w * 0.18f, h * 0.12f)
            )
            drawOval(
                color = Color(0xFF381F15),
                topLeft = Offset(w * 0.5f, h * 0.39f),
                size = Size(w * 0.19f, h * 0.13f)
            )
            drawOval(
                color = Color(0xFF2E1911),
                topLeft = Offset(w * 0.35f, h * 0.52f),
                size = Size(w * 0.21f, h * 0.14f)
            )
            // Premium sticker label on dates
            drawRoundRect(
                color = Color(0xFFD48C00),
                topLeft = Offset(w * 0.45f, h * 0.62f),
                size = Size(w * 0.32f, h * 0.11f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
        "ic_olive_oil" -> {
            // Premium Oil Metal Drum/Can
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2F4F2F), Color(0xFF143014))
                ),
                topLeft = Offset(w * 0.28f, h * 0.22f),
                size = Size(w * 0.44f, h * 0.62f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Metal spout
            drawRoundRect(
                color = Color(0xFFBDC3C7),
                topLeft = Offset(w * 0.38f, h * 0.15f),
                size = Size(w * 0.08f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Gold brand strip
            drawRoundRect(
                color = Color(0xFFD48C00),
                topLeft = Offset(w * 0.28f, h * 0.4f),
                size = Size(w * 0.44f, h * 0.16f)
            )
            // Branch icon (leaves circle)
            drawCircle(
                color = Color.White,
                radius = w * 0.08f,
                center = Offset(w * 0.5f, h * 0.48f)
            )
            // Olive leaf leaf
            drawOval(
                color = Color(0xFF1B4D3E),
                topLeft = Offset(w * 0.48f, h * 0.45f),
                size = Size(w * 0.04f, h * 0.06f)
            )
        }
        "ic_lentils" -> {
            // Crimson Split Lentils Wooden Bowl
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFD98880), Color(0xFFCD6155))
                ),
                radius = w * 0.35f,
                center = Offset(w * 0.5f, h * 0.55f)
            )
            // Wooden Bowl Rim
            drawOval(
                color = Color(0xFF873A5C),
                topLeft = Offset(w * 0.15f, h * 0.35f),
                size = Size(w * 0.7f, h * 0.15f)
            )
        }
        "ic_chickpeas" -> {
            // Natural Canvas Sack of Clean Ochre Chickpeas
            val sackPath = Path().apply {
                moveTo(w * 0.3f, h * 0.85f)
                cubicTo(w * 0.25f, h * 0.55f, w * 0.28f, h * 0.35f, w * 0.35f, h * 0.25f)
                lineTo(w * 0.65f, h * 0.25f)
                cubicTo(w * 0.72f, h * 0.35f, w * 0.75f, h * 0.55f, w * 0.7f, h * 0.85f)
                close()
            }
            drawPath(
                path = sackPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE5D3B3), Color(0xFFD2B48C))
                )
            )
            // Chickpea heap at top of sack opening
            drawCircle(color = Color(0xFFF5DEB3), radius = w * 0.04f, center = Offset(w * 0.42f, h * 0.25f))
            drawCircle(color = Color(0xFFDEB887), radius = w * 0.045f, center = Offset(w * 0.5f, h * 0.23f))
            drawCircle(color = Color(0xFFF5DEB3), radius = w * 0.04f, center = Offset(w * 0.58f, h * 0.24f))
            // Blue Quality Stamp label
            drawRect(
                color = Color(0xFF1F618D),
                topLeft = Offset(w * 0.37f, h * 0.45f),
                size = Size(w * 0.26f, h * 0.18f)
            )
        }
        else -> {
            // General Product fallback Box
            drawRoundRect(
                color = Color(0xFFBDC3C7),
                topLeft = Offset(w * 0.25f, h * 0.25f),
                size = Size(w * 0.5f, h * 0.5f),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.12f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }
    }
}
