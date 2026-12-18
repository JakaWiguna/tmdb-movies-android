package com.jakawiguna.tmdbmovies.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReadingWidthTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onAWideScreen_textIsCappedAtTheReadingWidth() {
        composeRule.setContent {
            Box(Modifier.requiredWidth(1000.dp)) { Text("x", Modifier.readingWidth().testTag("t")) }
        }

        composeRule.onNodeWithTag("t").assertWidthIsEqualTo(READING_MAX_WIDTH)
    }

    @Test
    fun onANarrowScreen_textUsesTheWholeWidth() {
        composeRule.setContent {
            Box(Modifier.requiredWidth(360.dp)) { Text("x", Modifier.readingWidth().testTag("t")) }
        }

        composeRule.onNodeWithTag("t").assertWidthIsEqualTo(360.dp)
    }
}
