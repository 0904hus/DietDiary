package com.example.dietdiary

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.dietdiary.data.fake.FakeFoodRepository
import com.example.dietdiary.ui.input.InputScreen
import com.example.dietdiary.ui.input.InputViewModel
import org.junit.Rule
import org.junit.Test

class InputScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun 음식과_섭취량을_넣으면_영양소_미리보기가_보인다() {
        // 화면 동작만 검사하려고 값이 고정된 가짜 음식 저장소를 넣는다 (실제 foods.json 값과 무관)
        rule.setContent { InputScreen(onDone = {}, vm = InputViewModel(foodRepo = FakeFoodRepository())) }

        rule.onNodeWithTag("foodSearch").performTextInput("쌀밥")
        rule.waitUntil { rule.onAllNodesWithTag("foodResult").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithTag("foodResult").onFirst().performClick()
        rule.onNodeWithTag("amount").performTextInput("210")

        // 쌀밥 100g당 탄수화물 35g → 210g이면 73.5g (가짜 데이터 기준)
        rule.onNodeWithTag("nutrientPreview").assertTextContains("탄수화물 73.5g", substring = true)
        // 과제 요구: 데이터 출처가 앱에 보여야 한다
        rule.onNodeWithTag("dataSource").assertTextContains("식품의약품안전처", substring = true)
    }
}
