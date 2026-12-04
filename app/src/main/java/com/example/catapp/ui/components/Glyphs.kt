package com.example.catapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/** Desenha uma patinha de gato (almofada e quatro dedos) num quadrado de lado [side]. */
private fun DrawScope.drawPaw(color: Color, topLeft: Offset, side: Float) {
    fun oval(x: Float, y: Float, w: Float, h: Float) = drawOval(
        color,
        Offset(topLeft.x + side * x, topLeft.y + side * y),
        Size(side * w, side * h)
    )
    oval(0.22f, 0.50f, 0.56f, 0.44f)   // almofada principal
    oval(0.02f, 0.34f, 0.22f, 0.28f)   // dedo externo esquerdo
    oval(0.24f, 0.06f, 0.22f, 0.30f)   // dedo interno esquerdo
    oval(0.54f, 0.06f, 0.22f, 0.30f)   // dedo interno direito
    oval(0.76f, 0.34f, 0.22f, 0.28f)   // dedo externo direito
}

/** Patinha de gato, desenhada em Canvas. */
@Composable
fun PawIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawPaw(color, Offset.Zero, size.minDimension)
    }
}

/** Casinha (telhado, paredes e porta), usada na barra de baixo para voltar ao início. */
@Composable
fun HouseIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val roof = Path().apply {
            moveTo(w * 0.07f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.93f, h * 0.50f)
        }
        val walls = Path().apply {
            moveTo(w * 0.20f, h * 0.44f)
            lineTo(w * 0.20f, h * 0.88f)
            lineTo(w * 0.80f, h * 0.88f)
            lineTo(w * 0.80f, h * 0.44f)
        }
        drawPath(roof, color, style = stroke)
        drawPath(walls, color, style = stroke)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.42f, h * 0.60f),
            size = Size(w * 0.16f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
    }
}

/**
 * Patinhas clarinhas como enfeite: três de cada lado, deixando o meio livre
 * (usado atrás da casinha da barra de baixo).
 */
fun Modifier.pawBand(color: Color): Modifier = drawBehind {
    val side = size.height * 0.36f
    // (posição na largura, posição na altura, giro): vão "andando" para os lados, como num rastro.
    val steps = listOf(
        Triple(0.05f, 0.14f, -20f), Triple(0.15f, 0.50f, 20f), Triple(0.25f, 0.14f, -20f),
        Triple(0.68f, 0.14f, 20f), Triple(0.78f, 0.50f, -20f), Triple(0.88f, 0.14f, 20f)
    )
    steps.forEach { (x, y, angle) ->
        val topLeft = Offset(size.width * x, size.height * y)
        rotate(degrees = angle, pivot = Offset(topLeft.x + side / 2, topLeft.y + side / 2)) {
            drawPaw(color, topLeft, side)
        }
    }
}
