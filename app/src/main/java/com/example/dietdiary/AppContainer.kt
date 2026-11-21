package com.example.dietdiary

import android.content.Context
import com.example.dietdiary.data.asset.JsonFoodRepository
import com.example.dietdiary.data.fake.FakeMealRepository
import com.example.dietdiary.data.fake.FakePhotoStore
import com.example.dietdiary.domain.repository.FoodRepository
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.domain.repository.PhotoStore

/**
 * 앱 전체가 쓰는 Repository를 한 곳에서 만들어 돌려준다.
 *
 * 음식은 진짜 구현(JsonFoodRepository, assets/foods.json)이, 나머지는 아직 가짜(Fake) 구현이 연결돼 있다. A가 진짜 구현(Room, assets, 사진 저장)을 완성하면
 * 이 파일의 `FakeXxx()`만 진짜 클래스로 바꾸면 되고, ui/ 쪽 코드는 고치지 않는다.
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
    val mealRepository: MealRepository by lazy { FakeMealRepository() }
    val photoStore: PhotoStore by lazy { FakePhotoStore() }
}
