package com.example.dietdiary

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.dietdiary.data.fake.FakeFoodRepository
import com.example.dietdiary.data.fake.FakeMealRepository
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.ui.analysis.AnalysisScreen
import com.example.dietdiary.ui.analysis.AnalysisViewModel
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AnalysisScreenTest {
    @get:Rule val rule = createComposeRule()

    // 오늘 중식 530kcal, 20일 전 석식 200kcal (이번 주·지난주 밖, 최근 30일 안)
    @Before
    fun showScreen() {
        val repo = FakeMealRepository(withSampleData = false)
        val today = LocalDate.now()
        runBlocking {
            repo.addMeal(meal(today, MealType.LUNCH, Nutrients(100.0, 10.0, 10.0)))
            repo.addMeal(meal(today.minusDays(20), MealType.DINNER, Nutrients(50.0, 0.0, 0.0)))
        }
        val vm = AnalysisViewModel(repo, FakeFoodRepository())
        rule.setContent { AnalysisScreen(onBack = {}, vm = vm) }
        waitForText("530.0kcal")
    }

    @Test
    fun 최근_30일로_바꾸면_총량과_끼니별_영양소가_바뀐다() {
        rule.onNodeWithText("최근 30일").performClick()
        waitForText("730.0kcal")

        rule.onNodeWithTag("avgKcal").assertTextEquals("365.0kcal")
        rule.onNodeWithTag("recordedDays").assertTextEquals("2일")
        rule.onNodeWithTag("total_LUNCH").assertTextEquals("탄수화물 100.0g · 단백질 10.0g · 지방 10.0g")
        rule.onNodeWithTag("avg_LUNCH").assertTextEquals("탄수화물 50.0g · 단백질 5.0g · 지방 5.0g")
        rule.onNodeWithTag("total_DINNER").assertTextContains("탄수화물 50.0g", substring = true)
        rule.onNodeWithTag("dataSource").performScrollTo().assertTextContains("식품의약품안전처", substring = true)
    }

    @Test
    fun 기록이_없는_지난주로_이동하면_안내하고_이번_주에서는_다음_주로_못_간다() {
        rule.onNodeWithText("다음 주 >").assertIsNotEnabled()
        rule.onNodeWithText("< 이전 주").performClick()
        waitForText("이 기간에는 기록이 없어요.")
        rule.onNodeWithText("지난주").assertIsDisplayed()

        rule.onNodeWithText("다음 주 >").performClick()
        waitForText("530.0kcal")
    }

    private fun waitForText(text: String) =
        rule.waitUntil(5_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun meal(date: LocalDate, type: MealType, nutrients: Nutrients) =
        MealEntry(dateTime = date.atStartOfDay(), photoUri = null, mealType = type, items = listOf(MealItem("음식", 100.0, nutrients)))
}
