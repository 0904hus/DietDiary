package com.example.dietdiary

import com.example.dietdiary.data.asset.FoodJsonParser
import com.example.dietdiary.data.asset.JsonFoodRepository
import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.Nutrients
import kotlinx.coroutines.test.runTest
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonFoodRepositoryTest {

    private val json = """
        {
          "source": "테스트 출처",
          "foods": [
            {"id": 1, "name": "쌀밥", "carbs": 37.33, "protein": 3.36, "fat": 0.32},
            {"id": 2, "name": "김밥", "carbs": 19.98, "protein": 4.84, "fat": 4.55},
            {"id": 3, "name": "볶음밥", "carbs": 28.24, "protein": 6.24, "fat": 5.57}
          ]
        }
    """.trimIndent()

    private val repo = JsonFoodRepository { json }

    @Test
    fun 빈_검색어는_전체를_가나다순으로() = runTest {
        assertEquals(listOf("김밥", "볶음밥", "쌀밥"), repo.search("").map { it.name })
    }

    @Test
    fun 앞뒤_공백을_무시하고_포함_검색() = runTest {
        assertEquals(listOf("김밥", "볶음밥", "쌀밥"), repo.search("  밥 ").map { it.name })
        assertEquals(listOf("볶음밥"), repo.search(" 볶음 ").map { it.name })
        assertEquals(3, repo.search("   ").size)
    }

    @Test
    fun 결과가_없으면_빈_리스트() = runTest {
        assertTrue(repo.search("피자").isEmpty())
    }

    @Test
    fun id로_찾기() = runTest {
        assertEquals("김밥", repo.getById(2)?.name)
        assertNull(repo.getById(999))
    }

    @Test
    fun 출처는_읽은_뒤_JSON의_source() = runTest {
        repo.search("")
        assertEquals("테스트 출처", repo.sourceText())
    }

    @Test
    fun 검색_전에_불러도_JSON의_source() {
        var calls = 0
        val fresh = JsonFoodRepository { calls++; json }
        assertEquals("테스트 출처", fresh.sourceText())
        assertEquals(1, calls)
    }

    @Test
    fun sourceText_뒤_검색해도_파일은_한_번만_읽는다() = runTest {
        var calls = 0
        val fresh = JsonFoodRepository { calls++; json }
        fresh.sourceText()
        assertEquals(3, fresh.search("").size)
        assertEquals("김밥", fresh.getById(2)?.name)
        assertEquals(1, calls)
    }

    @Test
    fun source가_없으면_기본_문구() {
        val catalog = FoodJsonParser.parse("""{"foods": []}""")
        assertEquals(FoodJsonParser.DEFAULT_SOURCE, catalog.source)
    }

    @Test
    fun 파일은_한_번만_읽는다() = runTest {
        var calls = 0
        val counting = JsonFoodRepository { calls++; json }
        counting.search("")
        counting.search("밥")
        counting.getById(1)
        assertEquals(1, calls)
    }

    @Test
    fun 영양소_계산은_NutrientCalculator와_같다() = runTest {
        val rice = repo.getById(1)!!
        assertEquals(NutrientCalculator.calculate(rice.per100g, 210.0), repo.calculate(rice, 210.0))
        assertEquals(Nutrients(37.33, 3.36, 0.32), rice.per100g)
    }

    @Test(expected = JSONException::class)
    fun 필수_필드가_없으면_예외() {
        FoodJsonParser.parse("""{"foods": [{"id": 1, "name": "쌀밥"}]}""")
    }
}