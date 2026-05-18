package com.square.repos

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Basic instrumented UI test for [MainActivity].
 *
 * These tests run on a real device/emulator with the full DI graph.
 * They verify the screen renders key UI elements in the loaded state.
 *
 * Note: For a production project, you would mock the network layer with a fake
 * module to make tests deterministic and fast. The current tests verify that
 * the top-level UI structure is present after the activity launches.
 */
@HiltAndroidTest
class RepositoriesScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun topAppBar_isDisplayed() {
        composeTestRule
            .onNodeWithText("Square Repos")
            .assertIsDisplayed()
    }

    @Test
    fun searchBar_placeholder_isDisplayed() {
        composeTestRule
            .onNodeWithText("Search repositories…")
            .assertIsDisplayed()
    }
}
