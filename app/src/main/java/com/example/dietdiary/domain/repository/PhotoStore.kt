package com.example.dietdiary.domain.repository

import java.io.IOException

/**
 * 사진 파일을 앱 전용 저장소에 복사하고 지운다.
 * 사진은 선택 사항이라 없으면 photoUri를 null로 두고 이 함수를 부르지 않는다.
 * B는 save만 부른다. delete는 MealRepository(deleteMeal, updateMeal)가 A쪽에서 처리한다.
 */
interface PhotoStore {

    /**
     * 카메라·갤러리가 준 주소를 filesDir/photos/에 복사하고 새 주소를 돌려준다.
     * @throws IOException 읽을 수 없는 주소일 때
     */
    @Throws(IOException::class)
    suspend fun save(sourceUri: String): String

    /** 파일 삭제. 파일이 없으면 아무 일도 하지 않는다. */
    suspend fun delete(photoUri: String)
}
