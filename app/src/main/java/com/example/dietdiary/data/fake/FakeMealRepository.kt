package com.example.dietdiary.data.fake

import com.example.dietdiary.domain.logic.MealAnalyzer
import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.DailySummary
import com.example.dietdiary.domain.model.DateRange
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealTypeStats
import com.example.dietdiary.domain.repository.MealRepository
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * UI 개발용 가짜 구현. DB 없이 메모리에만 저장하므로 앱을 껐다 켜면 사라진다.
 * 명세의 규칙(검증, 예외, 정렬)은 진짜 구현과 똑같이 지키고, 집계는 MealAnalyzer를 그대로 쓴다.
 * [withSampleData]가 true면 최근 며칠 치 샘플 기록이 미리 들어 있다.
 */
class FakeMealRepository(withSampleData: Boolean = true) : MealRepository {

    private val nextId = AtomicLong(1)
    private val meals = MutableStateFlow<List<MealEntry>>(emptyList())

    init {
        if (withSampleData) {
            sampleMeals().forEach { entry ->
                meals.update { it + entry.copy(id = nextId.getAndIncrement()) }
            }
        }
    }

    override fun observeMeals(): Flow<List<MealEntry>> =
        meals.map { list -> list.sortedByDescending { it.dateTime } }

    override suspend fun getMeal(id: Long): MealEntry? = meals.value.firstOrNull { it.id == id }

    override suspend fun addMeal(entry: MealEntry): Long {
        validate(entry)
        val id = nextId.getAndIncrement()
        meals.update { it + entry.copy(id = id) }
        return id
    }

    override fun observeDailySummaries(): Flow<List<DailySummary>> =
        meals.map { MealAnalyzer.dailySummaries(it) }

    override suspend fun kcalStats(range: DateRange): KcalStats =
        MealAnalyzer.kcalStats(meals.value, range)

    override suspend fun nutrientsByMealType(range: DateRange): Map<MealType, MealTypeStats> =
        MealAnalyzer.byMealType(meals.value, range)

    override suspend fun updateMeal(entry: MealEntry) {
        validate(entry)
        require(meals.value.any { it.id == entry.id }) { "존재하지 않는 id: ${entry.id}" }
        meals.update { list -> list.map { if (it.id == entry.id) entry else it } }
    }

    override suspend fun deleteMeal(id: Long) {
        meals.update { list -> list.filterNot { it.id == id } }
    }

    private fun validate(entry: MealEntry) {
        require(entry.items.isNotEmpty()) { "items가 비어 있습니다" }
        require(entry.items.all { it.amountG > 0.0 }) { "amountG는 0보다 커야 합니다" }
    }

    private fun sampleMeals(): List<MealEntry> {
        val today = LocalDate.now()
        return listOf(
            MealEntry(
                dateTime = today.atTime(LocalTime.of(8, 0)),
                photoUri = null,
                mealType = MealType.BREAKFAST,
                items = listOf(item("쌀밥", 210.0), item("된장국", 200.0), item("김치", 40.0), item("계란말이", 60.0))
            ),
            MealEntry(
                dateTime = today.minusDays(1).atTime(LocalTime.of(12, 30)),
                photoUri = null,
                mealType = MealType.LUNCH,
                items = listOf(item("돈까스", 200.0), item("쌀밥", 210.0))
            ),
            MealEntry(
                dateTime = today.minusDays(1).atTime(LocalTime.of(16, 0)),
                photoUri = null,
                mealType = MealType.SNACK,
                items = listOf(item("바나나", 120.0))
            ),
            MealEntry(
                dateTime = today.minusDays(2).atTime(LocalTime.of(19, 0)),
                photoUri = null,
                mealType = MealType.DINNER,
                items = listOf(item("제육볶음", 180.0), item("쌀밥", 210.0))
            )
        )
    }

    private fun item(name: String, amountG: Double): MealItem {
        val food = FakeFoodRepository.sampleFoods.first { it.name == name }
        return MealItem(food.name, amountG, NutrientCalculator.calculate(food.per100g, amountG))
    }
}
