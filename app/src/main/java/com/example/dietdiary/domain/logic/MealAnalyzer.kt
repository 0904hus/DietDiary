package com.example.dietdiary.domain.logic

import com.example.dietdiary.domain.model.DailySummary
import com.example.dietdiary.domain.model.DateRange
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealTypeStats
import com.example.dietdiary.domain.model.Nutrients

/**
 * 기록 목록을 집계하는 순수 함수. 평균은 기간 안에서 기록이 하나라도 있는 날 수로 나눈다
 * (끼니 종류와 무관, 기록 없는 날 제외).
 */
object MealAnalyzer {

    /** 날짜별로 묶어 열량 합과 기록 개수(mealCount)를 계산. 날짜 내림차순. */
    fun dailySummaries(meals: List<MealEntry>): List<DailySummary> =
        meals.groupBy { it.dateTime.toLocalDate() }
            .map { (date, list) ->
                DailySummary(date, list.sumOf { it.nutrients.kcal }, list.size)
            }
            .sortedByDescending { it.date }

    /** 범위 안 기록으로 열량 합, 기록일 수, 하루 평균을 계산. 기록이 없으면 (0.0, 0, 0.0). */
    fun kcalStats(meals: List<MealEntry>, range: DateRange): KcalStats {
        val inRange = filterRange(meals, range)
        val days = recordedDays(inRange)
        val total = inRange.sumOf { it.nutrients.kcal }
        return KcalStats(total, days, if (days == 0) 0.0 else total / days)
    }

    /** 끼니 네 종류 키를 모두 포함. 해당 끼니 기록이 없으면 0. */
    fun byMealType(meals: List<MealEntry>, range: DateRange): Map<MealType, MealTypeStats> {
        val inRange = filterRange(meals, range)
        val days = recordedDays(inRange)
        return MealType.entries.associateWith { type ->
            val total = NutrientCalculator.sum(
                inRange.filter { it.mealType == type }.map { it.nutrients }
            )
            val avg = if (days == 0) {
                Nutrients(0.0, 0.0, 0.0)
            } else {
                Nutrients(total.carbs / days, total.protein / days, total.fat / days)
            }
            MealTypeStats(total, avg)
        }
    }

    private fun filterRange(meals: List<MealEntry>, range: DateRange): List<MealEntry> =
        meals.filter { !it.dateTime.isBefore(range.start) && !it.dateTime.isAfter(range.end) }

    private fun recordedDays(meals: List<MealEntry>): Int =
        meals.map { it.dateTime.toLocalDate() }.distinct().size
}
