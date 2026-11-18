package com.example.dietdiary.domain.logic

import com.example.dietdiary.domain.model.Nutrients

/** 영양소 계산. DB와 안드로이드에 의존하지 않는 순수 함수. */
object NutrientCalculator {

    /**
     * 값 × amountG ÷ 100. 0g이면 모두 0.
     * @throws IllegalArgumentException amountG가 음수일 때
     */
    fun calculate(per100g: Nutrients, amountG: Double): Nutrients {
        require(amountG >= 0.0) { "amountG는 음수일 수 없습니다: $amountG" }
        return Nutrients(
            carbs = per100g.carbs * amountG / 100.0,
            protein = per100g.protein * amountG / 100.0,
            fat = per100g.fat * amountG / 100.0
        )
    }

    /** 영양소 목록의 합. 빈 리스트면 모두 0. */
    fun sum(list: List<Nutrients>): Nutrients = Nutrients(
        carbs = list.sumOf { it.carbs },
        protein = list.sumOf { it.protein },
        fat = list.sumOf { it.fat }
    )
}
