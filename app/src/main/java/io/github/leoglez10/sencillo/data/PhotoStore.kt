package io.github.leoglez10.sencillo.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.util.UUID
import kotlin.math.ceil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PHOTO_PX = 512

/** Keeps a square copy of the picture inside the app, so it survives the original being deleted. */
suspend fun Context.savePhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            val scale = PHOTO_PX.toFloat() / minOf(info.size.width, info.size.height)
            val width = ceil(info.size.width * scale).toInt()
            val height = ceil(info.size.height * scale).toInt()
            val left = (width - PHOTO_PX) / 2
            val top = (height - PHOTO_PX) / 2
            decoder.setTargetSize(width, height)
            decoder.crop = Rect(left, top, left + PHOTO_PX, top + PHOTO_PX)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        val file = File(photoDir(), "${UUID.randomUUID()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        file.name
    }.getOrNull()
}

suspend fun Context.loadPhoto(name: String): ImageBitmap? = withContext(Dispatchers.IO) {
    BitmapFactory.decodeFile(File(photoDir(), name).path)?.asImageBitmap()
}

suspend fun Context.prunePhotos(favorites: List<Favorite>) = withContext(Dispatchers.IO) {
    val used = favorites.map { it.photo }.toSet()
    photoDir().listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
}

private fun Context.photoDir() = File(filesDir, "photos").apply { mkdirs() }
