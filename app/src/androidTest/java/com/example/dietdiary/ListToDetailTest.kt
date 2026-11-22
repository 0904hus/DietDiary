package com.example.dietdiary

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients
import java.time.LocalDateTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ListToDetailTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private var insertedId: Long? = null

    // 진짜 DB는 처음에 비어 있으므로 기록 1건을 직접 넣고, 끝나면 지운다
    @Before
    fun insertMeal() = runBlocking {
        insertedId = AppContainer.mealRepository.addMeal(
            MealEntry(
                dateTime = LocalDateTime.now().withSecond(0).withNano(0),
                photoUri = null,
                mealType = MealType.LUNCH,
                items = listOf(MealItem("쌀밥", 210.0, Nutrients(78.4, 7.1, 0.7))),
            )
        )
    }

    @After
    fun deleteMeal() = runBlocking {
        insertedId?.let { AppContainer.mealRepository.deleteMeal(it) }
        Unit
    }

    @Test
    fun 목록_항목을_누르면_상세_화면으로_이동한다() {
        rule.waitUntil(5_000) { rule.onAllNodesWithTag("mealCard").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithTag("mealCard").onFirst().performClick()

        rule.onNodeWithTag("detailScreen").assertIsDisplayed()
    }
}
