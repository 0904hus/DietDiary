package com.example.dietdiary

import androidx.test.platform.app.InstrumentationRegistry
import com.example.dietdiary.data.fake.FakeFoodRepository
import com.example.dietdiary.data.fake.FakeMealRepository
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.domain.repository.PhotoStore
import com.example.dietdiary.ui.input.InputViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class InputSaveErrorTest {
    private val deleted = mutableListOf<String>()
    private val photoStore = object : PhotoStore {
        override suspend fun save(sourceUri: String) = "copied:$sourceUri"
        override suspend fun delete(photoUri: String) { deleted += photoUri }
    }

    @Test
    fun 지워진_기록을_수정_저장하면_안내하고_새_사진을_지운다() {
        val vm = InputViewModel(FakeFoodRepository(), FakeMealRepository(withSampleData = false), photoStore)
        val main = InstrumentationRegistry.getInstrumentation()
        main.runOnMainSync {
            vm.load(999)  // 없는 기록
            vm.items += MealItem("쌀밥", 210.0, Nutrients(78.4, 7.1, 0.7))
            vm.photoUri = "content://new"
            vm.save(onDone = {})
        }
        main.waitForIdleSync()

        assertEquals("기록을 찾을 수 없어요. 이미 지워졌을 수 있어요", vm.error)
        assertEquals(listOf("copied:content://new"), deleted)
    }

    @Test
    fun 저장을_연달아_눌러도_기록은_하나만_생긴다() {
        val repo = FakeMealRepository(withSampleData = false)
        val vm = InputViewModel(FakeFoodRepository(), repo, photoStore)
        val main = InstrumentationRegistry.getInstrumentation()
        main.runOnMainSync {
            vm.items += MealItem("쌀밥", 210.0, Nutrients(78.4, 7.1, 0.7))
            vm.save(onDone = {})
            vm.save(onDone = {})
        }
        main.waitForIdleSync()

        assertEquals(1, runBlocking { repo.observeMeals().first() }.size)
    }

    @Test
    fun 음식이_없으면_저장하지_않고_안내한다() {
        val vm = InputViewModel(FakeFoodRepository(), FakeMealRepository(withSampleData = false), photoStore)
        vm.save(onDone = {})
        assertEquals("음식을 하나 이상 담아주세요", vm.error)
    }
}
