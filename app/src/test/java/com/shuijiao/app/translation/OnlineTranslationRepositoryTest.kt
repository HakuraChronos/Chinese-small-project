package com.shuijiao.app.translation

import com.shuijiao.app.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class OnlineTranslationRepositoryTest {

    @Test
    fun parsesGoogleResponseWithTraditionalChineseTargetAndPhonetics() {
        val sampleJson = """
            [
              [
                ["水餃", "dumpling", null, null, 1],
                [null, null, "Shuǐjiǎo", null]
              ],
              null,
              "en"
            ]
        """.trimIndent()

        val repo = OnlineTranslationRepository()
        val result = repo.parseGoogleResponse(
            body = sampleJson,
            originalText = "dumpling",
            source = AppLanguage.ENGLISH,
            target = AppLanguage.TRADITIONAL_CHINESE
        )

        assertEquals("水餃", result.translatedText)
        assertEquals("Shuǐjiǎo", result.pinyin)
        assertEquals("ㄕㄨㄟˇ ㄐㄧㄠˇ", result.zhuyin)
    }

    @Test
    fun parsesGoogleResponseWithTraditionalChineseSourceToVietnamese() {
        val sampleJson = """
            [
              [
                ["Xin chào", "你好", null, null, 1],
                [null, null, null, "Nǐ hǎo"]
              ],
              null,
              "zh-TW"
            ]
        """.trimIndent()

        val repo = OnlineTranslationRepository()
        val result = repo.parseGoogleResponse(
            body = sampleJson,
            originalText = "你好",
            source = AppLanguage.TRADITIONAL_CHINESE,
            target = AppLanguage.VIETNAMESE
        )

        assertEquals("Xin chào", result.translatedText)
        assertEquals("Nǐ hǎo", result.pinyin)
        assertNotNull(result.zhuyin)
        assertEquals("ㄋㄧˇ ㄏㄠˇ", result.zhuyin)
    }
}
