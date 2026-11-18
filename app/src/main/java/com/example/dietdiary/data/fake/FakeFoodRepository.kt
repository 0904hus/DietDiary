package com.example.dietdiary.data.fake

import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.Food
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.domain.repository.FoodRepository

/**
 * UI 개발용 가짜 구현. assets/foods.json 없이 코드에 적어 둔 샘플 음식으로 동작한다.
 * 영양소 값은 대략적인 예시일 뿐 실제 식약처 데이터가 아니다.
 * 진짜 구현(JsonFoodRepository 등)이 완성되면 교체한다.
 */
class FakeFoodRepository : FoodRepository {

    override suspend fun search(query: String): List<Food> {
        val q = query.trim()
        return sampleFoods
            .filter { q.isEmpty() || it.name.contains(q) }
            .sortedBy { it.name }
    }

    override suspend fun getById(id: Int): Food? = sampleFoods.firstOrNull { it.id == id }

    override fun calculate(food: Food, amountG: Double): Nutrients =
        NutrientCalculator.calculate(food.per100g, amountG)

    override fun sourceText(): String = "식품의약품안전처 식품영양성분 데이터베이스 (샘플 데이터)"

    companion object {
        val sampleFoods: List<Food> = listOf(
            Food(1, "쌀밥", Nutrients(35.0, 3.0, 0.4)),
            Food(2, "된장국", Nutrients(3.0, 2.0, 1.0)),
            Food(3, "김치", Nutrients(3.0, 1.5, 0.5)),
            Food(4, "계란말이", Nutrients(1.5, 10.0, 9.0)),
            Food(5, "제육볶음", Nutrients(8.0, 15.0, 14.0)),
            Food(6, "돈까스", Nutrients(25.0, 15.0, 18.0)),
            Food(7, "김밥", Nutrients(30.0, 5.0, 4.0)),
            Food(8, "닭가슴살", Nutrients(0.0, 23.0, 1.5)),
            Food(9, "우유", Nutrients(4.8, 3.2, 3.6)),
            Food(10, "바나나", Nutrients(23.0, 1.1, 0.3))
        )
    }
}
