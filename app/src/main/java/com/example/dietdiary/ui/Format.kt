package com.example.dietdiary.ui

import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients

/** 화면 표시용 끼니 이름 */
val MealType.label: String
    get() = when (this) {
        MealType.BREAKFAST -> "조식"
        MealType.LUNCH -> "중식"
        MealType.DINNER -> "석식"
        MealType.SNACK -> "간식/음료"
    }

/** 소수점 첫째 자리까지 */
fun Double.f1(): String = "%.1f".format(this)

fun Nutrients.summary(): String =
    "탄수화물 ${carbs.f1()}g · 단백질 ${protein.f1()}g · 지방 ${fat.f1()}g"
