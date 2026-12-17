package com.shuijiao.app.translation

import com.shuijiao.app.data.ShuiJiaoDatabase
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.model.GrammarTip
import com.shuijiao.app.model.SentenceAnalysis
import com.shuijiao.app.model.SentenceToken
import com.shuijiao.app.model.ToneSandhiNote
import com.shuijiao.app.phonetics.HanVietDictionary
import com.shuijiao.app.phonetics.PinyinToZhuyinConverter

/**
 * 100% offline Traditional Chinese sentence analyzer designed for beginners:
 * 1. Forward Maximum Matching (FMM) word segmentation over the 125k+ SQLite dictionary
 * 2. Automatic Pinyin, Zhuyin (注音), Hán-Việt, and word-by-word gloss generation
 * 3. Tone extraction (1-5) for color-coded tone visualization
 * 4. Tone sandhi (biến điệu) detection for 不, 一, and consecutive 3rd tones
 * 5. Beginner grammar pattern detection (TOCFL A1-A2) with Vietnamese + English explanations
 */
object SentenceAnalyzer {

    private val tone1Chars = setOf('ā', 'ē', 'ī', 'ō', 'ū', 'ǖ', 'Ā', 'Ē', 'Ī', 'Ō', 'Ū', 'Ǖ')
    private val tone2Chars = setOf('á', 'é', 'í', 'ó', 'ú', 'ǘ', 'Á', 'É', 'Í', 'Ó', 'Ú', 'Ǘ')
    private val tone3Chars = setOf('ǎ', 'ě', 'ǐ', 'ǒ', 'ǔ', 'ǚ', 'Ǎ', 'Ě', 'Ǐ', 'Ǒ', 'Ǔ', 'Ǚ')
    private val tone4Chars = setOf('à', 'è', 'ì', 'ò', 'ù', 'ǜ', 'À', 'È', 'Ì', 'Ò', 'Ù', 'Ǜ')

    fun analyze(
        chineseText: String,
        database: ShuiJiaoDatabase
    ): SentenceAnalysis? {
        return analyzeWithLookup(
            chineseText = chineseText,
            lookupWord = { database.findBestWordEntry(it) },
            lookupHanViet = { database.lookupHanViet(it) ?: HanVietDictionary.lookup(it).orEmpty() }
        )
    }

    fun analyzeWithLookup(
        chineseText: String,
        lookupWord: (String) -> DictionaryEntry?,
        lookupHanViet: (String) -> String = { HanVietDictionary.lookup(it).orEmpty() }
    ): SentenceAnalysis? {
        val trimmed = chineseText.trim()
        if (trimmed.isEmpty() || !trimmed.any { isHanzi(it) }) return null

        val tokens = tokenize(trimmed, lookupWord, lookupHanViet)
        if (tokens.isEmpty()) return null

        val chineseTokens = tokens.filter { !it.isPunctuation }
        val fullPinyin = tokens.joinToString(" ") {
            if (it.isPunctuation) it.text else it.pinyin.ifBlank { it.text }
        }.replace(Regex("\\s+([，。！？、；：,.!?;:])"), "$1").trim()

        val fullZhuyin = tokens.joinToString(" ") {
            if (it.isPunctuation) it.text else it.zhuyin.ifBlank { it.text }
        }.replace(Regex("\\s+([，。！？、；：,.!?;:])"), "$1").trim()

        val fullHanViet = chineseTokens.mapNotNull { t ->
            t.hanViet.takeIf { it.isNotBlank() }
        }.joinToString(" ")

        val sandhiNotes = detectToneSandhi(chineseTokens)
        val grammarTips = detectBeginnerGrammar(trimmed, chineseTokens)

        return SentenceAnalysis(
            tokens = tokens,
            fullPinyin = fullPinyin,
            fullZhuyin = fullZhuyin,
            fullHanViet = fullHanViet,
            grammarTips = grammarTips,
            toneSandhiNotes = sandhiNotes
        )
    }

    private fun tokenize(
        text: String,
        lookupWord: (String) -> DictionaryEntry?,
        lookupHanViet: (String) -> String
    ): List<SentenceToken> {
        val result = mutableListOf<SentenceToken>()
        var i = 0
        val n = text.length

        while (i < n) {
            val ch = text[i]
            if (!isHanzi(ch)) {
                if (!ch.isWhitespace()) {
                    // Group contiguous ASCII letters/digits together, keep punctuation single
                    if (ch.isLetterOrDigit()) {
                        val start = i
                        while (i < n && text[i].isLetterOrDigit() && !isHanzi(text[i])) i++
                        result.add(SentenceToken(text = text.substring(start, i), isPunctuation = true))
                    } else {
                        result.add(SentenceToken(text = ch.toString(), isPunctuation = true))
                        i++
                    }
                } else {
                    i++
                }
                continue
            }

            // Forward Maximum Matching up to 4 characters
            val maxLen = minOf(4, n - i)
            var matchedEntry: DictionaryEntry? = null
            var matchedLen = 1

            for (len in maxLen downTo 1) {
                val slice = text.substring(i, i + len)
                if (!slice.all { isHanzi(it) }) continue
                val entry = lookupWord(slice)
                if (entry != null) {
                    matchedEntry = entry
                    matchedLen = len
                    break
                }
            }

            val wordText = text.substring(i, i + matchedLen)
            if (matchedEntry != null) {
                val py = matchedEntry.pinyin.trim()
                val zy = matchedEntry.zhuyin.ifBlank { PinyinToZhuyinConverter.convert(py) }
                val hv = matchedEntry.hanViet.ifBlank { lookupHanViet(wordText) }
                val shortEn = cleanGloss(matchedEntry.english)
                val shortVi = cleanGloss(matchedEntry.vietnamese)
                result.add(
                    SentenceToken(
                        text = wordText,
                        pinyin = py,
                        zhuyin = zy,
                        hanViet = hv,
                        meaningEn = shortEn,
                        meaningVi = shortVi,
                        primaryTone = extractFirstTone(py),
                        isPunctuation = false
                    )
                )
            } else {
                result.add(
                    SentenceToken(
                        text = wordText,
                        hanViet = lookupHanViet(wordText),
                        primaryTone = 0,
                        isPunctuation = false
                    )
                )
            }
            i += matchedLen
        }
        return result
    }

    internal fun extractFirstTone(pinyin: String): Int {
        val firstSyl = pinyin.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        return extractSyllableTone(firstSyl)
    }

    internal fun extractLastTone(pinyin: String): Int {
        val lastSyl = pinyin.trim().split(Regex("\\s+")).lastOrNull().orEmpty()
        return extractSyllableTone(lastSyl)
    }

    internal fun extractSyllableTone(syllable: String): Int {
        if (syllable.isBlank()) return 0
        for (c in syllable) {
            when (c) {
                in tone1Chars -> return 1
                in tone2Chars -> return 2
                in tone3Chars -> return 3
                in tone4Chars -> return 4
            }
        }
        return 5 // Neutral tone
    }

    private fun detectToneSandhi(tokens: List<SentenceToken>): List<ToneSandhiNote> {
        val notes = mutableListOf<ToneSandhiNote>()
        val seen = mutableSetOf<String>()

        for (i in 0 until tokens.size - 1) {
            val curr = tokens[i]
            val next = tokens[i + 1]
            val pairText = curr.text + next.text
            val nextFirstTone = extractFirstTone(next.pinyin)

            // 1. 不 (bù) before a 4th tone -> read as bú (2nd tone)
            if (curr.text.endsWith("不") && nextFirstTone == 4 && seen.add("bu:$pairText")) {
                notes.add(
                    ToneSandhiNote(
                        segment = pairText,
                        ruleTitle = "Biến điệu của 不 (bù → bú)",
                        detailVi = "Khi 不 đứng trước âm thanh 4 (${next.text}: ${next.pinyin}), đọc đổi thành thanh 2: bú.",
                        detailEn = "Before a 4th tone (${next.text}: ${next.pinyin}), 不 changes from bù to 2nd tone bú."
                    )
                )
            }

            // 2. 一 (yī) tone sandhi
            if (curr.text == "一" && nextFirstTone in 1..4 && seen.add("yi:$pairText")) {
                if (nextFirstTone == 4) {
                    notes.add(
                        ToneSandhiNote(
                            segment = pairText,
                            ruleTitle = "Biến điệu của 一 (yī → yí)",
                            detailVi = "Khi 一 đứng trước thanh 4 (${next.text}: ${next.pinyin}), đọc đổi thành thanh 2: yí.",
                            detailEn = "Before a 4th tone (${next.text}: ${next.pinyin}), 一 changes from yī to 2nd tone yí."
                        )
                    )
                } else {
                    notes.add(
                        ToneSandhiNote(
                            segment = pairText,
                            ruleTitle = "Biến điệu của 一 (yī → yì)",
                            detailVi = "Khi 一 đứng trước thanh 1, 2 hoặc 3 (${next.text}: ${next.pinyin}), đọc đổi thành thanh 4: yì.",
                            detailEn = "Before tone 1, 2, or 3 (${next.text}: ${next.pinyin}), 一 changes from yī to 4th tone yì."
                        )
                    )
                }
            }

            // 3. Consecutive 3rd tones (3 + 3 -> 2 + 3)
            val currLastTone = extractLastTone(curr.pinyin)
            if (currLastTone == 3 && nextFirstTone == 3 && seen.add("33:$pairText")) {
                notes.add(
                    ToneSandhiNote(
                        segment = pairText,
                        ruleTitle = "Hai thanh 3 đi liền nhau (3 + 3 → 2 + 3)",
                        detailVi = "Khi hai âm thanh 3 đứng cạnh nhau ($pairText), âm thứ nhất đọc gần giống thanh 2 cho nhẹ miệng.",
                        detailEn = "When two 3rd tones meet ($pairText), the first syllable is pronounced like a 2nd tone."
                    )
                )
            }
        }

        // Also detect two 3rd tones inside a single 2-char token (e.g. 你好, 可以, 水果)
        for (tok in tokens) {
            val syls = tok.pinyin.trim().split(Regex("\\s+"))
            if (syls.size == 2 &&
                extractSyllableTone(syls[0]) == 3 &&
                extractSyllableTone(syls[1]) == 3 &&
                seen.add("33:${tok.text}")
            ) {
                notes.add(
                    ToneSandhiNote(
                        segment = tok.text,
                        ruleTitle = "Hai thanh 3 đi liền nhau (${tok.text})",
                        detailVi = "Trong từ ${tok.text} (${tok.pinyin}), âm đầu đọc biến thành thanh 2 để phát âm tự nhiên.",
                        detailEn = "In ${tok.text} (${tok.pinyin}), the first 3rd tone shifts to a 2nd tone in speech."
                    )
                )
            }
        }

        return notes.take(3)
    }

    private fun detectBeginnerGrammar(
        text: String,
        tokens: List<SentenceToken>
    ): List<GrammarTip> {
        val tips = mutableListOf<GrammarTip>()
        val tokenTexts = tokens.map { it.text }.toSet()

        fun addTip(pattern: String, titleVi: String, vi: String, en: String) {
            if (tips.size < 4) {
                tips.add(GrammarTip(pattern, titleVi, vi, en))
            }
        }

        // Compound conjunction pairs first (highest value for beginners)
        if ("因為" in text && "所以" in text) {
            addTip(
                "因為 ... 所以 ...",
                "Cấu trúc Nguyên nhân – Kết quả",
                "\"Bởi vì ... cho nên ...\" — trong tiếng Trung thường dùng cả cặp 因為 và 所以 trong cùng một câu.",
                "\"Because ... therefore ...\" — Chinese commonly pairs both 因為 and 所以 in one sentence."
            )
        }
        if ("雖然" in text && ("但是" in text || "可是" in text)) {
            addTip(
                "雖然 ... 但是 ...",
                "Cấu trúc Tương phản (Tuy ... nhưng ...)",
                "\"Mặc dù ... nhưng ...\" — khác tiếng Anh, tiếng Trung hay dùng cả 雖然 lẫn 但是 cùng lúc.",
                "\"Although ... but ...\" — Chinese normally keeps both 雖然 and 但是 together."
            )
        }
        if ("如果" in text && "就" in text) {
            addTip(
                "如果 ... 就 ...",
                "Câu điều kiện (Nếu ... thì ...)",
                "\"Nếu ... thì ...\" — mệnh đề kết quả đặt 就 ngay trước động từ.",
                "\"If ... then ...\" — place 就 right before the verb in the result clause."
            )
        }
        if ("已經" in text && "了" in text) {
            addTip(
                "已經 ... 了",
                "Hành động đã hoàn thành",
                "\"Đã ... rồi\" — 已經 nhấn mạnh việc đã xảy ra, thường đi kèm trợ từ 了 ở cuối.",
                "\"Already ...\" — 已經 emphasizes completion and usually pairs with 了."
            )
        }

        // Question particles
        if ("嗎" in text) {
            addTip(
                "... 嗎？",
                "Câu hỏi Có / Không (Yes/No)",
                "Chỉ cần thêm 嗎 vào cuối câu khẳng định để biến thành câu hỏi \"... phải không / có ... không?\".",
                "Add 嗎 to the end of any statement to turn it into a Yes/No question."
            )
        }
        if ("呢" in text) {
            addTip(
                "... 呢？",
                "Câu hỏi rút gọn (Còn ... thì sao?)",
                "Đặt 呢 sau danh từ/đại từ để hỏi lại (VD: 你呢？= Còn bạn thì sao?) hoặc hỏi vị trí.",
                "Placed after a noun/pronoun for \"What about ...?\" (e.g. 你呢？ = And you?)."
            )
        }
        if ("吧" in text) {
            addTip(
                "... 吧",
                "Lời đề nghị / phỏng đoán nhẹ nhàng",
                "Đặt 吧 ở cuối câu để làm giọng điệu mềm mại hơn (\"... nhé / đi / chắc là ...\").",
                "Softens suggestions or assumptions at the end of a sentence (\"Let's...\" / \"right?\")."
            )
        }

        // Core beginner verbs & structures
        if ("想" in tokenTexts) {
            addTip(
                "想 + Động từ",
                "Diễn tả mong muốn (Muốn làm gì)",
                "想 đặt trước động từ để nói \"muốn làm ...\" (VD: 想去 = muốn đi, 想吃 = muốn ăn).",
                "想 + Verb expresses \"would like to / want to do ...\"."
            )
        }
        if ("會" in tokenTexts) {
            addTip(
                "會 + Động từ",
                "Kỹ năng học được / Tương lai (Biết / Sẽ)",
                "會 diễn tả kỹ năng đã học được (VD: 會說中文 = biết nói tiếng Trung) hoặc điều sẽ xảy ra.",
                "會 expresses a learned skill (can speak Chinese) or future likelihood (will)."
            )
        }
        if ("可以" in tokenTexts) {
            addTip(
                "可以 + Động từ",
                "Xin phép / Khả năng (Có thể)",
                "可以 dùng để hỏi xin phép lịch sự hoặc nói điều gì đó có thể làm được.",
                "可以 expresses permission (\"may I...?\") or possibility (\"can\")."
            )
        }
        if ("在" in tokenTexts && ("哪裡" in text || "哪兒" in text)) {
            addTip(
                "A + 在哪裡？",
                "Hỏi vị trí (Ở đâu?)",
                "Mẫu câu hỏi địa điểm cơ bản: [Chủ ngữ] + 在哪裡？ (VD: 洗手間在哪裡？).",
                "Core location question: [Subject] + 在哪裡？ (\"Where is ...?\")."
            )
        } else if ("在" in tokenTexts) {
            addTip(
                "在 + Địa điểm / Động từ",
                "Ở tại ... / Đang làm gì",
                "在 + Địa điểm đặt TRƯỚC động từ (VD: 在台北吃飯 = ăn cơm ở Đài Bắc). 在 + Động từ nghĩa là \"đang ...\".",
                "在 + Place goes BEFORE the verb in Chinese; 在 + Verb means \"currently doing ...\"."
            )
        }
        if ("沒" in text || "沒有" in text) {
            addTip(
                "沒 / 沒有",
                "Phủ định (Không có / Đã không)",
                "沒有 dùng để phủ định 有 (không có) hoặc hành động trong quá khứ (đã không làm). Không dùng 不 trước 有!",
                "Used to negate 有 (\"don't have\") or past actions (\"didn't\"). Never put 不 before 有."
            )
        } else if ("不" in tokenTexts) {
            addTip(
                "不 + Động từ / Tính từ",
                "Phủ định hiện tại / thói quen (Không)",
                "不 dùng để phủ định tính từ, thói quen, hoặc ý định hiện tại/tương lai.",
                "Negates adjectives, habits, and present/future intentions."
            )
        }
        if ("的" in tokenTexts) {
            addTip(
                "A + 的 + B",
                "Trợ từ sở hữu & bổ nghĩa (của)",
                "Nối người sở hữu hoặc tính từ với danh từ đứng sau (VD: 我的書 = sách của tôi).",
                "Links possessors or modifiers to the following noun (e.g. 我的書 = my book)."
            )
        }
        if ("了" in tokenTexts && "已經" !in text) {
            addTip(
                "... 了",
                "Trợ từ hoàn thành / thay đổi trạng thái",
                "了 báo hiệu hành động đã xảy ra hoặc tình huống vừa thay đổi (VD: 下雨了 = trời bắt đầu mưa rồi).",
                "Marks a completed action or a new change of state (e.g. 下雨了 = it started raining)."
            )
        }
        if ("比" in tokenTexts) {
            addTip(
                "A + 比 + B + Tính từ",
                "Câu so sánh hơn",
                "\"A [tính từ] hơn B\" — lưu ý không thêm 很 trước tính từ trong câu so sánh chữ 比.",
                "\"A is more [adj] than B\" — avoid putting 很 before the adjective."
            )
        }
        if ("多少錢" in text) {
            addTip(
                "... 多少錢？",
                "Hỏi giá tiền (Bao nhiêu tiền?)",
                "Mẫu câu mua sắm thiết yếu: [Món đồ] + 多少錢？ (Cái này bao nhiêu tiền?).",
                "Essential shopping phrase: [Item] + 多少錢？ (\"How much is ...?\")."
            )
        }

        return tips
    }

    private fun cleanGloss(raw: String): String {
        if (raw.isBlank()) return ""
        val first = raw.substringBefore(';').trim()
        // Strip verbose parenthetical notes in CC-CEDICT for compact Ruby glosses
        val cleaned = first.replace(Regex("\\s*\\([^)]*\\)"), "").trim()
        return if (cleaned.length > 22) cleaned.take(20).trimEnd() + "…" else cleaned
    }

    private fun isHanzi(ch: Char): Boolean = ch.code in 0x4E00..0x9FFF
}
