package com.example.mj12dsimulator

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

@RunWith(AndroidJUnit4::class)
class CalculatorLaunchTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @Test fun calculatorOpensDirectly() {
        onView(withText("MJ-12D")).check(matches(isDisplayed()))
        onView(withText("UNOFFICIAL SIMULATOR • 12-DIGIT DISPLAY")).check(matches(isDisplayed()))
    }
}
