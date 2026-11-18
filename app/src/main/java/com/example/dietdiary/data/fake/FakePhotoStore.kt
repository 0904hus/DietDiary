package com.example.dietdiary.data.fake

import com.example.dietdiary.domain.repository.PhotoStore

/** UI 개발용 가짜 구현. 파일을 복사하지 않고 받은 주소를 그대로 돌려준다. */
class FakePhotoStore : PhotoStore {
    override suspend fun save(sourceUri: String): String = sourceUri
    override suspend fun delete(photoUri: String) = Unit
}
