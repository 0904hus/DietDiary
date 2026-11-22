package com.example.dietdiary.data.local

import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * LocalDateTime ↔ Long 변환. 시간대 없이 화면에 보이는 시각을 그대로 UTC로 간주해 숫자로 바꾼다.
 * 기기 시간대가 바뀌어도 "8시 아침"은 계속 8시로 보이고, 숫자 순서 = 시각 순서라 정렬·BETWEEN이 그대로 된다.
 * 밀리초 아래(나노초)는 버린다.
 */
fun LocalDateTime.toStoredMillis(): Long = toInstant(ZoneOffset.UTC).toEpochMilli()

fun storedMillisToLocalDateTime(millis: Long): LocalDateTime =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC)

/** @Relation 순서는 보장되지 않으므로 MealItemEntity.id 오름차순으로 정렬해 입력 순서를 지킨다. */
fun MealWithItems.toDomain(): MealEntry = MealEntry(
    id = meal.id,
    dateTime = storedMillisToLocalDateTime(meal.dateTime),
    photoUri = meal.photoUri,
    mealType = MealType.valueOf(meal.mealType),
    items = items.sortedBy { it.id }.map {
        MealItem(it.foodName, it.amountG, Nutrients(it.carbs, it.protein, it.fat))
    }
)

fun MealEntry.toEntity(): MealEntity = MealEntity(
    id = id,
    dateTime = dateTime.toStoredMillis(),
    photoUri = photoUri,
    mealType = mealType.name
)

/** mealId는 저장할 때 DAO가 채운다. */
fun MealEntry.toItemEntities(): List<MealItemEntity> = items.map {
    MealItemEntity(
        mealId = id,
        foodName = it.foodName,
        amountG = it.amountG,
        carbs = it.nutrients.carbs,
        protein = it.nutrients.protein,
        fat = it.nutrients.fat
    )
}
