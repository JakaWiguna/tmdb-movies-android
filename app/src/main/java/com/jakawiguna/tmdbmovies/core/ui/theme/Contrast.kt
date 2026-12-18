package com.jakawiguna.tmdbmovies.core.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

private const val CONTRAST_OFFSET = 0.05
private const val LINEAR_THRESHOLD = 0.03928
private const val LINEAR_DIVISOR = 12.92
private const val GAMMA_OFFSET = 0.055
private const val GAMMA_SCALE = 1.055
private const val GAMMA = 2.4
private const val RED_WEIGHT = 0.2126
private const val GREEN_WEIGHT = 0.7152
private const val BLUE_WEIGHT = 0.0722

/** WCAG 2.x contrast ratio between two colors, from 1.0 to 21.0. */
fun contrastRatio(
    foreground: Color,
    background: Color,
): Double {
    val first = relativeLuminance(foreground)
    val second = relativeLuminance(background)
    return (maxOf(first, second) + CONTRAST_OFFSET) / (minOf(first, second) + CONTRAST_OFFSET)
}

/** WCAG relative luminance of an sRGB color. */
private fun relativeLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val c = channel.toDouble()
        return if (c <= LINEAR_THRESHOLD) {
            c / LINEAR_DIVISOR
        } else {
            ((c + GAMMA_OFFSET) / GAMMA_SCALE).pow(GAMMA)
        }
    }
    return RED_WEIGHT * linear(color.red) +
        GREEN_WEIGHT * linear(color.green) +
        BLUE_WEIGHT * linear(color.blue)
}
