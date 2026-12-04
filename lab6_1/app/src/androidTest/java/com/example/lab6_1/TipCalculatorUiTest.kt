
package com.example.lab6_1

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TipCalculatorUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun calculateTip_isDisplayed() {
        composeTestRule.setContent {
            TipTimeScreen()
        }

        composeTestRule
            .onNodeWithText("Калькулятор чаевых")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Сумма счёта")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Процент чаевых")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Сумма чаевых:", substring = true)
            .assertIsDisplayed()
    }
}
