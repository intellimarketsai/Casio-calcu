package com.example.mj12dsimulator

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculatorLaunchTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test fun calculatorOpensDirectly() {
        composeRule.onNodeWithText("MJ-12D").assertExists()
        composeRule.onNodeWithText("UNOFFICIAL SIMULATOR").assertExists()
    }

    @Test fun basicAdditionThroughPhysicalStyleKeys() {
        listOf("1", "0", "+", "2", "0", "=").forEach { key ->
            composeRule.onNode(hasText(key) and hasClickAction()).performClick()
        }
        composeRule.onNodeWithText("30").assertExists()
    }
}
