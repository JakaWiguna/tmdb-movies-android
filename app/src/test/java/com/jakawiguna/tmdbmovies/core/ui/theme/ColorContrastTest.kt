package com.jakawiguna.tmdbmovies.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorContrastTest {
    @Test
    fun lightScheme_textPairsMeetAa() = assertTextPairs(TmdbLightColorScheme)

    @Test
    fun darkScheme_textPairsMeetAa() = assertTextPairs(TmdbDarkColorScheme)

    @Test
    fun lightScheme_nonTextPairsMeetThreeToOne() = assertNonTextPairs(TmdbLightColorScheme)

    @Test
    fun darkScheme_nonTextPairsMeetThreeToOne() = assertNonTextPairs(TmdbDarkColorScheme)

    @Test
    fun contrastRatio_blackOnWhite_isTwentyOne() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), 0.01)
    }

    private fun assertTextPairs(scheme: ColorScheme) {
        val pairs =
            listOf(
                "onSurface" to (scheme.onSurface to scheme.surface),
                "onSurfaceVariant" to (scheme.onSurfaceVariant to scheme.surface),
                "onPrimary" to (scheme.onPrimary to scheme.primary),
                "primary" to (scheme.primary to scheme.surface),
                "onErrorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
                "onSecondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                "onTertiary" to (scheme.onTertiary to scheme.tertiary),
            )
        pairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$name contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    private fun assertNonTextPairs(scheme: ColorScheme) {
        val pairs =
            listOf(
                "outline" to (scheme.outline to scheme.surface),
                "tertiary" to (scheme.tertiary to scheme.surface),
            )
        pairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$name contrast $ratio < 3.0", ratio >= 3.0)
        }
    }
}
