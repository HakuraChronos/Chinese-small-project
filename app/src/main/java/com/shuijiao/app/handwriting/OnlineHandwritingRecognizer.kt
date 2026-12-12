package com.shuijiao.app.handwriting

import com.shuijiao.app.model.DrawnStroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Lightweight online Traditional Chinese handwriting recognizer (supports single characters
 * and multi-character phrases like "喜歡") used immediately while the offline ML Kit model
 * is still downloading.
 */
class OnlineHandwritingRecognizer(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun recognize(
        strokes: List<DrawnStroke>,
        canvasWidth: Float,
        canvasHeight: Float,
        preContext: String = "",
        maxCandidates: Int = 10
    ): List<String> = withContext(Dispatchers.IO) {
        if (strokes.isEmpty()) return@withContext emptyList()

        val baseTime = strokes.firstOrNull()?.points?.firstOrNull()?.timestamp ?: 0L
        val inkArray = JSONArray()
        for (stroke in strokes) {
            if (stroke.points.isEmpty()) continue
            val xs = JSONArray()
            val ys = JSONArray()
            val ts = JSONArray()
            for (pt in stroke.points) {
                xs.put(pt.x.toInt())
                ys.put(pt.y.toInt())
                ts.put((pt.timestamp - baseTime).coerceAtLeast(0L))
            }
            val strokeJson = JSONArray().apply {
                put(xs)
                put(ys)
                put(ts)
            }
            inkArray.put(strokeJson)
        }

        val writingGuide = JSONObject().apply {
            put("writing_area_width", canvasWidth.toInt().coerceAtLeast(300))
            put("writing_area_height", canvasHeight.toInt().coerceAtLeast(200))
        }

        val reqObj = JSONObject().apply {
            put("writing_guide", writingGuide)
            put("ink", inkArray)
            put("language", "zh_TW")
            put("pre_context", preContext.takeLast(10))
        }

        val payload = JSONObject().apply {
            put("options", "enable_pre_space")
            put("requests", JSONArray().put(reqObj))
        }

        val request = Request.Builder()
            .url("https://inputtools.google.com/request?itc=zh-hant-t-i0-handwrit&app=demopage")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val body = response.body?.string() ?: return@use emptyList()
                parseResponse(body, maxCandidates)
            }
        }.getOrDefault(emptyList())
    }

    internal fun parseResponse(body: String, maxCandidates: Int = 10): List<String> {
        val root = JSONArray(body)
        if (root.optString(0) != "SUCCESS") return emptyList()
        val results = root.optJSONArray(1) ?: return emptyList()
        val firstGroup = results.optJSONArray(0) ?: return emptyList()
        val candidatesJson = firstGroup.optJSONArray(1) ?: return emptyList()

        val list = mutableListOf<String>()
        for (i in 0 until candidatesJson.length()) {
            val text = candidatesJson.optString(i, "").trim()
            if (text.isNotEmpty() && text !in list) {
                list.add(text)
            }
            if (list.size >= maxCandidates) break
        }
        return list
    }
}
