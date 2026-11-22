package com.example.dietdiary

import com.example.dietdiary.data.local.MealEntity
import com.example.dietdiary.data.local.MealItemEntity
import com.example.dietdiary.data.local.MealWithItems
import com.example.dietdiary.data.local.storedMillisToLocalDateTime
import com.example.dietdiary.data.local.toDomain
import com.example.dietdiary.data.local.toEntity
import com.example.dietdiary.data.local.toItemEntities
import com.example.dietdiary.data.local.toStoredMillis
import com.example.dietdiary.domain.logic.MealValidator
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealMappersTest {

    private val entry = MealEntry(
        id = 7,
        dateTime = LocalDateTime.of(2026, 11, 22, 8, 30),
        photoUri = "file:///photos/a.jpg",
        mealType = MealType.BREAKFAST,
        items = listOf(
            MealItem("쌀밥", 210.0, Nutrients(78.4, 7.1, 0.7)),
            MealItem("김치", 40.0, Nutrients(1.2, 0.6, 0.2)),
        ),
    )

    @Test
    fun 시각은_저장했다_읽어도_같다() {
        val t = LocalDateTime.of(2026, 11, 22, 8, 30)
        assertEquals(t, storedMillisToLocalDateTime(t.toStoredMillis()))
    }

    @Test
    fun 숫자_순서가_시각_순서와_같다() {
        val earlier = LocalDateTime.of(2026, 11, 22, 8, 0)
        assertTrue(earlier.toStoredMillis() < earlier.plusMinutes(1).toStoredMillis())
    }

    @Test
    fun 밀리초_아래는_버린다() {
        val weekEnd = LocalDateTime.of(2026, 12, 13, 23, 59, 59, 999_999_999)
        assertEquals(
            LocalDateTime.of(2026, 12, 13, 23, 59, 59, 999_000_000),
            storedMillisToLocalDateTime(weekEnd.toStoredMillis()),
        )
    }

    @Test
    fun 엔티티로_바꿨다_되돌리면_같은_기록() {
        val items = entry.toItemEntities().mapIndexed { i, it -> it.copy(id = i + 1L) }
        assertEquals(entry, MealWithItems(entry.toEntity(), items).toDomain())
    }

    @Test
    fun 끼니는_이름으로_저장() {
        assertEquals("BREAKFAST", entry.toEntity().mealType)
    }

    @Test
    fun 음식_줄은_id_오름차순으로_정렬해_입력_순서를_지킨다() {
        val meal = MealEntity(1, 0L, null, "LUNCH")
        val shuffled = listOf(
            MealItemEntity(3, 1, "김치", 40.0, 1.0, 1.0, 1.0),
            MealItemEntity(1, 1, "쌀밥", 210.0, 1.0, 1.0, 1.0),
            MealItemEntity(2, 1, "된장국", 200.0, 1.0, 1.0, 1.0),
        )
        assertEquals(listOf("쌀밥", "된장국", "김치"), MealWithItems(meal, shuffled).toDomain().items.map { it.foodName })
    }

    @Test(expected = IllegalArgumentException::class)
    fun 빈_items는_검증_실패() {
        MealValidator.validate(entry.copy(items = emptyList()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun 섭취량_0g은_검증_실패() {
        MealValidator.validate(entry.copy(items = listOf(entry.items[0].copy(amountG = 0.0))))
    }
}
