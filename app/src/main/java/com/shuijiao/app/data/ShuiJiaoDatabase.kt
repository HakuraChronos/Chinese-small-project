package com.shuijiao.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.phonetics.PinyinToZhuyinConverter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.Normalizer

class ShuiJiaoDatabase(
    private val context: Context
) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE dictionary_entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                traditional TEXT NOT NULL,
                simplified TEXT NOT NULL,
                pinyin TEXT NOT NULL,
                pinyin_plain TEXT NOT NULL,
                zhuyin TEXT NOT NULL,
                han_viet TEXT NOT NULL,
                han_viet_plain TEXT NOT NULL,
                pos TEXT NOT NULL,
                english TEXT NOT NULL,
                vietnamese TEXT NOT NULL,
                vietnamese_plain TEXT NOT NULL,
                tocfl_band TEXT NOT NULL,
                example TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_dict_trad ON dictionary_entries(traditional)")
        db.execSQL("CREATE INDEX idx_dict_simp ON dictionary_entries(simplified)")
        db.execSQL("CREATE INDEX idx_dict_pinyin ON dictionary_entries(pinyin_plain)")

        db.execSQL(
            """
            CREATE TABLE bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                source_text TEXT NOT NULL,
                translated_text TEXT NOT NULL,
                source_lang TEXT NOT NULL,
                target_lang TEXT NOT NULL,
                pinyin TEXT,
                zhuyin TEXT,
                han_viet TEXT,
                tocfl_band TEXT,
                created_at INTEGER NOT NULL,
                UNIQUE(source_text, source_lang, target_lang)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE search_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                source_text TEXT NOT NULL,
                translated_text TEXT NOT NULL,
                source_lang TEXT NOT NULL,
                target_lang TEXT NOT NULL,
                pinyin TEXT,
                zhuyin TEXT,
                han_viet TEXT,
                tocfl_band TEXT,
                is_offline INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                UNIQUE(source_text, source_lang, target_lang)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS srs_progress (
                traditional TEXT PRIMARY KEY,
                box INTEGER NOT NULL DEFAULT 0,
                next_review_at INTEGER NOT NULL DEFAULT 0,
                review_count INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        seedOfflineDictionary(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS srs_progress (
                    traditional TEXT PRIMARY KEY,
                    box INTEGER NOT NULL DEFAULT 0,
                    next_review_at INTEGER NOT NULL DEFAULT 0,
                    review_count INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    private fun seedOfflineDictionary(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            context.assets.open("offline_dictionary.tsv").use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                    // Skip header line
                    reader.readLine()
                    var line = reader.readLine()
                    while (line != null) {
                        val parts = line.split('\t')
                        if (parts.size >= 9) {
                            val trad = parts[0].trim()
                            val simp = parts[1].trim()
                            val pinyin = parts[2].trim()
                            val hanViet = parts[3].trim()
                            val pos = parts[4].trim()
                            val english = parts[5].trim()
                            val vietnamese = parts[6].trim()
                            val tocfl = parts[7].trim()
                            val example = parts[8].trim()
                            val zhuyin = PinyinToZhuyinConverter.convert(pinyin)

                            val cv = ContentValues().apply {
                                put("traditional", trad)
                                put("simplified", simp)
                                put("pinyin", pinyin)
                                put("pinyin_plain", normalizeSearch(pinyin))
                                put("zhuyin", zhuyin)
                                put("han_viet", hanViet)
                                put("han_viet_plain", normalizeSearch(hanViet))
                                put("pos", pos)
                                put("english", english)
                                put("vietnamese", vietnamese)
                                put("vietnamese_plain", normalizeSearch(vietnamese))
                                put("tocfl_band", tocfl)
                                put("example", example)
                            }
                            db.insert("dictionary_entries", null, cv)
                        }
                        line = reader.readLine()
                    }
                }
            }
            db.setTransactionSuccessful()
        } catch (_: Exception) {
            // Keep DB usable even if asset read fails
        } finally {
            db.endTransaction()
        }
    }

    fun getDictionaryCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM dictionary_entries", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun searchSuggestions(query: String, limit: Int = 8): List<DictionaryEntry> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val norm = normalizeSearch(q)
        val likeExact = "$q%"
        val likeContains = "%$q%"
        val normContains = "%$norm%"

        val sql = """
            SELECT traditional, simplified, pinyin, zhuyin, han_viet, pos, english, vietnamese, tocfl_band, example
            FROM dictionary_entries
            WHERE traditional LIKE ?
               OR simplified LIKE ?
               OR pinyin_plain LIKE ?
               OR zhuyin LIKE ?
               OR han_viet_plain LIKE ?
               OR LOWER(english) LIKE ?
               OR vietnamese_plain LIKE ?
            ORDER BY
               CASE
                 WHEN traditional = ? OR simplified = ? THEN 0
                 WHEN traditional LIKE ? OR simplified LIKE ? THEN 1
                 WHEN pinyin_plain LIKE ? THEN 2
                 ELSE 3
               END,
               LENGTH(traditional) ASC
            LIMIT ?
        """.trimIndent()

        val args = arrayOf(
            likeContains,
            likeContains,
            normContains,
            likeContains,
            normContains,
            "%${q.lowercase()}%",
            normContains,
            q,
            q,
            likeExact,
            likeExact,
            "$norm%",
            limit.toString()
        )

        val results = mutableListOf<DictionaryEntry>()
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                results.add(
                    DictionaryEntry(
                        traditional = c.getString(0),
                        simplified = c.getString(1),
                        pinyin = c.getString(2),
                        zhuyin = c.getString(3),
                        hanViet = c.getString(4),
                        pos = c.getString(5),
                        english = c.getString(6),
                        vietnamese = c.getString(7),
                        tocflBand = c.getString(8),
                        example = c.getString(9)
                    )
                )
            }
        }
        return results
    }

    fun findExactMatch(query: String, sourceLang: AppLanguage): DictionaryEntry? {
        val q = query.trim()
        if (q.isEmpty()) return null
        val norm = normalizeSearch(q)

        val (whereClause, args) = when (sourceLang) {
            AppLanguage.TRADITIONAL_CHINESE -> {
                "(traditional = ? OR simplified = ? OR pinyin_plain = ?)" to arrayOf(q, q, norm)
            }
            AppLanguage.ENGLISH -> {
                "(LOWER(english) = ? OR LOWER(english) LIKE ? OR LOWER(english) LIKE ?)" to
                    arrayOf(q.lowercase(), "${q.lowercase()};%", "%; ${q.lowercase()}%")
            }
            AppLanguage.VIETNAMESE -> {
                "(vietnamese_plain = ? OR vietnamese_plain LIKE ? OR han_viet_plain = ?)" to
                    arrayOf(norm, "$norm;%", norm)
            }
        }

        val sql = """
            SELECT traditional, simplified, pinyin, zhuyin, han_viet, pos, english, vietnamese, tocfl_band, example
            FROM dictionary_entries
            WHERE $whereClause
            LIMIT 1
        """.trimIndent()

        readableDatabase.rawQuery(sql, args).use { c ->
            if (c.moveToFirst()) {
                return DictionaryEntry(
                    traditional = c.getString(0),
                    simplified = c.getString(1),
                    pinyin = c.getString(2),
                    zhuyin = c.getString(3),
                    hanViet = c.getString(4),
                    pos = c.getString(5),
                    english = c.getString(6),
                    vietnamese = c.getString(7),
                    tocflBand = c.getString(8),
                    example = c.getString(9)
                )
            }
        }
        return null
    }

    /**
     * Finds other words in the local dictionary that share characters with [chineseText],
     * letting learners see how a character changes meaning in compound words offline.
     */
    fun findRelatedCompounds(chineseText: String, limit: Int = 6): List<DictionaryEntry> {
        val hanzi = chineseText.filter { it.code in 0x4E00..0x9FFF }.toList().distinct().take(3)
        if (hanzi.isEmpty()) return emptyList()

        val whereParts = hanzi.joinToString(" OR ") { "traditional LIKE ?" }
        val args = (hanzi.map { "%$it%" } + listOf(chineseText.trim(), limit.toString())).toTypedArray()

        val sql = """
            SELECT traditional, simplified, pinyin, zhuyin, han_viet, pos, english, vietnamese, tocfl_band, example
            FROM dictionary_entries
            WHERE ($whereParts) AND traditional != ?
            ORDER BY LENGTH(traditional) ASC
            LIMIT ?
        """.trimIndent()

        val results = mutableListOf<DictionaryEntry>()
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                results.add(
                    DictionaryEntry(
                        traditional = c.getString(0),
                        simplified = c.getString(1),
                        pinyin = c.getString(2),
                        zhuyin = c.getString(3),
                        hanViet = c.getString(4),
                        pos = c.getString(5),
                        english = c.getString(6),
                        vietnamese = c.getString(7),
                        tocflBand = c.getString(8),
                        example = c.getString(9)
                    )
                )
            }
        }
        return results
    }

    fun saveHistory(result: TranslationResult) {
        val cv = ContentValues().apply {
            put("source_text", result.sourceText)
            put("translated_text", result.translatedText)
            put("source_lang", result.sourceLang.code)
            put("target_lang", result.targetLang.code)
            put("pinyin", result.pinyin)
            put("zhuyin", result.zhuyin)
            put("han_viet", result.hanViet)
            put("tocfl_band", result.tocflBand)
            put("is_offline", if (result.isOfflineResult) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("search_history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getRecentHistory(limit: Int = 20): List<TranslationResult> {
        val list = mutableListOf<TranslationResult>()
        val sql = """
            SELECT source_text, translated_text, source_lang, target_lang, pinyin, zhuyin, han_viet, tocfl_band, is_offline, updated_at
            FROM search_history
            ORDER BY updated_at DESC
            LIMIT ?
        """.trimIndent()
        readableDatabase.rawQuery(sql, arrayOf(limit.toString())).use { c ->
            while (c.moveToNext()) {
                list.add(
                    TranslationResult(
                        sourceText = c.getString(0),
                        translatedText = c.getString(1),
                        sourceLang = langFromCode(c.getString(2)),
                        targetLang = langFromCode(c.getString(3)),
                        pinyin = c.getString(4),
                        zhuyin = c.getString(5),
                        hanViet = c.getString(6),
                        tocflBand = c.getString(7),
                        isOfflineResult = c.getInt(8) == 1,
                        timestamp = c.getLong(9)
                    )
                )
            }
        }
        return list
    }

    fun isBookmarked(sourceText: String, sourceLang: AppLanguage, targetLang: AppLanguage): Boolean {
        val sql = "SELECT 1 FROM bookmarks WHERE source_text = ? AND source_lang = ? AND target_lang = ? LIMIT 1"
        readableDatabase.rawQuery(sql, arrayOf(sourceText, sourceLang.code, targetLang.code)).use { c ->
            return c.moveToFirst()
        }
    }

    fun toggleBookmark(result: TranslationResult): Boolean {
        val exists = isBookmarked(result.sourceText, result.sourceLang, result.targetLang)
        if (exists) {
            writableDatabase.delete(
                "bookmarks",
                "source_text = ? AND source_lang = ? AND target_lang = ?",
                arrayOf(result.sourceText, result.sourceLang.code, result.targetLang.code)
            )
            return false
        } else {
            val cv = ContentValues().apply {
                put("source_text", result.sourceText)
                put("translated_text", result.translatedText)
                put("source_lang", result.sourceLang.code)
                put("target_lang", result.targetLang.code)
                put("pinyin", result.pinyin)
                put("zhuyin", result.zhuyin)
                put("han_viet", result.hanViet)
                put("tocfl_band", result.tocflBand)
                put("created_at", System.currentTimeMillis())
            }
            writableDatabase.insertWithOnConflict("bookmarks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            return true
        }
    }

    fun getBookmarks(): List<TranslationResult> {
        val list = mutableListOf<TranslationResult>()
        val sql = """
            SELECT source_text, translated_text, source_lang, target_lang, pinyin, zhuyin, han_viet, tocfl_band, created_at
            FROM bookmarks
            ORDER BY created_at DESC
        """.trimIndent()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    TranslationResult(
                        sourceText = c.getString(0),
                        translatedText = c.getString(1),
                        sourceLang = langFromCode(c.getString(2)),
                        targetLang = langFromCode(c.getString(3)),
                        pinyin = c.getString(4),
                        zhuyin = c.getString(5),
                        hanViet = c.getString(6),
                        tocflBand = c.getString(7),
                        isOfflineResult = true,
                        timestamp = c.getLong(8)
                    )
                )
            }
        }
        return list
    }

    fun getDictionaryByBand(band: String? = null): List<DictionaryEntry> {
        val results = mutableListOf<DictionaryEntry>()
        val (sql, args) = if (band.isNullOrBlank() || band == "ALL") {
            """
            SELECT d.traditional, d.simplified, d.pinyin, d.zhuyin, d.han_viet, d.pos, d.english, d.vietnamese, d.tocfl_band, d.example
            FROM dictionary_entries d
            LEFT JOIN srs_progress s ON d.traditional = s.traditional
            ORDER BY COALESCE(s.next_review_at, 0) ASC, d.id ASC
            """.trimIndent() to null
        } else {
            """
            SELECT d.traditional, d.simplified, d.pinyin, d.zhuyin, d.han_viet, d.pos, d.english, d.vietnamese, d.tocfl_band, d.example
            FROM dictionary_entries d
            LEFT JOIN srs_progress s ON d.traditional = s.traditional
            WHERE d.tocfl_band = ?
            ORDER BY COALESCE(s.next_review_at, 0) ASC, d.id ASC
            """.trimIndent() to arrayOf(band)
        }

        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                results.add(
                    DictionaryEntry(
                        traditional = c.getString(0),
                        simplified = c.getString(1),
                        pinyin = c.getString(2),
                        zhuyin = c.getString(3),
                        hanViet = c.getString(4),
                        pos = c.getString(5),
                        english = c.getString(6),
                        vietnamese = c.getString(7),
                        tocflBand = c.getString(8),
                        example = c.getString(9)
                    )
                )
            }
        }
        return results
    }

    /**
     * Records an SRS review for a word:
     * rating 0 = Again (reset to box 0, review in 1 min)
     * rating 1 = Good (advance box +1, review in 1/3/7/14 days)
     * rating 2 = Easy (advance box +2, review in 3/7/14/30 days)
     */
    fun recordSrsReview(traditional: String, rating: Int) {
        var currentBox = 0
        var reviewCount = 0
        readableDatabase.rawQuery(
            "SELECT box, review_count FROM srs_progress WHERE traditional = ?",
            arrayOf(traditional)
        ).use { c ->
            if (c.moveToFirst()) {
                currentBox = c.getInt(0)
                reviewCount = c.getInt(1)
            }
        }

        val newBox = when (rating) {
            0 -> 0
            1 -> (currentBox + 1).coerceAtMost(5)
            else -> (currentBox + 2).coerceAtMost(5)
        }

        val intervalMs = when (newBox) {
            0 -> 60_000L // 1 minute
            1 -> 12 * 3600_000L // 12 hours
            2 -> 24 * 3600_000L // 1 day
            3 -> 3 * 24 * 3600_000L // 3 days
            4 -> 7 * 24 * 3600_000L // 7 days
            else -> 14 * 24 * 3600_000L // 14 days
        }

        val cv = ContentValues().apply {
            put("traditional", traditional)
            put("box", newBox)
            put("next_review_at", System.currentTimeMillis() + intervalMs)
            put("review_count", reviewCount + 1)
        }
        writableDatabase.insertWithOnConflict("srs_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getSrsStats(): Pair<Int, Int> {
        var mastered = 0
        var totalReviews = 0
        readableDatabase.rawQuery(
            "SELECT SUM(CASE WHEN box >= 2 THEN 1 ELSE 0 END), COALESCE(SUM(review_count), 0) FROM srs_progress",
            null
        ).use { c ->
            if (c.moveToFirst()) {
                mastered = c.getInt(0)
                totalReviews = c.getInt(1)
            }
        }
        return mastered to totalReviews
    }

    private fun langFromCode(code: String): AppLanguage {
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.TRADITIONAL_CHINESE
    }

    companion object {
        private const val DB_NAME = "shuijiao_offline.db"
        private const val DB_VERSION = 2

        fun normalizeSearch(input: String): String {
            val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            return decomposed
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .replace("đ", "d")
                .replace(" ", "")
                .trim()
        }
    }
}
