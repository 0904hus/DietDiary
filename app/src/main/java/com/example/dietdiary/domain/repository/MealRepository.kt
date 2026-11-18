package com.example.dietdiary.domain.repository

import com.example.dietdiary.domain.model.DailySummary
import com.example.dietdiary.domain.model.DateRange
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealTypeStats
import kotlinx.coroutines.flow.Flow

/**
 * 목록, 상세, 입력, 분석 화면이 쓰는 함수 여덟 개.
 * 기록이 없는 날은 통계에서 빼고, 평균은 기록이 있는 날 수로만 나눈다.
 */
interface MealRepository {

    /** 최신 날짜순 전체 기록. 기록이 바뀔 때마다 새로 내보낸다. */
    fun observeMeals(): Flow<List<MealEntry>>

    /** 기록 한 건. 없으면 null. */
    suspend fun getMeal(id: Long): MealEntry?

    /**
     * 저장하고 새 id를 돌려준다 (entry.id는 무시).
     * @throws IllegalArgumentException amountG가 0 이하인 음식이 있거나 items가 비어 있을 때
     */
    suspend fun addMeal(entry: MealEntry): Long

    /** 날짜 내림차순 일별 요약. 기록이 없는 날은 빠진다. */
    fun observeDailySummaries(): Flow<List<DailySummary>>

    /** 기간의 열량 합, 기록이 있는 날 수, 하루 평균. 기록이 없으면 (0.0, 0, 0.0). */
    suspend fun kcalStats(range: DateRange): KcalStats

    /** 기간의 끼니별 합계와 하루 평균. 끼니 네 종류 키를 항상 포함하고, 기록 없는 끼니는 0. */
    suspend fun nutrientsByMealType(range: DateRange): Map<MealType, MealTypeStats>

    /**
     * id가 같은 기록을 덮어쓴다.
     * @throws IllegalArgumentException 없는 id, items가 비어 있음, amountG가 0 이하인 음식이 있음
     */
    suspend fun updateMeal(entry: MealEntry)

    /** 기록과 사진 파일을 삭제한다. 없는 id이면 아무 일도 하지 않는다. */
    suspend fun deleteMeal(id: Long)
}
