package com.shuijiao.app.translation

import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionarySense
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.phonetics.PinyinToZhuyinConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

interface TranslationService {
    suspend fun translate(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): Result<TranslationResult>
}

/**
 * Online translation service supporting Traditional Chinese (zh-TW), English (en),
 * and Vietnamese (vi). Extracts Pinyin romanization when Chinese is involved and
 * derives Zhuyin (Bopomofo) locally.
 */
class OnlineTranslationRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) : TranslationService {

    override suspend fun translate(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Input text is empty"))
        }

        if (source == target) {
            return@withContext Result.success(
                TranslationResult(
                    sourceText = trimmed,
                    translatedText = trimmed,
                    sourceLang = source,
                    targetLang = target
                )
            )
        }

        // Primary: Google Translate public endpoint (returns both accurate zh-TW and Pinyin)
        val primaryResult = runCatching {
            translateWithGoogle(trimmed, source, target)
        }
        if (primaryResult.isSuccess) {
            return@withContext primaryResult
        }

        // Fallback: MyMemory free translation API
        runCatching {
            translateWithMyMemory(trimmed, source, target)
        }
    }

    private fun translateWithGoogle(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): TranslationResult {
        val url = "https://translate.googleapis.com/translate_a/single".toHttpUrl()
            .newBuilder()
            .addQueryParameter("client", "gtx")
            .addQueryParameter("sl", source.code)
            .addQueryParameter("tl", target.code)
            .addQueryParameter("dt", "t")
            .addQueryParameter("dt", "rm")
            .addQueryParameter("dt", "bd")
            .addQueryParameter("dt", "ex")
            .addQueryParameter("q", text)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Android)")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Translation request failed (${response.code})")
            }
            val body = response.body?.string() ?: throw IOException("Empty response body")
            return parseGoogleResponse(body, text, source, target)
        }
    }

    internal fun parseGoogleResponse(
        body: String,
        originalText: String,
        source: AppLanguage,
        target: AppLanguage
    ): TranslationResult {
        val root = JSONArray(body)
        val sentences = root.optJSONArray(0) ?: throw IOException("Unexpected response format")

        val translatedBuilder = StringBuilder()
        var targetRomanization: String? = null
        var sourceRomanization: String? = null

        for (i in 0 until sentences.length()) {
            val segment = sentences.optJSONArray(i) ?: continue
            val translatedPart = segment.optString(0, "")
            if (translatedPart.isNotEmpty() && translatedPart != "null") {
                translatedBuilder.append(translatedPart)
            }
            // Romanization entry: segment[2] is target romanization, segment[3] is source romanization
            if (segment.length() >= 3) {
                val tRom = segment.optString(2, "")
                if (tRom.isNotEmpty() && tRom != "null") {
                    targetRomanization = tRom
                }
            }
            if (segment.length() >= 4) {
                val sRom = segment.optString(3, "")
                if (sRom.isNotEmpty() && sRom != "null") {
                    sourceRomanization = sRom
                }
            }
        }

        val translatedText = translatedBuilder.toString().trim()
        if (translatedText.isEmpty()) {
            throw IOException("No translation returned")
        }

        // Pick whichever romanization corresponds to Traditional Chinese
        val pinyin = when {
            target.isChinese -> targetRomanization
            source.isChinese -> sourceRomanization
            else -> null
        }?.trim()?.takeIf { it.isNotEmpty() }

        val zhuyin = pinyin?.let { PinyinToZhuyinConverter.convert(it) }?.takeIf { it.isNotEmpty() }

        // Parse bilingual dictionary senses (root[1]: [[pos, [terms...], ...], ...])
        val senses = mutableListOf<DictionarySense>()
        val dictArray = root.optJSONArray(1)
        if (dictArray != null) {
            for (i in 0 until dictArray.length()) {
                val entry = dictArray.optJSONArray(i) ?: continue
                val pos = entry.optString(0, "").trim()
                val termsArr = entry.optJSONArray(1) ?: continue
                val meanings = mutableListOf<String>()
                for (j in 0 until termsArr.length()) {
                    val term = termsArr.optString(j, "").trim()
                    if (term.isNotEmpty() && term !in meanings) {
                        meanings.add(term)
                    }
                    if (meanings.size >= 8) break
                }
                if (pos.isNotEmpty() && meanings.isNotEmpty()) {
                    senses.add(DictionarySense(partOfSpeech = pos, meanings = meanings))
                }
            }
        }

        // Parse example sentences (root[13][0]: [[exampleHtml, ...], ...])
        val examples = mutableListOf<String>()
        val exOuter = root.optJSONArray(13)?.optJSONArray(0)
        if (exOuter != null) {
            for (i in 0 until minOf(exOuter.length(), 3)) {
                val raw = exOuter.optJSONArray(i)?.optString(0, "")?.trim().orEmpty()
                val clean = raw.replace(Regex("<[^>]*>"), "").trim()
                if (clean.isNotEmpty()) {
                    examples.add(clean)
                }
            }
        }

        return TranslationResult(
            sourceText = originalText,
            translatedText = translatedText,
            sourceLang = source,
            targetLang = target,
            pinyin = pinyin,
            zhuyin = zhuyin,
            senses = senses,
            examples = examples
        )
    }

    private fun translateWithMyMemory(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): TranslationResult {
        val langPair = "${source.code}|${target.code}"
        val url = "https://api.mymemory.translated.net/get".toHttpUrl()
            .newBuilder()
            .addQueryParameter("q", text)
            .addQueryParameter("langpair", langPair)
            .build()

        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Fallback translation failed (${response.code})")
            }
            val body = response.body?.string() ?: throw IOException("Empty fallback body")
            val json = JSONObject(body)
            val translated = json.optJSONObject("responseData")
                ?.optString("translatedText", "")
                ?.trim()
                .orEmpty()

            if (translated.isEmpty()) {
                throw IOException("Fallback returned empty translation")
            }

            return TranslationResult(
                sourceText = text,
                translatedText = translated,
                sourceLang = source,
                targetLang = target
            )
        }
    }
}
