package com.qafost.asmaany.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * بياخد صورة من الشاشة كل فترة قصيرة ويضبّبها (تصغير + تمريرتين box blur)،
 * عشان الشريط السفلي يبان عليه ضباب حقيقي من اللي تحته.
 */
@Composable
fun rememberBlurredBackdrop(enabled: Boolean, scale: Int = 10): Bitmap? {
    val view: View = LocalView.current
    var blurred by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        while (true) {
            delay(700)
            val shot = capture(view)
            if (shot != null) {
                val next = withContext(Dispatchers.Default) { blur(shot, scale) }
                if (next != null) {
                    blurred?.recycle()
                    blurred = next
                }
            }
        }
    }
    return blurred
}

private fun capture(view: View): Bitmap? = runCatching {
    if (view.width <= 0 || view.height <= 0) return null
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    view.draw(canvas)
    bitmap
}.getOrNull()

private fun blur(source: Bitmap, scale: Int): Bitmap? = runCatching {
    val smallWidth = (source.width / scale).coerceAtLeast(1)
    val smallHeight = (source.height / scale).coerceAtLeast(1)
    val small = Bitmap.createScaledBitmap(source, smallWidth, smallHeight, true)
    source.recycle()

    val pixels = IntArray(smallWidth * smallHeight)
    small.getPixels(pixels, 0, smallWidth, 0, 0, smallWidth, smallHeight)
    boxBlur(pixels, smallWidth, smallHeight, radius = 3)
    boxBlur(pixels, smallWidth, smallHeight, radius = 3)
    small.setPixels(pixels, 0, smallWidth, 0, 0, smallWidth, smallHeight)

    val big = Bitmap.createScaledBitmap(small, source.width.coerceAtLeast(smallWidth), source.height.coerceAtLeast(smallHeight), true)
    small.recycle()
    big
}.getOrNull()

private fun boxBlur(pixels: IntArray, width: Int, height: Int, radius: Int) {
    val temp = IntArray(pixels.size)
    for (y in 0 until height) {
        var sumR = 0; var sumG = 0; var sumB = 0
        var count = 0
        for (x in -radius..radius) {
            val px = pixels[y * width + x.coerceIn(0, width - 1)]
            sumR += (px shr 16) and 0xFF
            sumG += (px shr 8) and 0xFF
            sumB += px and 0xFF
            count++
        }
        for (x in 0 until width) {
            temp[y * width + x] = (0xFF shl 24) or ((sumR / count) shl 16) or ((sumG / count) shl 8) or (sumB / count)
            val out = pixels[y * width + (x - radius).coerceIn(0, width - 1)]
            val incoming = pixels[y * width + (x + radius + 1).coerceIn(0, width - 1)]
            sumR += ((incoming shr 16) and 0xFF) - ((out shr 16) and 0xFF)
            sumG += ((incoming shr 8) and 0xFF) - ((out shr 8) and 0xFF)
            sumB += (incoming and 0xFF) - (out and 0xFF)
        }
    }
    for (x in 0 until width) {
        var sumR = 0; var sumG = 0; var sumB = 0
        var count = 0
        for (y in -radius..radius) {
            val px = temp[y.coerceIn(0, height - 1) * width + x]
            sumR += (px shr 16) and 0xFF
            sumG += (px shr 8) and 0xFF
            sumB += px and 0xFF
            count++
        }
        for (y in 0 until height) {
            pixels[y * width + x] = (0xFF shl 24) or ((sumR / count) shl 16) or ((sumG / count) shl 8) or (sumB / count)
            val out = temp[(y - radius).coerceIn(0, height - 1) * width + x]
            val incoming = temp[(y + radius + 1).coerceIn(0, height - 1) * width + x]
            sumR += ((incoming shr 16) and 0xFF) - ((out shr 16) and 0xFF)
            sumG += ((incoming shr 8) and 0xFF) - ((out shr 8) and 0xFF)
            sumB += (incoming and 0xFF) - (out and 0xFF)
        }
    }
}
