package com.example.catapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/** Rosto de gato de uma cor só, desenhado em Canvas, usado como ícone nos títulos das telas. */
@Composable
fun CatFaceBadge(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val leftEar = Path().apply {
            moveTo(w * 0.16f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.12f)
            lineTo(w * 0.44f, h * 0.30f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.84f, h * 0.42f)
            lineTo(w * 0.78f, h * 0.12f)
            lineTo(w * 0.56f, h * 0.30f)
            close()
        }
        drawPath(leftEar, color = tint)
        drawPath(rightEar, color = tint)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.26f),
            size = Size(w * 0.72f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.32f, h * 0.32f)
        )

        drawCircle(color = Color.White, radius = w * 0.065f, center = Offset(w * 0.36f, h * 0.54f))
        drawCircle(color = Color.White, radius = w * 0.065f, center = Offset(w * 0.64f, h * 0.54f))
        drawCircle(color = Color.Black, radius = w * 0.035f, center = Offset(w * 0.36f, h * 0.54f))
        drawCircle(color = Color.Black, radius = w * 0.035f, center = Offset(w * 0.64f, h * 0.54f))

        drawCircle(color = Color(0xFFFF8A80), radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.64f))
    }
}

/** Ilustração de tigela de ração (categoria Alimentação). */
@Composable
fun CatFoodCareArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawArc(
            color = Color(0xFFD9822B),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.12f, h * 0.42f),
            size = Size(w * 0.76f, h * 0.42f)
        )

        val kibbleColor = Color(0xFF8D4925)
        drawCircle(color = kibbleColor, radius = w * 0.075f, center = Offset(w * 0.34f, h * 0.56f))
        drawCircle(color = kibbleColor, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.54f))
        drawCircle(color = kibbleColor, radius = w * 0.075f, center = Offset(w * 0.66f, h * 0.56f))
        drawCircle(color = Color(0xFFFFB300), radius = w * 0.055f, center = Offset(w * 0.42f, h * 0.48f))
        drawCircle(color = Color(0xFFFFB300), radius = w * 0.055f, center = Offset(w * 0.58f, h * 0.48f))
    }
}

/** Caixa de areia cujo nível de preenchimento acompanha o controle deslizante (0 a 1). */
@Composable
fun DynamicSandBoxArt(fillFraction: Float, modifier: Modifier = Modifier) {
    val clamped = fillFraction.coerceIn(0.05f, 1.0f)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFF8A6B4F),
            topLeft = Offset(w * 0.04f, h * 0.25f),
            size = Size(w * 0.92f, h * 0.65f),
            cornerRadius = CornerRadius(20f, 20f)
        )

        val sandHeight = h * 0.45f * clamped
        val sandTop = (h * 0.84f) - sandHeight
        drawRoundRect(
            color = Color(0xFFE6C88B),
            topLeft = Offset(w * 0.08f, sandTop),
            size = Size(w * 0.84f, sandHeight),
            cornerRadius = CornerRadius(14f, 14f)
        )

        val dots = (clamped * 28).toInt().coerceAtLeast(4)
        for (i in 0 until dots) {
            val dx = w * (0.12f + ((i * 37) % 76) / 100f)
            val dy = sandTop + ((i * 19) % sandHeight.toInt().coerceAtLeast(8)) * 0.75f
            drawCircle(
                color = Color(0xFFC79F5B),
                radius = 3.5f,
                center = Offset(dx, dy.coerceIn(sandTop + 4f, h * 0.82f))
            )
        }
    }
}

/** Ícone de cruz de saúde (categoria Saúde). */
@Composable
fun CatHealthCareArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = Color(0xFFFFE3DE),
            radius = minOf(w, h) * 0.44f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            color = Color(0xFFE5604D),
            radius = minOf(w, h) * 0.44f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        drawRoundRect(
            color = Color(0xFFE5604D),
            topLeft = Offset(w * 0.43f, h * 0.24f),
            size = Size(w * 0.14f, h * 0.52f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFFE5604D),
            topLeft = Offset(w * 0.24f, h * 0.43f),
            size = Size(w * 0.52f, h * 0.14f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}
