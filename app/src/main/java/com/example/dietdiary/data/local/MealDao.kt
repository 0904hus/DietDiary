package com.example.dietdiary.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** 기록을 넣고 꺼내기만 한다. 집계는 MealAnalyzer가 한다. */
@Dao
interface MealDao {
    @Insert suspend fun insertMeal(m: MealEntity): Long
    @Insert suspend fun insertItems(items: List<MealItemEntity>)
    @Update suspend fun updateMeal(m: MealEntity): Int  // 바뀐 행 수

    @Query("DELETE FROM meal_item WHERE mealId = :mealId")
    suspend fun deleteItems(mealId: Long)

    @Query("DELETE FROM meal WHERE id = :id")  // meal_item은 CASCADE로 함께 삭제
    suspend fun deleteById(id: Long)

    @Transaction @Query("SELECT * FROM meal ORDER BY dateTime DESC")
    fun observeAll(): Flow<List<MealWithItems>>

    @Transaction @Query("SELECT * FROM meal WHERE id = :id")
    suspend fun getById(id: Long): MealWithItems?

    @Transaction @Query("SELECT * FROM meal WHERE dateTime BETWEEN :from AND :to")
    suspend fun getBetween(from: Long, to: Long): List<MealWithItems>

    /** 기록과 음식 줄을 한 트랜잭션으로 저장하고 새 id를 돌려준다. */
    @Transaction
    suspend fun insertWithItems(meal: MealEntity, items: List<MealItemEntity>): Long {
        val id = insertMeal(meal.copy(id = 0))
        insertItems(items.map { it.copy(id = 0, mealId = id) })
        return id
    }

    /** 기록을 갱신하고 음식 줄을 통째로 바꾼다. 없는 id면 아무것도 바꾸지 않고 false. */
    @Transaction
    suspend fun replaceWithItems(meal: MealEntity, items: List<MealItemEntity>): Boolean {
        if (updateMeal(meal) == 0) return false
        deleteItems(meal.id)
        insertItems(items.map { it.copy(id = 0, mealId = meal.id) })
        return true
    }
}
