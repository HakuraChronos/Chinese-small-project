package com.shuijiao.app.phonetics

import com.shuijiao.app.data.WordKnowledgeRepository
import com.shuijiao.app.model.DrawnPoint
import com.shuijiao.app.writing.CharacterStrokeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflinePhoneticsTest {

    @Test
    fun hanVietLookupCoversCommonTraditionalWords() {
        assertEquals("Hỷ Hoan", HanVietDictionary.lookup("喜歡"))
        assertEquals("Thủy Giảo", HanVietDictionary.lookup("水餃"))
        assertEquals("Phồn Thể Trung Văn", HanVietDictionary.lookup("繁體中文"))
    }

    @Test
    fun simplifiedToTraditionalConvertsTaiwanTermsAndChars() {
        assertEquals("我喜歡學習繁體中文", SimplifiedToTraditionalConverter.toTraditional("我喜欢学习繁体中文"))
        assertEquals("這個軟體的資訊很方便", SimplifiedToTraditionalConverter.toTraditional("这个软件的信息很方便"))
        // Context-aware 1-to-many disambiguation (面 = face vs 麵 = noodles; 后 = queen vs 後 = after)
        assertEquals("前面有一碗牛肉麵", SimplifiedToTraditionalConverter.toTraditional("前面有一碗牛肉面"))
        assertEquals("皇后以後會回來", SimplifiedToTraditionalConverter.toTraditional("皇后以后会回来"))
    }

    @Test
    fun strokeEvaluatorMatchesCorrectDirectionAndRejectsReversedStroke() {
        val horizontalStroke = listOf(0.2f to 0.4f, 0.8f to 0.4f)
        val goodDraw = listOf(
            DrawnPoint(22f, 41f, 0L),
            DrawnPoint(80f, 39f, 50L)
        )
        val reversedDraw = listOf(
            DrawnPoint(80f, 40f, 0L),
            DrawnPoint(20f, 40f, 50L)
        )
        assertTrue(CharacterStrokeRepository.evaluateStroke(goodDraw, horizontalStroke, 100f, 100f))
        assertFalse(CharacterStrokeRepository.evaluateStroke(reversedDraw, horizontalStroke, 100f, 100f))
    }

    @Test
    fun wordKnowledgeProvidesCompoundsAndPolyphoneInfo() {
        val exp = WordKnowledgeRepository.buildExplanation("睡覺", null)
        assertNotNull(exp)
        assertTrue(exp!!.compounds.any { it.word == "睡著" })
        assertNotNull(exp.polyphoneNote)
        assertTrue(exp.contextualExamples.isNotEmpty())
    }
}
