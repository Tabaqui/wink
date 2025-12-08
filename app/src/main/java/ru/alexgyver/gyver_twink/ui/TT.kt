package ru.alexgyver.gyver_twink.ui

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.component1
import androidx.core.graphics.component2
import androidx.core.graphics.component3
import androidx.core.graphics.component4
import androidx.core.graphics.get
import androidx.core.graphics.luminance
import androidx.core.graphics.set

fun sample(bitmap: Bitmap, filter: NoiseFilter = NoiseFilter.SMALL):Int {
    var maxC = 0
    for (x in 0..<bitmap.width step filter.size) {
        for (y in 0..<bitmap.height step filter.size) {
            val c = averageColor(bitmap, x, y, filter.size)
            fill(bitmap, x, y, filter.size, c)

            if (c.luminance > maxC.luminance)
                maxC = c
        }
    }
    return maxC
}

fun maxC(bitmap: Bitmap): Int {
    var maxC = 0
    for (x in 0..<bitmap.width) {
        for (y in 0..<bitmap.height) {
//            val c = averageColor(bitmap, x, y, filter.size)
//            fill(bitmap, x, y, filter.size, c)

            if (bitmap[x, y].luminance > maxC.luminance)
                maxC = bitmap[x, y]
        }
    }
    return maxC
}


private fun fill(bitmap: Bitmap, x: Int, y: Int, size: Int, c: Int) {
    for (xX in x..<x + size) {
        for (yY in y..<y + size) {
            bitmap[xX, yY] = c
        }
    }
}

private fun averageColor(bitmap: Bitmap, xMin: Int, yMin: Int, size: Int): Int {
    var averageRed = 0f
    var averageGreen = 0f
    var averageBlue = 0f
    for (x in xMin..<xMin + size) {
        for (y in yMin..<yMin + size) {
            val (_, r, g, b) = bitmap[x, y]
            averageRed += r
            averageBlue += b
            averageGreen += g
        }
    }
    val aR = (averageRed / size / size).toInt()
    val aG = (averageGreen / size / size).toInt()
    val aB = (averageBlue / size / size).toInt()

    val c = Color.argb(255, aR, aG, aB)
    return c
}

fun lighten(bitmap: Bitmap, luminance: Float) {
    for (x in 0..<bitmap.width) {
        for (y in 0..<bitmap.height) {
            bitmap[x, y] = if (bitmap[x, y].luminance > luminance * 0.6) {
                Color.argb(255,255,255,255)
            } else {
                Color.argb(0,0,0,0)
            }
        }
    }
}
