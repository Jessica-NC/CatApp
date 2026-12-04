package com.example.catapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** Desenho do pelo do avatar: liso, rajado, máscara (siamês), frajola ou tricolor. */
private enum class FurPattern { PLAIN, TABBY, MASK, TUXEDO, CALICO }

private data class AvatarStyle(
    val label: String,
    val background: Color,
    val fur: Color,
    val dark: Color,
    val eye: Color,
    val pattern: FurPattern,
    val accent: Color = fur
)

private val avatarStyles = listOf(
    AvatarStyle("Laranja", Color(0xFFFFF3E0), Color(0xFFFFA726), Color(0xFFE65100), Color(0xFF66BB6A), FurPattern.TABBY),
    AvatarStyle("Preto", Color(0xFFE8EAF6), Color(0xFF3B3B45), Color(0xFF111111), Color(0xFFFDD835), FurPattern.PLAIN),
    AvatarStyle("Cinza", Color(0xFFE3F2FD), Color(0xFF90A4AE), Color(0xFF607D8B), Color(0xFF9CCC65), FurPattern.PLAIN),
    AvatarStyle("Branco", Color(0xFFFCE4EC), Color(0xFFFAFAFA), Color(0xFFBDBDBD), Color(0xFF42A5F5), FurPattern.PLAIN),
    AvatarStyle("Siamês", Color(0xFFFFF8E1), Color(0xFFF3E3C8), Color(0xFF6D4C41), Color(0xFF29B6F6), FurPattern.MASK),
    AvatarStyle("Frajola", Color(0xFFE0F2F1), Color(0xFF2F3640), Color(0xFF111111), Color(0xFFFFCA28), FurPattern.TUXEDO),
    AvatarStyle("Rajado", Color(0xFFEFEBE9), Color(0xFFA1887F), Color(0xFF5D4037), Color(0xFFFFC107), FurPattern.TABBY),
    AvatarStyle(
        "Tricolor", Color(0xFFF3E5F5), Color(0xFFFAFAFA), Color(0xFF263238), Color(0xFF66BB6A),
        FurPattern.CALICO, accent = Color(0xFFFFA726)
    )
)

/** Avatares de gato disponíveis para o usuário escolher (identificados por um número). */
object CatAvatars {
    val count: Int get() = avatarStyles.size

    fun label(id: Int): String = avatarStyles[id.mod(count)].label
}

/** Avatar redondo com o rosto de um gato, desenhado em Canvas (não usa imagens). */
@Composable
fun CatAvatar(avatarId: Int, modifier: Modifier = Modifier) {
    val style = avatarStyles[avatarId.mod(avatarStyles.size)]
    Canvas(
        modifier = modifier.semantics { contentDescription = "Avatar de gato ${style.label}" }
    ) {
        drawCatAvatar(style)
    }
}

private fun DrawScope.drawCatAvatar(style: AvatarStyle) {
    val w = size.width
    val h = size.height
    val outline = lerp(style.fur, Color.Black, 0.3f)
    val line = w * 0.012f

    drawCircle(color = style.background)

    // Orelhas (a parte de dentro é rosa).
    val earColor = if (style.pattern == FurPattern.MASK) style.dark else style.fur
    val leftEar = Path().apply {
        moveTo(w * 0.17f, h * 0.50f); lineTo(w * 0.21f, h * 0.15f); lineTo(w * 0.47f, h * 0.31f); close()
    }
    val rightEar = Path().apply {
        moveTo(w * 0.83f, h * 0.50f); lineTo(w * 0.79f, h * 0.15f); lineTo(w * 0.53f, h * 0.31f); close()
    }
    val leftInner = Path().apply {
        moveTo(w * 0.23f, h * 0.43f); lineTo(w * 0.25f, h * 0.24f); lineTo(w * 0.40f, h * 0.34f); close()
    }
    val rightInner = Path().apply {
        moveTo(w * 0.77f, h * 0.43f); lineTo(w * 0.75f, h * 0.24f); lineTo(w * 0.60f, h * 0.34f); close()
    }
    listOf(leftEar, rightEar).forEach { ear ->
        drawPath(ear, earColor)
        drawPath(ear, outline, style = Stroke(width = line, join = StrokeJoin.Round))
    }
    listOf(leftInner, rightInner).forEach { drawPath(it, Color(0xFFF8BBD0)) }

    // Cabeça e padrão do pelo (recortado para não passar do contorno da cabeça).
    val head = Path().apply {
        addOval(Rect(Offset(w * 0.11f, h * 0.27f), Size(w * 0.78f, h * 0.64f)))
    }
    drawPath(head, style.fur)
    clipPath(head) { drawFurPattern(style) }
    drawPath(head, outline, style = Stroke(width = line))

    // Olhos.
    for (cx in listOf(0.35f, 0.65f)) {
        val center = Offset(w * cx, h * 0.55f)
        val eyeTopLeft = Offset(center.x - w * 0.075f, center.y - h * 0.085f)
        val eyeSize = Size(w * 0.15f, h * 0.17f)
        drawOval(style.eye, eyeTopLeft, eyeSize)
        drawOval(Color(0xFF212121), Offset(center.x - w * 0.02f, center.y - h * 0.075f), Size(w * 0.04f, h * 0.15f))
        drawOval(Color(0xB3424242), eyeTopLeft, eyeSize, style = Stroke(width = w * 0.008f))
        drawCircle(Color.White, radius = w * 0.017f, center = Offset(center.x + w * 0.022f, center.y - h * 0.04f))
    }

    // Nariz, boca e bigodes.
    val nose = Path().apply {
        moveTo(w * 0.46f, h * 0.645f); lineTo(w * 0.54f, h * 0.645f); lineTo(w * 0.50f, h * 0.69f); close()
    }
    drawPath(nose, Color(0xFFEF9A9A))

    val dark = style.fur.luminanceBelow(0.2f) && style.pattern != FurPattern.TUXEDO
    val mouthColor = if (dark) Color(0xFFBCAAA4) else Color(0xFF5D4037)
    val mouth = Path().apply {
        moveTo(w * 0.50f, h * 0.69f); lineTo(w * 0.50f, h * 0.72f)
        moveTo(w * 0.50f, h * 0.72f); quadraticTo(w * 0.46f, h * 0.77f, w * 0.42f, h * 0.73f)
        moveTo(w * 0.50f, h * 0.72f); quadraticTo(w * 0.54f, h * 0.77f, w * 0.58f, h * 0.73f)
    }
    drawPath(mouth, mouthColor, style = Stroke(width = w * 0.012f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val whisker = Color(0xFF8A8A8A)
    val whiskerWidth = w * 0.01f
    val ys = listOf(0.69f to 0.62f, 0.71f to 0.71f, 0.73f to 0.80f)
    for ((startY, endY) in ys) {
        drawLine(whisker, Offset(w * 0.37f, h * startY), Offset(w * 0.07f, h * endY), whiskerWidth, StrokeCap.Round)
        drawLine(whisker, Offset(w * 0.63f, h * startY), Offset(w * 0.93f, h * endY), whiskerWidth, StrokeCap.Round)
    }
}

private fun Color.luminanceBelow(limit: Float): Boolean {
    // Luminância aproximada (suficiente para escolher uma cor de contraste).
    val lum = 0.2126f * red + 0.7152f * green + 0.0722f * blue
    return lum < limit
}

private fun DrawScope.drawFurPattern(style: AvatarStyle) {
    val w = size.width
    val h = size.height
    when (style.pattern) {
        FurPattern.PLAIN -> Unit

        FurPattern.TABBY -> {
            val stroke = w * 0.03f
            // Três listras na testa e duas em cada bochecha.
            for (dx in listOf(-0.07f, 0f, 0.07f)) {
                val endY = if (dx == 0f) 0.40f else 0.37f
                drawLine(
                    style.dark,
                    Offset(w * (0.5f + dx), h * 0.27f),
                    Offset(w * (0.5f + dx * 0.8f), h * endY),
                    stroke,
                    StrokeCap.Round
                )
            }
            drawLine(style.dark, Offset(w * 0.11f, h * 0.56f), Offset(w * 0.25f, h * 0.58f), stroke, StrokeCap.Round)
            drawLine(style.dark, Offset(w * 0.11f, h * 0.65f), Offset(w * 0.24f, h * 0.64f), stroke, StrokeCap.Round)
            drawLine(style.dark, Offset(w * 0.89f, h * 0.56f), Offset(w * 0.75f, h * 0.58f), stroke, StrokeCap.Round)
            drawLine(style.dark, Offset(w * 0.89f, h * 0.65f), Offset(w * 0.76f, h * 0.64f), stroke, StrokeCap.Round)
        }

        FurPattern.MASK -> {
            drawOval(
                style.dark.copy(alpha = 0.5f),
                Offset(w * 0.28f, h * 0.48f),
                Size(w * 0.44f, h * 0.40f)
            )
        }

        FurPattern.TUXEDO -> {
            drawOval(Color.White, Offset(w * 0.33f, h * 0.60f), Size(w * 0.34f, h * 0.34f))
            val blaze = Path().apply {
                moveTo(w * 0.46f, h * 0.27f); lineTo(w * 0.54f, h * 0.27f)
                lineTo(w * 0.57f, h * 0.50f); lineTo(w * 0.43f, h * 0.50f); close()
            }
            drawPath(blaze, Color.White)
        }

        FurPattern.CALICO -> {
            drawCircle(style.accent, radius = w * 0.17f, center = Offset(w * 0.27f, h * 0.38f))
            drawCircle(style.dark, radius = w * 0.16f, center = Offset(w * 0.77f, h * 0.42f))
            drawCircle(style.accent, radius = w * 0.09f, center = Offset(w * 0.72f, h * 0.82f))
        }
    }
}
