package ru.kkalscan.routes

import io.ktor.http.content.PartData
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray

/**
 * Reads a multipart file part without blocking the Netty event loop.
 * Prefer this over [PartData.FileItem.streamProvider] + [readBytes], which uses runBlocking.
 */
suspend fun readPartFileBytes(part: PartData.FileItem): ByteArray =
    part.provider().readRemaining().readByteArray()
