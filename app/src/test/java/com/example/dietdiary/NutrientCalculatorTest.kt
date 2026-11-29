package com.example.dietdiary

import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.Nutrients
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** 명세서 '테스트' 표의 1~8번과 kcal 계산식. 소수 비교는 오차 0.001을 허용한다. */
class NutrientCalculatorTest {

    private val eps = 0.001

    private fun assertNutrients(expected: Nutrients, actual: Nutrients) {
        assertEquals("탄수화물", expected.carbs, actual.carbs, eps)
        assertEquals("단백질", expected.protein, actual.protein, eps)
        assertEquals("지방", expected.fat, actual.fat, eps)
    }

    @Test
    fun 백그램이면_100g당_값_그대로() {
        val per100g = Nutrients(35.0, 3.0, 0.5)
        assertNutrients(per100g, NutrientCalculator.calculate(per100g, 100.0))
    }

    @Test
    fun 백오십그램이면_1_5배() {
        val result = NutrientCalculator.calculate(Nutrients(35.0, 3.0, 0.5), 150.0)
        assertNutrients(Nutrients(52.5, 4.5, 0.75), result)
    }

    @Test
    fun 이백십그램_탄수_35면_73_5() {
        assertEquals(73.5, NutrientCalculator.calculate(Nutrients(35.0, 3.0, 0.5), 210.0).carbs, eps)
    }

    @Test
    fun 백오십점오그램_탄수_10이면_15_05() {
        assertEquals(15.05, NutrientCalculator.calculate(Nutrients(10.0, 0.0, 0.0), 150.5).carbs, eps)
    }

    @Test
    fun 영그램이면_모두_0() {
        val result = NutrientCalculator.calculate(Nutrients(35.0, 3.0, 0.5), 0.0)
        assertNutrients(Nutrients(0.0, 0.0, 0.0), result)
        assertEquals(0.0, result.kcal, eps)
    }

    @Test
    fun 음수_섭취량이면_IllegalArgumentException() {
        assertThrows(IllegalArgumentException::class.java) {
            NutrientCalculator.calculate(Nutrients(35.0, 3.0, 0.5), -10.0)
        }
    }

    @Test
    fun 여러_항목을_합산한다() {
        val sum = NutrientCalculator.sum(listOf(Nutrients(10.0, 5.0, 2.0), Nutrients(20.0, 1.0, 3.0)))
        assertNutrients(Nutrients(30.0, 6.0, 5.0), sum)
    }

    @Test
    fun 세_항목_합산과_합계_kcal() {
        val items = listOf(Nutrients(73.5, 6.3, 1.05), Nutrients(2.0, 4.0, 1.0), Nutrients(1.2, 0.6, 0.2))
        val sum = NutrientCalculator.sum(items)
        assertNutrients(Nutrients(76.7, 10.9, 2.25), sum)
        // 합계의 kcal = 항목별 kcal의 합
        assertEquals(items.sumOf { it.kcal }, sum.kcal, eps)
    }

    @Test
    fun 빈_리스트_합은_모두_0() {
        assertNutrients(Nutrients(0.0, 0.0, 0.0), NutrientCalculator.sum(emptyList()))
    }

    @Test
    fun kcal은_탄수4_단백질4_지방9() {
        assertEquals(78.0, Nutrients(10.0, 5.0, 2.0).kcal, eps)  // 40 + 20 + 18
        assertEquals(4.0, Nutrients(1.0, 0.0, 0.0).kcal, eps)
        assertEquals(4.0, Nutrients(0.0, 1.0, 0.0).kcal, eps)
        assertEquals(9.0, Nutrients(0.0, 0.0, 1.0).kcal, eps)
    }

    @Test
    fun 계산한_양의_kcal도_같은_식을_따른다() {
        val n = NutrientCalculator.calculate(Nutrients(35.0, 3.0, 0.5), 150.0)  // (52.5, 4.5, 0.75)
        assertEquals(52.5 * 4 + 4.5 * 4 + 0.75 * 9, n.kcal, eps)  // 234.75
    }
}
