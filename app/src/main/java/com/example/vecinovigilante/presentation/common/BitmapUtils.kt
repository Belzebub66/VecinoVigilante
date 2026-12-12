package com.example.vecinovigilante.presentation.common

import android.graphics.Bitmap
import android.graphics.Color

object BitmapUtils {
    /**
     * Prepara y procesa un Bitmap (para la inserción de íconos en PNG)
     * convirtiendo el fondo en color blanco (#FFFFFF) en transparente.
     */
    fun makeWhiteBackgroundTransparent(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)

        val pixels = IntArray(width * height)
        mutableBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val color = pixels[i]
            val red = Color.red(color)
            val green = Color.green(color)
            val blue = Color.blue(color)

            // Si el píxel es blanco (#FFFFFF) o muy cercano, hacerlo transparente
            if (red > 245 && green > 245 && blue > 245) {
                pixels[i] = Color.TRANSPARENT
            }
        }

        mutableBitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return mutableBitmap
    }
}
