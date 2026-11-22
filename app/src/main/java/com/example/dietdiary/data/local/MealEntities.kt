package com.example.dietdiary.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** 식사 1건 (한 끼). */
@Entity(tableName = "meal")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTime: Long,        // LocalDateTime을 UTC로 간주한 epoch millis (MealMappers 참고)
    val photoUri: String?,
    val mealType: String       // MealType.name
)

/** 한 끼에 담긴 음식 한 줄. 영양소는 저장 시점의 값이다. */
@Entity(
    tableName = "meal_item",
    foreignKeys = [ForeignKey(
        entity = MealEntity::class,
        parentColumns = ["id"],
        childColumns = ["mealId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("mealId")]
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val foodName: String,
    val amountG: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double
)

data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val items: List<MealItemEntity>
)
