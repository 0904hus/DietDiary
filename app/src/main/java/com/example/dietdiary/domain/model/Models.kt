package com.example.dietdiary.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/** 끼니. 화면 표시: 조식, 중식, 석식, 간식/음료 */
enum class MealType { BREAKFAST, LUNCH, DINNER, SNACK }

/** 분석 기간 (두 끝 포함) */
data class DateRange(val start: LocalDateTime, val end: LocalDateTime)

data class KcalStats(
    val totalKcal: Double,
    val recordedDays: Int,       // 기록이 있는 날 수
    val avgKcalPerDay: Double    // totalKcal ÷ recordedDays (기록 없으면 0.0)
)

data class MealTypeStats(
    val total: Nutrients,
    val avgPerRecordedDay: Nutrients  // total ÷ recordedDays (기간 내 기록이 있는 모든 날 수)
)

data class Nutrients(
    val carbs: Double,    // g
    val protein: Double,  // g
    val fat: Double       // g
) {
    val kcal: Double get() = carbs * 4 + protein * 4 + fat * 9
}

data class Food(
    val id: Int,
    val name: String,
    val per100g: Nutrients   // 100g당 값
)

/** 한 끼에 담긴 음식 한 줄 (예: 밥 210g) */
data class MealItem(
    val foodName: String,
    val amountG: Double,
    val nutrients: Nutrients // 저장 시점에 계산해 함께 저장
)

/** 한 끼 = 기록 1건 */
data class MealEntry(
    val id: Long = 0,
    val dateTime: LocalDateTime,
    val photoUri: String?,
    val mealType: MealType,
    val items: List<MealItem>  // 밥, 국, 반찬1, 반찬2 ...
) {
    val nutrients: Nutrients   // 음식별 영양소의 합
        get() = Nutrients(
            items.sumOf { it.nutrients.carbs },
            items.sumOf { it.nutrients.protein },
            items.sumOf { it.nutrients.fat }
        )
}

data class DailySummary(
    val date: LocalDate,
    val kcal: Double,
    val mealCount: Int       // 기록(끼니) 개수
)
