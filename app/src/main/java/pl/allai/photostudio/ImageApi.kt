package pl.allai.photostudio

import android.content.Context
import android.net.Uri
import android.util.Base64
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object ImageApi {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.MINUTES)
        .writeTimeout(5, TimeUnit.MINUTES)
        .build()

    suspend fun edit(context: Context, baseUrl: String, apiKey: String, model: String, image: Uri, prompt: String): ByteArray =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val input = context.contentResolver.openInputStream(image) ?: error("Nie można odczytać wybranego zdjęcia.")
            val temp = File.createTempFile("allai-input-", ".img", context.cacheDir)
            try {
                input.use { source -> temp.outputStream().use { target -> source.copyTo(target) } }
                val mime = context.contentResolver.getType(image) ?: "image/jpeg"
                val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("model", model)
                    .addFormDataPart("prompt", prompt)
                    .addFormDataPart("image", "source.${if (mime.contains("png")) "png" else "jpg"}", temp.asRequestBody(mime.toMediaType()))
                    .build()
                val request = request("$baseUrl/images/edits", apiKey).post(body).build()
                parseImage(request)
            } finally { temp.delete() }
        }

    suspend fun generate(baseUrl: String, apiKey: String, model: String, prompt: String): ByteArray =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val json = JSONObject().put("model", model).put("prompt", prompt).put("size", "1024x1024").put("n", 1)
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            parseImage(request("$baseUrl/images/generations", apiKey).post(body).build())
        }

    private fun request(url: String, apiKey: String): Request.Builder {
        val builder = Request.Builder().url(url).header("Accept", "application/json")
        if (apiKey.isNotBlank()) builder.header("Authorization", "Bearer $apiKey")
        return builder
    }

    private fun parseImage(request: Request): ByteArray {
        http.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = runCatching { JSONObject(text).optJSONObject("error")?.optString("message") }.getOrNull()
                error(detail?.takeIf { it.isNotBlank() } ?: "Serwer zwrócił HTTP ${response.code}. Sprawdź adres API, model i klucz.")
            }
            val item = JSONObject(text).optJSONArray("data")?.optJSONObject(0)
                ?: error("API nie zwróciło obrazu. Sprawdź, czy endpoint obsługuje Images API.")
            val encoded = item.optString("b64_json")
            if (encoded.isNotBlank()) return Base64.decode(encoded, Base64.DEFAULT)
            val url = item.optString("url")
            if (url.isBlank()) error("Odpowiedź API nie zawiera obrazu ani adresu URL.")
            http.newCall(Request.Builder().url(url).build()).execute().use { imageResponse ->
                if (!imageResponse.isSuccessful) error("Nie udało się pobrać wygenerowanego obrazu.")
                return imageResponse.body?.bytes() ?: error("Pusty plik obrazu.")
            }
        }
    }
}
