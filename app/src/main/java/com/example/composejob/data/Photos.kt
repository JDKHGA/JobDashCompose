package com.example.composejob.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.UUID

/** A photo in a form: one that's already stored, or one just picked. */
sealed interface Picture {
    data class Stored(val path: String) : Picture
    class Picked(val jpeg: ByteArray) : Picture
}

private val bucket get() = supabase.storage.from("photos")
private fun smallPath(path: String) = path.removeSuffix(".jpg") + "-small.jpg"

fun photoUrl(path: String): String = bucket.publicUrl(path)

/** A version for lists. Only listing photos have one. */
fun smallPhotoUrl(path: String): String = bucket.publicUrl(smallPath(path))

/** Reads a picked image, small enough to load quickly on a phone connection. */
suspend fun readPhoto(context: Context, uri: Uri): Picture.Picked =
    Picture.Picked(shrink(ImageDecoder.createSource(context.contentResolver, uri), 1440))

suspend fun readProfilePhoto(context: Context, uri: Uri): Picture.Picked =
    Picture.Picked(shrink(ImageDecoder.createSource(context.contentResolver, uri), 480))

/** Returns where it was stored. The database only accepts a folder named after the user. */
internal suspend fun storePhoto(photo: Picture.Picked, withSmall: Boolean): String {
    val path = "$myId/${UUID.randomUUID()}.jpg"
    if (withSmall) {
        val small = shrink(ImageDecoder.createSource(ByteBuffer.wrap(photo.jpeg)), 400)
        bucket.upload(smallPath(path), small) { contentType = ContentType.Image.JPEG }
    }
    bucket.upload(path, photo.jpeg) { contentType = ContentType.Image.JPEG }
    return path
}

internal suspend fun deletePhotos(paths: Collection<String>) {
    if (paths.isNotEmpty()) bucket.delete(paths.flatMap { listOf(it, smallPath(it)) })
}

internal suspend fun deleteAllMyPhotos() {
    while (true) {
        val files = bucket.list(myId)
        if (files.isEmpty()) return
        bucket.delete(files.map { "$myId/${it.name}" })
    }
}

private suspend fun shrink(source: ImageDecoder.Source, maxSide: Int): ByteArray =
    withContext(Dispatchers.IO) {
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = minOf(1f, maxSide.toFloat() / maxOf(info.size.width, info.size.height))
            decoder.setTargetSize(
                (info.size.width * scale).toInt().coerceAtLeast(1),
                (info.size.height * scale).toInt().coerceAtLeast(1)
            )
        }
        // The database accepts up to 1 MB
        var quality = 85
        var jpeg = bitmap.toJpeg(quality)
        while (jpeg.size > 900_000 && quality > 15) {
            quality -= 10
            jpeg = bitmap.toJpeg(quality)
        }
        jpeg
    }

private fun Bitmap.toJpeg(quality: Int): ByteArray =
    ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
