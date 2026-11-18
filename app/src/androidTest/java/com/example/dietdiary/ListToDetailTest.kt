package com.example.dietdiary

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class ListToDetailTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun 목록_항목을_누르면_상세_화면으로_이동한다() {
        // 가짜 저장소에 샘플 기록이 들어 있어 목록이 비어 있지 않다
        rule.waitUntil { rule.onAllNodesWithTag("mealCard").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithTag("mealCard").onFirst().performClick()

        rule.onNodeWithTag("detailScreen").assertIsDisplayed()
    }
}
