package com.example.dietdiary

import android.content.Context
import android.net.Uri
import androidx.room.Room
import com.example.dietdiary.data.asset.JsonFoodRepository
import com.example.dietdiary.data.local.AppDatabase
import com.example.dietdiary.data.local.RoomMealRepository
import com.example.dietdiary.data.photo.FilePhotoStore
import com.example.dietdiary.domain.repository.FoodRepository
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.domain.repository.PhotoStore
import java.io.File

/**
 * 앱 전체가 쓰는 Repository를 한 곳에서 만들어 돌려준다.
 *
 * 음식(JsonFoodRepository, assets/foods.json), 기록(RoomMealRepository, Room DB),
 * 사진(FilePhotoStore, filesDir/photos) 모두 진짜 구현이 연결돼 있다.
 * (소유: A. B는 이 파일을 읽기만 하고 화면에서는 아래 세 값을 가져다 쓴다.)
 *
 * 사용 예 (ViewModel 안에서):
 *   private val repo = AppContainer.mealRepository
 */
object AppContainer {
    private lateinit var appContext: Context

    /** [DietDiaryApp.onCreate]에서 한 번 부른다. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val foodRepository: FoodRepository by lazy {
        JsonFoodRepository { appContext.assets.open("foods.json").bufferedReader().use { it.readText() } }
    }
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "dietdiary.db").build()
    }

    val mealRepository: MealRepository by lazy { RoomMealRepository(database.mealDao(), photoStore) }
    val photoStore: PhotoStore by lazy {
        FilePhotoStore(File(appContext.filesDir, "photos")) { appContext.contentResolver.openInputStream(Uri.parse(it)) }
    }
}
