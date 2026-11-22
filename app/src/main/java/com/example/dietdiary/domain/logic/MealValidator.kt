package com.example.dietdiary.domain.logic

import com.example.dietdiary.domain.model.MealEntry

/** addMeal·updateMeal 공통 검증. Fake와 Room 구현이 같은 규칙을 쓴다. */
object MealValidator {

    /** @throws IllegalArgumentException items가 비어 있거나 amountG가 0 이하인 음식이 있을 때 */
    fun validate(entry: MealEntry) {
        require(entry.items.isNotEmpty()) { "items가 비어 있습니다" }
        require(entry.items.all { it.amountG > 0.0 }) { "amountG는 0보다 커야 합니다" }
    }
}
