package com.example.catapp.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

/**
 * Cuida das fotos reais dos pets. A foto escolhida (da galeria ou dos arquivos) é copiada para a
 * pasta do próprio app, já em pé (com a rotação que a câmera gravou) e reduzida, então continua
 * aparecendo mesmo se a foto original for apagada ou mudar de lugar.
 */
object PhotoStore {
    private const val FOLDER = "pet_photos"
    private const val MAX_SIDE = 1080

    private fun folder(context: Context) = File(context.filesDir, FOLDER)

    /** Lê a imagem de [uri] já na posição certa e com no máximo [maxSide] pixels no lado maior. */
    fun decodeUpright(context: Context, uri: Uri, maxSide: Int): Bitmap? {
        return try {
            val resolver = context.contentResolver

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > maxSide) sampleSize *= 2

            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?: return null

            val orientation = resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val upright = rotate(raw, orientation)
            val longest = maxOf(upright.width, upright.height)
            if (longest > maxSide) {
                val scale = maxSide.toFloat() / longest
                Bitmap.createScaledBitmap(
                    upright,
                    (upright.width * scale).toInt().coerceAtLeast(1),
                    (upright.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                upright
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun rotate(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }

            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Copia a imagem escolhida para a pasta do app e devolve o endereço da cópia
     * (ou nulo se não foi possível ler a imagem).
     */
    fun import(context: Context, uri: Uri): String? {
        val bitmap = decodeUpright(context, uri, MAX_SIDE) ?: return null

        // PNG com fundo transparente vira JPEG: o fundo passa a ser branco em vez de preto.
        val flat = if (bitmap.hasAlpha()) {
            Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).also {
                Canvas(it).apply {
                    drawColor(Color.WHITE)
                    drawBitmap(bitmap, 0f, 0f, null)
                }
            }
        } else {
            bitmap
        }

        val dir = folder(context).apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        return try {
            FileOutputStream(file).use { flat.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            Uri.fromFile(file).toString()
        } catch (_: IOException) {
            file.delete()
            null
        }
    }

    /** O arquivo da foto, se ela estiver na pasta do app (fotos antigas de outros lugares não contam). */
    private fun ownFile(context: Context, photoUri: String): File? {
        if (photoUri.isBlank()) return null
        val uri = Uri.parse(photoUri)
        if (uri.scheme != "file") return null
        val file = File(uri.path ?: return null)
        return if (file.parentFile?.canonicalPath == folder(context).canonicalPath) file else null
    }

    /** Apaga a cópia da foto (só se for uma cópia do próprio app). */
    fun delete(context: Context, photoUri: String) {
        ownFile(context, photoUri)?.delete()
    }

    /** Apaga as cópias que nenhum pet usa mais (fotos de cadastros cancelados, por exemplo). */
    fun deleteUnused(context: Context, inUse: Collection<String>) {
        val keep = inUse.mapNotNull { ownFile(context, it)?.canonicalPath }.toSet()
        folder(context).listFiles()?.forEach { file ->
            if (file.canonicalPath !in keep) file.delete()
        }
    }
}
