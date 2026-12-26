package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.LearningRepository
import com.example.data.ParentPrefsRepository
import com.example.data.SpeechSpeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `home screen learning flow and parent lock render and work`() {
        composeTestRule.waitForIdle()

        // Home screen shows Parent Lock and strictly 3 learning options
        composeTestRule.onNodeWithTag("parent_lock_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("option_hindi_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("option_english_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("option_counting_card").assertIsDisplayed()

        // Tap Hindi option -> verify flashcard and next/previous/home/replay buttons display
        composeTestRule.onNodeWithTag("option_hindi_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("learning_flashcard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("next_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("previous_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("replay_sound_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("अ – अनार").assertIsDisplayed()

        // Tap Next -> advances to आ – आम
        composeTestRule.onNodeWithTag("next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("आ – आम").assertIsDisplayed()

        // Return Home
        composeTestRule.onNodeWithTag("home_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("option_counting_card").assertIsDisplayed()

        // Open English ABCD
        composeTestRule.onNodeWithTag("option_english_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("A – Apple").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_button").performClick()
        composeTestRule.waitForIdle()

        // Open Counting 1-100
        composeTestRule.onNodeWithTag("option_counting_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("एक").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_button").performClick()
        composeTestRule.waitForIdle()

        // Open Parent Lock and unlock with default PIN 1234
        composeTestRule.onNodeWithTag("parent_lock_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pin_key_1").performClick()
        composeTestRule.onNodeWithTag("pin_key_2").performClick()
        composeTestRule.onNodeWithTag("pin_key_3").performClick()
        composeTestRule.onNodeWithTag("pin_key_4").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("toggle_screen_pin_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_baby_voice").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `datasets complete and default voice is slow baby voice`() {
        assertEquals(49, LearningRepository.hindiLetters.size)
        assertEquals(26, LearningRepository.englishLetters.size)
        assertEquals(100, LearningRepository.countingNumbers.size)
        assertEquals("एक", LearningRepository.countingNumbers.first().hindiWord)
        assertEquals("एक", LearningRepository.countingNumbers.first().speechText)
        assertEquals("सौ", LearningRepository.countingNumbers.last().hindiWord)
        assertEquals("सौ", LearningRepository.countingNumbers.last().speechText)

        val prefs = ParentPrefsRepository(composeTestRule.activity)
        val settings = prefs.getSettings()
        assertTrue("Baby voice should be enabled by default", settings.babyVoiceEnabled)
        assertEquals(SpeechSpeed.NORMAL, settings.speechSpeed)
        assertTrue("Default speech rate should be slow (< 0.70f)", settings.speechSpeed.rate < 0.70f)
    }
}
