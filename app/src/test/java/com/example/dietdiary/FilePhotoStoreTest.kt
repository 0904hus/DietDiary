package com.example.dietdiary

import com.example.dietdiary.data.photo.FilePhotoStore
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FilePhotoStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    private val bytes = ByteArray(20_000) { (it % 251).toByte() }
    private lateinit var photosDir: File

    @Before
    fun setUp() {
        photosDir = File(tmp.root, "photos")  // 아직 없는 폴더
    }

    private fun store(open: (String) -> InputStream? = { ByteArrayInputStream(bytes) }) =
        FilePhotoStore(photosDir, open)

    private fun fileOf(uri: String) = File(URI(uri))

    private suspend fun assertIOException(block: suspend () -> Unit) {
        try {
            block()
        } catch (_: IOException) {
            return
        }
        fail("IOException이 나야 한다")
    }

    @Test
    fun 저장하면_폴더를_만들고_UUID_이름으로_내용을_복사한다() = runTest {
        val uri = store().save("content://photo/1")
        val file = fileOf(uri)

        assertTrue(uri.startsWith("file:///"))
        assertEquals(photosDir.canonicalFile, file.canonicalFile.parentFile)
        assertEquals(file.name, UUID.fromString(file.name).toString())
        assertArrayEquals(bytes, file.readBytes())
    }

    @Test
    fun 받은_주소를_그대로_열고_다_쓰면_닫는다() = runTest {
        var opened: String? = null
        var closed = false
        store {
            opened = it
            object : ByteArrayInputStream(bytes) {
                override fun close() { closed = true }
            }
        }.save("content://photo/1")

        assertEquals("content://photo/1", opened)
        assertTrue(closed)
    }

    @Test
    fun 같은_사진을_두_번_저장하면_서로_다른_파일() = runTest {
        val store = store()
        assertNotEquals(store.save("content://photo/1"), store.save("content://photo/1"))
        assertEquals(2, photosDir.listFiles()!!.size)
    }

    @Test
    fun 주소를_열_수_없으면_IOException() = runTest {
        assertIOException { store { null }.save("content://none") }
        assertIOException { store { throw IOException("없음") }.save("content://none") }
    }

    @Test
    fun 권한이_없으면_IOException으로_바꿔_던진다() = runTest {
        assertIOException { store { throw SecurityException("권한 없음") }.save("content://denied") }
    }

    @Test
    fun 복사하다_실패하면_쓰다_만_파일을_남기지_않는다() = runTest {
        val errors = listOf(IOException("끊김"), IllegalStateException("끊김"))
        errors.forEach { error ->
            val broken = object : InputStream() {
                private var first = true
                override fun read(): Int = throw error
                override fun read(b: ByteArray, off: Int, len: Int): Int {
                    if (!first) throw error
                    first = false
                    return 10
                }
            }
            assertIOException { store { broken }.save("content://broken") }
            assertEquals(0, photosDir.listFiles()!!.size)
        }
    }

    @Test
    fun 폴더를_만들_수_없으면_IOException() = runTest {
        photosDir.writeText("같은 이름의 파일")
        assertIOException { store().save("content://photo/1") }
    }

    @Test
    fun 삭제하면_그_파일만_지워진다() = runTest {
        val store = store()
        val a = store.save("content://a")
        val b = store.save("content://b")
        store.delete(a)

        assertFalse(fileOf(a).exists())
        assertTrue(fileOf(b).exists())
    }

    @Test
    fun 이미_없는_파일을_삭제해도_예외가_없다() = runTest {
        val store = store()
        val uri = store.save("content://a")
        store.delete(uri)
        store.delete(uri)
    }

    @Test
    fun 사진_폴더_밖의_파일은_지우지_않는다() = runTest {
        photosDir.mkdirs()
        val outside = tmp.newFile("outside")
        val store = store()
        store.delete(outside.toPath().toUri().toString())
        store.delete(photosDir.toPath().toUri().toString().trimEnd('/') + "/../outside")

        assertTrue(outside.exists())
    }

    @Test
    fun content_주소나_잘못된_주소를_삭제해도_예외가_없다() = runTest {
        val store = store()
        store.delete("content://photo/1")
        store.delete("잘못된 주소 %%")
        store.delete("")
    }

    @Test
    fun 있는데_지울_수_없으면_IOException() = runTest {
        // 비어 있지 않은 폴더는 File.delete()로 지워지지 않는다
        val stuck = File(photosDir, "stuck").apply { mkdirs() }
        File(stuck, "child").writeText("x")
        assertIOException { store().delete(stuck.toPath().toUri().toString()) }
        assertTrue(stuck.exists())
    }
}
