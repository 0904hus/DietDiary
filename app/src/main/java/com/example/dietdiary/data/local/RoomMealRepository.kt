package com.example.dietdiary.data.local

import com.example.dietdiary.domain.logic.MealAnalyzer
import com.example.dietdiary.domain.logic.MealValidator
import com.example.dietdiary.domain.model.DailySummary
import com.example.dietdiary.domain.model.DateRange
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealTypeStats
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.domain.repository.PhotoStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room에 저장하는 진짜 [MealRepository].
 * DAO는 기록을 넣고 꺼내기만 하고, 집계는 [MealAnalyzer]가 한다 (명세 'Room 계층').
 * 사진 파일 정리(삭제, 교체)는 여기서 [photoStore]로 처리한다.
 */
class RoomMealRepository(
    private val dao: MealDao,
    private val photoStore: PhotoStore,
) : MealRepository {

    override fun observeMeals(): Flow<List<MealEntry>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getMeal(id: Long): MealEntry? = dao.getById(id)?.toDomain()

    override suspend fun addMeal(entry: MealEntry): Long {
        MealValidator.validate(entry)
        return dao.insertWithItems(entry.toEntity(), entry.toItemEntities())
    }

    override fun observeDailySummaries(): Flow<List<DailySummary>> =
        observeMeals().map { MealAnalyzer.dailySummaries(it) }

    override suspend fun kcalStats(range: DateRange): KcalStats =
        MealAnalyzer.kcalStats(mealsIn(range), range)

    override suspend fun nutrientsByMealType(range: DateRange): Map<MealType, MealTypeStats> =
        MealAnalyzer.byMealType(mealsIn(range), range)

    override suspend fun updateMeal(entry: MealEntry) {
        MealValidator.validate(entry)
        val oldPhoto = dao.getById(entry.id)?.meal?.photoUri
        val updated = dao.replaceWithItems(entry.toEntity(), entry.toItemEntities())
        require(updated) { "존재하지 않는 id: ${entry.id}" }
        // DB가 바뀐 뒤에만 이전 사진을 지운다 (실패하면 기존 기록과 사진이 그대로 남는다)
        if (oldPhoto != null && oldPhoto != entry.photoUri) deletePhotoQuietly(oldPhoto)
    }

    override suspend fun deleteMeal(id: Long) {
        val photo = dao.getById(id)?.meal?.photoUri
        dao.deleteById(id)
        if (photo != null) deletePhotoQuietly(photo)
    }

    /**
     * DB 작업은 이미 끝났으므로 파일을 못 지워도 실패로 알리지 않는다.
     * 예외를 던지면 입력 화면이 저장 실패로 보고 새로 저장한 사진까지 지운다.
     */
    private suspend fun deletePhotoQuietly(photoUri: String) {
        try {
            photoStore.delete(photoUri)
        } catch (_: IOException) {
            // 쓰지 않는 파일만 남는다
        }
    }

    /** DB에서 범위 근처만 꺼낸다. 끝 시각은 밀리초로 내려도 기록이 밀리초 단위라 결과가 같다. */
    private suspend fun mealsIn(range: DateRange): List<MealEntry> =
        dao.getBetween(range.start.toStoredMillis(), range.end.toStoredMillis()).map { it.toDomain() }
}
