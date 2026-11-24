package com.example.dietdiary.data.photo

import com.example.dietdiary.domain.repository.PhotoStore
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * 사진을 [photosDir]에 UUID 이름으로 복사하는 진짜 [PhotoStore].
 * Context 대신 저장 폴더와 [openSource](주소를 여는 함수, 못 열면 null)만 받는다.
 * (앱에서는 filesDir/photos와 ContentResolver, 테스트에서는 임시 폴더와 바이트 배열을 넘긴다.)
 */
class FilePhotoStore(
    private val photosDir: File,
    private val openSource: (String) -> InputStream?,
) : PhotoStore {

    /** @throws IOException 주소를 읽을 수 없거나 파일을 쓸 수 없을 때. 쓰다 만 파일은 남기지 않는다. */
    override suspend fun save(sourceUri: String): String = withContext(Dispatchers.IO) {
        val input = try {
            openSource(sourceUri)
        } catch (e: RuntimeException) {  // 권한 없음(SecurityException), 잘못된 주소 등
            throw IOException("사진을 열 수 없습니다: $sourceUri", e)
        } ?: throw IOException("사진을 열 수 없습니다: $sourceUri")

        input.use {
            if (!photosDir.isDirectory && !photosDir.mkdirs() && !photosDir.isDirectory) {
                throw IOException("사진 폴더를 만들 수 없습니다: $photosDir")
            }
            val target = File(photosDir, UUID.randomUUID().toString())
            try {
                target.outputStream().use { output -> input.copyTo(output) }
                ensureActive()
            } catch (e: Throwable) {
                target.delete()
                if (e is RuntimeException && e !is CancellationException) {
                    throw IOException("사진을 복사할 수 없습니다: $sourceUri", e)
                }
                throw e
            }
            target.toPath().toUri().toString()  // file:///...
        }
    }

    /**
     * 파일이 이미 없거나 [photosDir] 바로 아래 파일이 아니면(예: 예전 기록의 content:// 주소) 아무 일도 하지 않는다.
     * @throws IOException 파일이 있는데 지우지 못했을 때
     */
    override suspend fun delete(photoUri: String) = withContext(Dispatchers.IO) {
        val file = ownedFile(photoUri) ?: return@withContext
        if (!file.delete() && file.exists()) throw IOException("사진을 지울 수 없습니다: $photoUri")
    }

    private fun ownedFile(photoUri: String): File? {
        val file = try {
            val uri = URI(photoUri)
            if (uri.scheme != "file") return null
            File(uri)
        } catch (_: Exception) {  // 주소 형식이 아님
            return null
        }
        return file.canonicalFile.takeIf { it.parentFile == photosDir.canonicalFile }
    }
}
