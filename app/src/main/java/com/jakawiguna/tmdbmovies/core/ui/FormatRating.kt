package com.jakawiguna.tmdbmovies.core.ui

import java.util.Locale

fun formatRating(
    value: Double,
    locale: Locale = Locale.getDefault(),
): String? {
    if (value <= 0.0) return null
    return String.format(locale, "%.1f", value)
}
