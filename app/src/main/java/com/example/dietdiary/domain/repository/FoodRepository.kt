package com.example.dietdiary.domain.repository

import com.example.dietdiary.domain.model.Food
import com.example.dietdiary.domain.model.Nutrients

/**
 * 입력 화면이 음식을 검색하고 영양소 미리보기를 띄울 때 쓴다.
 * 진짜 구현은 assets/foods.json(약 100개)에서 읽는다.
 */
interface FoodRepository {

    /**
     * 이름에 [query]가 포함된 음식 목록 (앞뒤 공백 무시).
     * 빈 문자열이면 전체 목록. 이름 가나다순. 결과가 없으면 빈 리스트(예외 없음).
     */
    suspend fun search(query: String): List<Food>

    /** id로 음식 하나. 없으면 null. */
    suspend fun getById(id: Int): Food?

    /** [food]를 [amountG]그램 먹었을 때의 영양소. NutrientCalculator.calculate에 위임. */
    fun calculate(food: Food, amountG: Double): Nutrients

    /** 화면에 표시할 데이터 출처 문구. */
    fun sourceText(): String
}
