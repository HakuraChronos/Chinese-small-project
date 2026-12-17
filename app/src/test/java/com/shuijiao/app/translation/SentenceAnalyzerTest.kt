package com.shuijiao.app.translation

import com.shuijiao.app.model.DictionaryEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SentenceAnalyzerTest {

    private val miniDict = mapOf(
        "我" to entry("我", "wǒ", "Ngã", "I; me", "tôi"),
        "明天" to entry("明天", "míng tiān", "Minh Thiên", "tomorrow", "ngày mai"),
        "想" to entry("想", "xiǎng", "Tưởng", "to want to", "muốn"),
        "去" to entry("去", "qù", "Khứ", "to go", "đi"),
        "台北" to entry("台北", "tái běi", "Đài Bắc", "Taipei", "Đài Bắc"),
        "吃" to entry("吃", "chī", "Ngật", "to eat", "ăn"),
        "牛肉麵" to entry("牛肉麵", "niú ròu miàn", "Ngưu Nhục Diện", "beef noodle soup", "mì bò"),
        "不" to entry("不", "bù", "Bất", "not", "không"),
        "是" to entry("是", "shì", "Thị", "to be", "là"),
        "嗎" to entry("嗎", "ma", "Ma", "question particle", "không (câu hỏi)")
    )

    private fun entry(trad: String, py: String, hv: String, en: String, vi: String) = DictionaryEntry(
        traditional = trad,
        simplified = trad,
        pinyin = py,
        zhuyin = "",
        hanViet = hv,
        pos = "",
        english = en,
        vietnamese = vi,
        tocflBand = "A1",
        example = ""
    )

    @Test
    fun segmentsSentenceAndGeneratesFullPinyinAndZhuyin() {
        val analysis = SentenceAnalyzer.analyzeWithLookup(
            chineseText = "我明天想去台北吃牛肉麵。",
            lookupWord = { miniDict[it] }
        )
        assertNotNull(analysis)
        val words = analysis!!.tokens.filter { !it.isPunctuation }.map { it.text }
        assertEquals(listOf("我", "明天", "想", "去", "台北", "吃", "牛肉麵"), words)
        assertTrue(analysis.fullPinyin.contains("míng tiān"))
        assertTrue(analysis.fullZhuyin.contains("ㄇㄧㄥˊ ㄊㄧㄢ"))
        assertTrue(analysis.grammarTips.any { it.pattern.contains("想") })
    }

    @Test
    fun detectsBuToneSandhiAndYesNoQuestionGrammar() {
        val analysis = SentenceAnalyzer.analyzeWithLookup(
            chineseText = "不是嗎？",
            lookupWord = { miniDict[it] }
        )
        assertNotNull(analysis)
        assertTrue(analysis!!.toneSandhiNotes.any { it.segment == "不是" })
        assertTrue(analysis.grammarTips.any { it.pattern.contains("嗎") })
    }
}
