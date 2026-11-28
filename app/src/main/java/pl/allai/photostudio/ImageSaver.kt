package pl.allai.photostudio

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.MediaStore
import java.io.IOException

object ImageSaver {
    fun save(context: Context, bytes: ByteArray): String {
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Otrzymany plik nie jest prawidłowym obrazem.")
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ALL_AI_PHOTO_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ALL AI PHOTO")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Android nie pozwolił utworzyć pliku w galerii.")
        try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)) throw IOException("Nie udało się zapisać obrazu.")
            } ?: error("Nie można otworzyć pliku do zapisu.")
        } catch (e: Exception) {
            context.contentResolver.delete(uri, null, null)
            throw e
        }
        return uri.toString()
    }
}
