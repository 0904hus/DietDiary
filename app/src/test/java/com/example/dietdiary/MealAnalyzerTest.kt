package com.example.dietdiary

import com.example.dietdiary.domain.logic.MealAnalyzer
import com.example.dietdiary.domain.logic.PeriodRanges
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealType.BREAKFAST
import com.example.dietdiary.domain.model.MealType.DINNER
import com.example.dietdiary.domain.model.MealType.LUNCH
import com.example.dietdiary.domain.model.MealType.SNACK
import com.example.dietdiary.domain.model.Nutrients
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 명세서 테스트 9~11, 13~17, 19, 21, 23, 24번 포함. 소수 비교는 오차 0.001.
 * 열량을 셈하기 쉽게 대부분 탄수화물만 쓴다 (탄수 100g = 400kcal).
 */
class MealAnalyzerTest {

    private val eps = 0.001

    // 2026-12-15(화) 12:00. 최근 30일 = 2026-11-16 00:00 ~ now
    private val now = LocalDateTime.of(2026, 12, 15, 12, 0)
    private val recent30 = PeriodRanges.recent30(now)

    private fun at(m: Int, d: Int, h: Int = 12, min: Int = 0) = LocalDateTime.of(2026, m, d, h, min)

    private fun carbs(g: Double) = Nutrients(g, 0.0, 0.0)

    /** 음식 한 줄당 영양소를 받아 기록 1건을 만든다. */
    private fun meal(time: LocalDateTime, type: MealType, vararg items: Nutrients) = MealEntry(
        dateTime = time,
        photoUri = null,
        mealType = type,
        items = items.mapIndexed { i, n -> MealItem("음식$i", 100.0, n) },
    )

    /** 열량만 정해서 기록 1건을 만든다. */
    private fun mealKcal(time: LocalDateTime, type: MealType, kcal: Double) = meal(time, type, carbs(kcal / 4))

    private fun assertNutrients(expected: Nutrients, actual: Nutrients) {
        assertEquals("탄수화물", expected.carbs, actual.carbs, eps)
        assertEquals("단백질", expected.protein, actual.protein, eps)
        assertEquals("지방", expected.fat, actual.fat, eps)
    }

    private fun assertKcalStats(total: Double, days: Int, avg: Double, actual: KcalStats) {
        assertEquals("열량 합", total, actual.totalKcal, eps)
        assertEquals("기록이 있는 날 수", days, actual.recordedDays)
        assertEquals("하루 평균", avg, actual.avgKcalPerDay, eps)
    }

    private val zero = Nutrients(0.0, 0.0, 0.0)

    // ---------- 하루 합계와 끼니 수 (dailySummaries) ----------

    @Test
    fun 같은_날_점심_400_저녁_600이면_1000kcal_끼니_2() {
        val result = MealAnalyzer.dailySummaries(
            listOf(mealKcal(at(12, 15, 12), LUNCH, 400.0), mealKcal(at(12, 15, 19), DINNER, 600.0))
        )
        assertEquals(1, result.size)
        assertEquals(LocalDate.of(2026, 12, 15), result[0].date)
        assertEquals(1000.0, result[0].kcal, eps)
        assertEquals(2, result[0].mealCount)
    }

    @Test
    fun 서로_다른_날짜는_날짜_내림차순() {
        val result = MealAnalyzer.dailySummaries(
            listOf(mealKcal(at(12, 13), LUNCH, 500.0), mealKcal(at(12, 15), LUNCH, 300.0))
        )
        assertEquals(listOf(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 13)), result.map { it.date })
        assertEquals(listOf(300.0, 500.0), result.map { it.kcal })
    }

    @Test
    fun 기록이_없으면_빈_리스트() {
        assertTrue(MealAnalyzer.dailySummaries(emptyList()).isEmpty())
    }

    @Test
    fun 같은_날_아침_점심_저녁과_간식_3개면_끼니_6() {
        val day = listOf(
            mealKcal(at(12, 15, 8), BREAKFAST, 100.0),
            mealKcal(at(12, 15, 12), LUNCH, 100.0),
            mealKcal(at(12, 15, 18), DINNER, 100.0),
            mealKcal(at(12, 15, 10), SNACK, 100.0),
            mealKcal(at(12, 15, 15), SNACK, 100.0),
            mealKcal(at(12, 15, 21), SNACK, 100.0),
        )
        val result = MealAnalyzer.dailySummaries(day).single()
        assertEquals(6, result.mealCount)
        assertEquals(600.0, result.kcal, eps)
    }

    @Test
    fun 끼니_수는_음식_개수가_아니라_기록_개수() {
        val breakfast = meal(at(12, 15, 8), BREAKFAST, carbs(50.0), carbs(10.0), carbs(5.0), carbs(10.0))  // 음식 4개
        val snack = meal(at(12, 15, 15), SNACK, carbs(25.0))  // 음식 1개
        val result = MealAnalyzer.dailySummaries(listOf(breakfast, snack)).single()
        assertEquals(2, result.mealCount)
        assertEquals(400.0, result.kcal, eps)  // (75 + 25) × 4
    }

    @Test
    fun 하루_합계는_탄단지_모두로_계산한_열량() {
        val result = MealAnalyzer.dailySummaries(listOf(meal(at(12, 15), LUNCH, Nutrients(10.0, 5.0, 2.0))))
        assertEquals(78.0, result.single().kcal, eps)  // 40 + 20 + 18
    }

    @Test
    fun 자정을_기준으로_날짜가_나뉜다() {
        val lateNight = mealKcal(LocalDateTime.of(2026, 12, 14, 23, 59, 59, 999_999_999), SNACK, 100.0)
        val midnight = mealKcal(at(12, 15, 0), SNACK, 200.0)
        val result = MealAnalyzer.dailySummaries(listOf(lateNight, midnight))
        assertEquals(listOf(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 14)), result.map { it.date })
        assertEquals(listOf(1, 1), result.map { it.mealCount })
    }

    // ---------- 최근 30일 합계와 하루 평균 (kcalStats) ----------

    @Test
    fun 기록이_있는_날로만_나눠_평균() {
        // 12/7(월) 400, 12/9(수) 600, 12/10(목) 800. 12/8(화)는 기록 없음
        val meals = listOf(
            mealKcal(at(12, 7), LUNCH, 400.0),
            mealKcal(at(12, 9), LUNCH, 600.0),
            mealKcal(at(12, 10), LUNCH, 800.0),
        )
        assertKcalStats(1800.0, 3, 600.0, MealAnalyzer.kcalStats(meals, recent30))
    }

    @Test
    fun 같은_날_여러_끼니는_하루로_센다() {
        val meals = listOf(
            mealKcal(at(12, 1, 8), BREAKFAST, 300.0),
            mealKcal(at(12, 1, 19), DINNER, 700.0),
            mealKcal(at(12, 2), LUNCH, 500.0),
        )
        assertKcalStats(1500.0, 2, 750.0, MealAnalyzer.kcalStats(meals, recent30))
    }

    @Test
    fun 시작_시각_기록은_포함하고_1초_전_기록은_뺀다() {
        val start = recent30.start  // 2026-11-16 00:00
        val meals = listOf(mealKcal(start, LUNCH, 400.0), mealKcal(start.minusSeconds(1), LUNCH, 999.0))
        assertKcalStats(400.0, 1, 400.0, MealAnalyzer.kcalStats(meals, recent30))
    }

    @Test
    fun 끝_시각_now_기록은_포함하고_그_뒤는_뺀다() {
        val meals = listOf(mealKcal(now, LUNCH, 400.0), mealKcal(now.plusNanos(1), LUNCH, 999.0))
        assertKcalStats(400.0, 1, 400.0, MealAnalyzer.kcalStats(meals, recent30))
    }

    @Test
    fun 기록이_없으면_모두_0() {
        assertKcalStats(0.0, 0, 0.0, MealAnalyzer.kcalStats(emptyList(), recent30))
    }

    @Test
    fun 기간_밖_기록만_있으면_모두_0() {
        val meals = listOf(mealKcal(at(11, 15), LUNCH, 500.0), mealKcal(at(12, 16), LUNCH, 500.0))
        assertKcalStats(0.0, 0, 0.0, MealAnalyzer.kcalStats(meals, recent30))
    }

    // ---------- 끼니 유형별 합계와 평균 (byMealType) ----------

    @Test
    fun 아침_기록만_있으면_키_4개_중_아침만_값이_있다() {
        val result = MealAnalyzer.byMealType(listOf(meal(at(12, 15, 8), BREAKFAST, Nutrients(60.0, 10.0, 5.0))), recent30)
        assertEquals(MealType.entries.toSet(), result.keys)
        assertNutrients(Nutrients(60.0, 10.0, 5.0), result.getValue(BREAKFAST).total)
        assertNutrients(Nutrients(60.0, 10.0, 5.0), result.getValue(BREAKFAST).avgPerRecordedDay)
        listOf(LUNCH, DINNER, SNACK).forEach {
            assertNutrients(zero, result.getValue(it).total)
            assertNutrients(zero, result.getValue(it).avgPerRecordedDay)
        }
    }

    @Test
    fun 같은_끼니_기록_2개는_합산된다() {
        val meals = listOf(
            meal(at(12, 14, 12), LUNCH, Nutrients(30.0, 10.0, 5.0)),
            meal(at(12, 14, 13), LUNCH, Nutrients(20.0, 5.0, 1.0)),
        )
        val lunch = MealAnalyzer.byMealType(meals, recent30).getValue(LUNCH)
        assertNutrients(Nutrients(50.0, 15.0, 6.0), lunch.total)
        assertNutrients(Nutrients(50.0, 15.0, 6.0), lunch.avgPerRecordedDay)  // 같은 날이라 1일로 나눔
    }

    @Test
    fun 끼니_평균은_기록이_있는_날_수로_나눈다() {
        // 12/7(월) 아침 탄수 60, 12/9(수) 아침 탄수 40, 12/8(화)는 기록 없음
        val meals = listOf(meal(at(12, 7, 8), BREAKFAST, carbs(60.0)), meal(at(12, 9, 8), BREAKFAST, carbs(40.0)))
        val breakfast = MealAnalyzer.byMealType(meals, recent30).getValue(BREAKFAST)
        assertEquals(100.0, breakfast.total.carbs, eps)
        assertEquals(50.0, breakfast.avgPerRecordedDay.carbs, eps)
    }

    @Test
    fun 끼니_평균의_분모는_끼니_종류와_무관하게_기록이_있는_모든_날() {
        // 12/7 아침 60, 12/8 점심만 30, 12/9 아침 40 → 기록이 있는 날 3일
        val meals = listOf(
            meal(at(12, 7, 8), BREAKFAST, carbs(60.0)),
            meal(at(12, 8, 12), LUNCH, carbs(30.0)),
            meal(at(12, 9, 8), BREAKFAST, carbs(40.0)),
        )
        val result = MealAnalyzer.byMealType(meals, recent30)
        assertEquals(100.0, result.getValue(BREAKFAST).total.carbs, eps)
        assertEquals(33.333, result.getValue(BREAKFAST).avgPerRecordedDay.carbs, eps)
        assertEquals(10.0, result.getValue(LUNCH).avgPerRecordedDay.carbs, eps)
        assertNutrients(zero, result.getValue(DINNER).avgPerRecordedDay)
    }

    @Test
    fun 끼니별_기간_밖_기록은_뺀다() {
        // 11/15는 시작 전, 12/15 19시는 now(12시) 뒤
        val meals = listOf(
            meal(at(11, 15), DINNER, carbs(80.0)),
            meal(at(12, 14, 19), DINNER, carbs(20.0)),
            meal(at(12, 15, 19), DINNER, carbs(70.0)),
        )
        val dinner = MealAnalyzer.byMealType(meals, recent30).getValue(DINNER)
        assertEquals(20.0, dinner.total.carbs, eps)
        assertEquals(20.0, dinner.avgPerRecordedDay.carbs, eps)
    }

    @Test
    fun 끼니별_기록이_없으면_키_4개_모두_0() {
        val result = MealAnalyzer.byMealType(emptyList(), recent30)
        assertEquals(MealType.entries.toSet(), result.keys)
        result.values.forEach {
            assertNutrients(zero, it.total)
            assertNutrients(zero, it.avgPerRecordedDay)
        }
    }
}
