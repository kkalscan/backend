package ru.kkalscan.routes

import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.content.PartData
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.close
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MultipartFileReadTest {
    @Test
    fun `routes avoid blocking streamProvider for file parts`() {
        val source = File("src/main/kotlin/ru/kkalscan/routes/ApiRoutes.kt").readText()
        assertFalse(
            source.contains("streamProvider()"),
            "multipart file parts must use suspend provider(), not blocking streamProvider()",
        )
    }

    @Test
    fun `readPartFileBytes reads complete payload`() = runBlocking {
        val bytes = byteArrayOf(1, 2, 3, 4, 5)
        val part = PartData.FileItem(
            provider = { ByteReadChannel(bytes) },
            dispose = {},
            partHeaders = Headers.build {
                append(HttpHeaders.ContentDisposition, "form-data; name=\"photo\"; filename=\"a.jpg\"")
            },
        )
        try {
            assertContentEquals(bytes, readPartFileBytes(part))
        } finally {
            part.dispose()
        }
    }

    @Test
    fun `readPartFileBytes does not block thread while channel is incomplete`() = runBlocking {
        val channel = ByteChannel(autoFlush = true)
        val part = PartData.FileItem(
            provider = { channel },
            dispose = { channel.cancel(null) },
            partHeaders = Headers.build {
                append(HttpHeaders.ContentDisposition, "form-data; name=\"photo\"; filename=\"a.jpg\"")
            },
        )

        val readJob = async {
            readPartFileBytes(part)
        }

        var progressed = false
        val progressJob = async {
            yield()
            progressed = true
        }

        withTimeout(1_000) {
            progressJob.await()
            assertTrue(progressed, "event loop / coroutine dispatcher must stay free while multipart waits")
        }

        channel.writeFully(byteArrayOf(9, 8, 7))
        channel.close()
        assertContentEquals(byteArrayOf(9, 8, 7), withTimeout(1_000) { readJob.await() })
        part.dispose()
    }
}
