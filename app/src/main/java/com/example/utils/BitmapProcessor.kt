package com.example.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint

object BitmapProcessor {

    fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        if (degrees == 0f) return source
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun adjustBrightnessAndContrast(
        source: Bitmap,
        brightness: Float, // -100 to 100
        contrast: Float   // 0.5 to 2.0
    ): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, source.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint()

        // Contrast scale
        val scale = contrast
        val translate = (-0.5f * scale + 0.5f) * 255f + brightness

        val cm = ColorMatrix(
            floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )

        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return result
    }

    fun cropBitmap(source: Bitmap, leftPercent: Float, topPercent: Float, rightPercent: Float, bottomPercent: Float): Bitmap {
        val x = (source.width * leftPercent).toInt().coerceIn(0, source.width - 1)
        val y = (source.height * topPercent).toInt().coerceIn(0, source.height - 1)
        val w = (source.width * (rightPercent - leftPercent)).toInt().coerceIn(1, source.width - x)
        val h = (source.height * (bottomPercent - topPercent)).toInt().coerceIn(1, source.height - y)
        return Bitmap.createBitmap(source, x, y, w, h)
    }

    fun applyHighContrastFilter(source: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, source.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint()

        val cm = ColorMatrix().apply {
            setSaturation(0f) // Grayscale
        }
        val cmContrast = ColorMatrix(
            floatArrayOf(
                1.8f, 0f, 0f, 0f, -50f,
                0f, 1.8f, 0f, 0f, -50f,
                0f, 0f, 1.8f, 0f, -50f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.postConcat(cmContrast)

        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return result
    }

    /**
     * Product Validation Guard
     * Checks whether the image has sufficient visual features / variance to represent a product label.
     */
    fun validateProductLabel(bitmap: Bitmap?): Boolean {
        if (bitmap == null) return false
        if (bitmap.width < 50 || bitmap.height < 50) return false

        // Sample pixels to ensure the image is not purely monochromatic/black/blank
        var minPixel = Int.MAX_VALUE
        var maxPixel = Int.MIN_VALUE
        val stepX = (bitmap.width / 10).coerceAtLeast(1)
        val stepY = (bitmap.height / 10).coerceAtLeast(1)

        var nonZeroVarianceCount = 0
        for (x in 0 until bitmap.width step stepX) {
            for (y in 0 until bitmap.height step stepY) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                if (gray < minPixel) minPixel = gray
                if (gray > maxPixel) maxPixel = gray
                if (maxPixel - minPixel > 15) nonZeroVarianceCount++
            }
        }

        // Must have sufficient contrast/variation indicating text/packaging graphics
        return (maxPixel - minPixel) >= 25 && nonZeroVarianceCount >= 5
    }
}
