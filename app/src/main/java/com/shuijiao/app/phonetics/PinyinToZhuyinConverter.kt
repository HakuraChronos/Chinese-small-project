package com.shuijiao.app.phonetics

/**
 * Converts tone-marked or numbered Mandarin Pinyin (including concatenated words such as
 * "Nǐhǎo" or "Fántǐ Zhōngwén") into Taiwan Zhuyin (Bopomofo / 注音符號).
 */
object PinyinToZhuyinConverter {

    private val toneMarkMap: Map<Char, Pair<Char, Int>> = mapOf(
        'ā' to ('a' to 1), 'á' to ('a' to 2), 'ǎ' to ('a' to 3), 'à' to ('a' to 4),
        'ē' to ('e' to 1), 'é' to ('e' to 2), 'ě' to ('e' to 3), 'è' to ('e' to 4),
        'ī' to ('i' to 1), 'í' to ('i' to 2), 'ǐ' to ('i' to 3), 'ì' to ('i' to 4),
        'ō' to ('o' to 1), 'ó' to ('o' to 2), 'ǒ' to ('o' to 3), 'ò' to ('o' to 4),
        'ū' to ('u' to 1), 'ú' to ('u' to 2), 'ǔ' to ('u' to 3), 'ù' to ('u' to 4),
        'ǖ' to ('ü' to 1), 'ǘ' to ('ü' to 2), 'ǚ' to ('ü' to 3), 'ǜ' to ('ü' to 4),
        'Ā' to ('a' to 1), 'Á' to ('a' to 2), 'Ǎ' to ('a' to 3), 'À' to ('a' to 4),
        'Ē' to ('e' to 1), 'É' to ('e' to 2), 'Ě' to ('e' to 3), 'È' to ('e' to 4),
        'Ī' to ('i' to 1), 'Í' to ('i' to 2), 'Ǐ' to ('i' to 3), 'Ì' to ('i' to 4),
        'Ō' to ('o' to 1), 'Ó' to ('o' to 2), 'Ǒ' to ('o' to 3), 'Ò' to ('o' to 4),
        'Ū' to ('u' to 1), 'Ú' to ('u' to 2), 'Ǔ' to ('u' to 3), 'Ù' to ('u' to 4),
        'Ǖ' to ('ü' to 1), 'Ǘ' to ('ü' to 2), 'Ǚ' to ('ü' to 3), 'Ǜ' to ('ü' to 4)
    )

    private val initials: Map<String, String> = mapOf(
        "zh" to "ㄓ", "ch" to "ㄔ", "sh" to "ㄕ",
        "b" to "ㄅ", "p" to "ㄆ", "m" to "ㄇ", "f" to "ㄈ",
        "d" to "ㄉ", "t" to "ㄊ", "n" to "ㄋ", "l" to "ㄌ",
        "g" to "ㄍ", "k" to "ㄎ", "h" to "ㄏ",
        "j" to "ㄐ", "q" to "ㄑ", "x" to "ㄒ",
        "r" to "ㄖ", "z" to "ㄗ", "c" to "ㄘ", "s" to "ㄙ"
    )

    private val finals: Map<String, String> = mapOf(
        "a" to "ㄚ", "o" to "ㄛ", "e" to "ㄜ", "ê" to "ㄝ",
        "ai" to "ㄞ", "ei" to "ㄟ", "ao" to "ㄠ", "ou" to "ㄡ",
        "an" to "ㄢ", "en" to "ㄣ", "ang" to "ㄤ", "eng" to "ㄥ", "er" to "ㄦ",
        "i" to "ㄧ", "ia" to "ㄧㄚ", "io" to "ㄧㄛ", "ie" to "ㄧㄝ",
        "iai" to "ㄧㄞ", "iao" to "ㄧㄠ", "iu" to "ㄧㄡ", "iou" to "ㄧㄡ",
        "ian" to "ㄧㄢ", "in" to "ㄧㄣ", "iang" to "ㄧㄤ", "ing" to "ㄧㄥ",
        "u" to "ㄨ", "ua" to "ㄨㄚ", "uo" to "ㄨㄛ", "uai" to "ㄨㄞ",
        "ui" to "ㄨㄟ", "uei" to "ㄨㄟ", "uan" to "ㄨㄢ", "un" to "ㄨㄣ",
        "uen" to "ㄨㄣ", "uang" to "ㄨㄤ", "ong" to "ㄨㄥ", "ueng" to "ㄨㄥ",
        "ü" to "ㄩ", "v" to "ㄩ", "üe" to "ㄩㄝ", "ve" to "ㄩㄝ",
        "üan" to "ㄩㄢ", "van" to "ㄩㄢ", "ün" to "ㄩㄣ", "vn" to "ㄩㄣ",
        "iong" to "ㄩㄥ"
    )

    private val standaloneSyllables: Map<String, String> = mapOf(
        "zhi" to "ㄓ", "chi" to "ㄔ", "shi" to "ㄕ", "ri" to "ㄖ",
        "zi" to "ㄗ", "ci" to "ㄘ", "si" to "ㄙ",
        "yi" to "ㄧ", "ya" to "ㄧㄚ", "yo" to "ㄧㄛ", "ye" to "ㄧㄝ",
        "yai" to "ㄧㄞ", "yao" to "ㄧㄠ", "you" to "ㄧㄡ",
        "yan" to "ㄧㄢ", "yin" to "ㄧㄣ", "yang" to "ㄧㄤ", "ying" to "ㄧㄥ",
        "yong" to "ㄩㄥ",
        "wu" to "ㄨ", "wa" to "ㄨㄚ", "wo" to "ㄨㄛ", "wai" to "ㄨㄞ",
        "wei" to "ㄨㄟ", "wan" to "ㄨㄢ", "wen" to "ㄨㄣ",
        "wang" to "ㄨㄤ", "weng" to "ㄨㄥ",
        "yu" to "ㄩ", "yue" to "ㄩㄝ", "yuan" to "ㄩㄢ", "yun" to "ㄩㄣ",
        "er" to "ㄦ"
    )

    private val allValidSyllables: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        map.putAll(standaloneSyllables)

        // Pure vowel finals (a, o, e, ai, ei, ao, ou, an, en, ang, eng)
        for ((fKey, fVal) in finals) {
            if (fKey in listOf("a", "o", "e", "ai", "ei", "ao", "ou", "an", "en", "ang", "eng", "er")) {
                map[fKey] = fVal
            }
        }

        val initialKeys = initials.keys
        for (init in initialKeys) {
            val initZhuyin = initials.getValue(init)
            for ((fin, finZhuyin) in finals) {
                val combined = init + fin
                if (combined in standaloneSyllables) continue

                // j, q, x take u/ue/uan/un pronounced as ü/üe/üan/ün
                if (init in listOf("j", "q", "x")) {
                    val mappedFin = when (fin) {
                        "u" -> "ㄩ"
                        "ue" -> "ㄩㄝ"
                        "uan" -> "ㄩㄢ"
                        "un" -> "ㄩㄣ"
                        else -> finZhuyin
                    }
                    map[combined] = initZhuyin + mappedFin
                } else {
                    map[combined] = initZhuyin + finZhuyin
                }
            }
            // Also explicitly add j/q/x + ue (not in finals table directly)
            if (init in listOf("j", "q", "x")) {
                map[init + "ue"] = initZhuyin + "ㄩㄝ"
            }
        }
        map
    }

    /**
     * Converts a Pinyin string (e.g. "Nǐ hǎo, shuǐjiǎo!") to Zhuyin ("ㄋㄧˇ ㄏㄠˇ, ㄕㄨㄟˇ ㄐㄧㄠˇ!").
     */
    fun convert(pinyinText: String): String {
        if (pinyinText.isBlank()) return ""

        val result = StringBuilder()
        var i = 0
        val n = pinyinText.length

        while (i < n) {
            val ch = pinyinText[i]
            if (isPinyinLetter(ch)) {
                val start = i
                while (i < n && (isPinyinLetter(pinyinText[i]) || pinyinText[i] in '1'..'5')) {
                    i++
                }
                val token = pinyinText.substring(start, i)
                result.append(convertToken(token))
            } else if (ch == '\'') {
                // Syllable separator apostrophe (e.g. Xī'ān) -> space in Zhuyin
                result.append(' ')
                i++
            } else {
                result.append(ch)
                i++
            }
        }

        return result.toString().replace(Regex(" {2,}"), " ").trim()
    }

    private fun isPinyinLetter(c: Char): Boolean {
        return c in 'a'..'z' || c in 'A'..'Z' || c == 'ü' || c == 'Ü' || c in toneMarkMap
    }

    private fun convertToken(token: String): String {
        val syllables = mutableListOf<String>()
        var idx = 0
        val len = token.length

        while (idx < len) {
            // Try longest matching syllable (max Pinyin syllable length is 6, e.g. "zhuang", "chuang")
            var matched = false
            val maxLen = minOf(7, len - idx)
            for (size in maxLen downTo 1) {
                val slice = token.substring(idx, idx + size)
                val (plain, tone) = stripTone(slice)
                val zhuyinBase = allValidSyllables[plain]
                if (zhuyinBase != null) {
                    // Avoid greedily stealing an 'n' or 'g' or 'r' that starts the next syllable
                    // e.g. "fangan" -> "fang" + "an" vs "fan" + "gan"
                    if (idx + size < len) {
                        val remaining = token.substring(idx + size)
                        if (!canStartValidSyllable(remaining) && size > 1) {
                            continue
                        }
                    }
                    syllables.add(applyTone(zhuyinBase, tone))
                    idx += size
                    matched = true
                    break
                }
            }
            if (!matched) {
                // Unknown character/fragment; keep as-is
                syllables.add(token[idx].toString())
                idx++
            }
        }

        return syllables.joinToString(" ")
    }

    private fun canStartValidSyllable(text: String): Boolean {
        val maxLen = minOf(6, text.length)
        for (size in maxLen downTo 1) {
            val (plain, _) = stripTone(text.substring(0, size))
            if (plain in allValidSyllables) return true
        }
        return false
    }

    private fun stripTone(raw: String): Pair<String, Int> {
        var tone = 0
        val sb = StringBuilder(raw.length)
        for (c in raw) {
            when {
                c in toneMarkMap -> {
                    val (base, t) = toneMarkMap.getValue(c)
                    sb.append(base)
                    tone = t
                }
                c in '1'..'5' -> {
                    tone = c - '0'
                }
                else -> sb.append(c.lowercaseChar())
            }
        }
        return sb.toString() to tone
    }

    private fun applyTone(zhuyinBase: String, tone: Int): String {
        return when (tone) {
            1 -> zhuyinBase
            2 -> "${zhuyinBase}ˊ"
            3 -> "${zhuyinBase}ˇ"
            4 -> "${zhuyinBase}ˋ"
            5, 0 -> "˙$zhuyinBase"
            else -> zhuyinBase
        }
    }
}
