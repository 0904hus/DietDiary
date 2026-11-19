package com.example.dietdiary.data.asset

import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.Food
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.domain.repository.FoodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** foods.json 한 파일의 내용 */
data class FoodCatalog(val source: String, val foods: List<Food>)

/** foods.json 문자열을 [FoodCatalog]로 바꾼다. 안드로이드 Context에 의존하지 않는다. */
object FoodJsonParser {
    const val DEFAULT_SOURCE = "식품의약품안전처 식품영양성분 데이터베이스"

    /** @throws org.json.JSONException 형식이 틀리거나 필수 필드가 없을 때 */
    fun parse(json: String): FoodCatalog {
        val root = JSONObject(json)
        val array = root.getJSONArray("foods")
        val foods = (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Food(
                id = o.getInt("id"),
                name = o.getString("name"),
                per100g = Nutrients(
                    carbs = o.getDouble("carbs"),
                    protein = o.getDouble("protein"),
                    fat = o.getDouble("fat"),
                ),
            )
        }
        return FoodCatalog(root.optString("source").ifBlank { DEFAULT_SOURCE }, foods)
    }
}

/**
 * assets/foods.json에서 읽는 진짜 [FoodRepository].
 * [loadJson]은 JSON 문자열을 돌려주는 함수로, 처음 필요할 때 딱 한 번 불린다.
 * (앱에서는 assets를 읽고, 테스트에서는 문자열을 바로 넘긴다.)
 *
 * search/getById는 첫 로딩을 IO 스레드에서 한다. sourceText()가 먼저 불리면 부른 스레드에서
 * 읽는다 (파일이 약 10KB라 한 번이면 몇 ms).
 */
class JsonFoodRepository(private val loadJson: () -> String) : FoodRepository {

    private class Loaded(val catalog: FoodCatalog) {
        val byId: Map<Int, Food> = catalog.foods.associateBy { it.id }
    }

    // 기본 lazy는 동기화돼 있어 여러 스레드가 동시에 불러도 loadJson은 한 번만 실행된다.
    private val loaded by lazy { Loaded(FoodJsonParser.parse(loadJson())) }

    private suspend fun loadedOnIo(): Loaded = withContext(Dispatchers.IO) { loaded }

    override suspend fun search(query: String): List<Food> {
        val q = query.trim()
        return loadedOnIo().catalog.foods
            .filter { q.isEmpty() || it.name.contains(q) }
            .sortedBy { it.name }
    }

    override suspend fun getById(id: Int): Food? = loadedOnIo().byId[id]

    override fun calculate(food: Food, amountG: Double): Nutrients =
        NutrientCalculator.calculate(food.per100g, amountG)

    override fun sourceText(): String = loaded.catalog.source
}