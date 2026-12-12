package com.shuijiao.app.phonetics

import org.junit.Assert.assertEquals
import org.junit.Test

class PinyinToZhuyinConverterTest {

    @Test
    fun convertsBasicSpacedPinyin() {
        assertEquals("ㄋㄧˇ ㄏㄠˇ", PinyinToZhuyinConverter.convert("Nǐ hǎo"))
        assertEquals("ㄕㄨㄟˇ ㄐㄧㄠˇ", PinyinToZhuyinConverter.convert("shuǐ jiǎo"))
    }

    @Test
    fun convertsConcatenatedPinyinWords() {
        assertEquals("ㄈㄢˊ ㄊㄧˇ ㄓㄨㄥ ㄨㄣˊ", PinyinToZhuyinConverter.convert("Fántǐ Zhōngwén"))
        assertEquals("ㄌㄠˇ ㄕ", PinyinToZhuyinConverter.convert("lǎoshī"))
        assertEquals("ㄈㄢˋ ㄍㄨㄢˇ", PinyinToZhuyinConverter.convert("fànguǎn"))
    }

    @Test
    fun convertsSpecialJqxAndUmlautSyllables() {
        assertEquals("ㄒㄩㄝˊ ㄒㄧˊ", PinyinToZhuyinConverter.convert("xuéxí"))
        assertEquals("ㄌㄩˋ ㄔㄚˊ", PinyinToZhuyinConverter.convert("lǜ chá"))
        assertEquals("ㄋㄩˇ ㄦˊ", PinyinToZhuyinConverter.convert("nǚ'ér"))
    }

    @Test
    fun convertsStandaloneAndNeutralToneSyllables() {
        assertEquals("ㄓ ㄔ ㄕ ㄖ ㄗ ㄘ ㄙ", PinyinToZhuyinConverter.convert("zhī chī shī rī zī cī sī"))
        assertEquals("ㄨㄛˇ ˙ㄉㄜ", PinyinToZhuyinConverter.convert("wǒ de"))
    }
}
