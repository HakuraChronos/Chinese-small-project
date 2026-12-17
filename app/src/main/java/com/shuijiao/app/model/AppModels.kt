package com.shuijiao.app.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val locale: Locale
) {
    TRADITIONAL_CHINESE(
        code = "zh-TW",
        displayName = "Traditional Chinese",
        nativeName = "繁體中文",
        locale = Locale.TAIWAN
    ),
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        locale = Locale.US
    ),
    VIETNAMESE(
        code = "vi",
        displayName = "Vietnamese",
        nativeName = "Tiếng Việt",
        locale = Locale("vi", "VN")
    );

    val isChinese: Boolean
        get() = this == TRADITIONAL_CHINESE
}

enum class PronunciationMode(val label: String) {
    BOTH("Pinyin + 注音"),
    PINYIN("Pinyin"),
    ZHUYIN("注音")
}

data class DictionarySense(
    val partOfSpeech: String,
    val meanings: List<String>
)

data class CompoundWordInfo(
    val word: String,
    val pinyin: String,
    val hanViet: String,
    val meaningEn: String,
    val meaningVi: String,
    val shiftNote: String = ""
)

data class UsageExample(
    val context: String,
    val chinese: String,
    val pinyin: String,
    val english: String,
    val vietnamese: String
)

data class WordExplanation(
    val usageNote: String,
    val etymologyOrTip: String = "",
    val polyphoneNote: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val compounds: List<CompoundWordInfo> = emptyList(),
    val contextualExamples: List<UsageExample> = emptyList()
)

data class SentenceToken(
    val text: String,
    val pinyin: String = "",
    val zhuyin: String = "",
    val hanViet: String = "",
    val meaningEn: String = "",
    val meaningVi: String = "",
    val primaryTone: Int = 0,
    val isPunctuation: Boolean = false
)

data class GrammarTip(
    val pattern: String,
    val titleVi: String,
    val explanationVi: String,
    val explanationEn: String
)

data class ToneSandhiNote(
    val segment: String,
    val ruleTitle: String,
    val detailVi: String,
    val detailEn: String
)

data class SentenceAnalysis(
    val tokens: List<SentenceToken>,
    val fullPinyin: String,
    val fullZhuyin: String,
    val fullHanViet: String,
    val grammarTips: List<GrammarTip> = emptyList(),
    val toneSandhiNotes: List<ToneSandhiNote> = emptyList()
)

data class DictionaryEntry(
    val traditional: String,
    val simplified: String,
    val pinyin: String,
    val zhuyin: String,
    val hanViet: String,
    val pos: String,
    val english: String,
    val vietnamese: String,
    val tocflBand: String,
    val example: String
)

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val sourceLang: AppLanguage,
    val targetLang: AppLanguage,
    val pinyin: String? = null,
    val zhuyin: String? = null,
    val hanViet: String? = null,
    val tocflBand: String? = null,
    val secondaryTranslation: String? = null,
    val secondaryLang: AppLanguage? = null,
    val senses: List<DictionarySense> = emptyList(),
    val examples: List<String> = emptyList(),
    val explanation: WordExplanation? = null,
    val sentenceAnalysis: SentenceAnalysis? = null,
    val isOfflineResult: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

enum class PackDownloadState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    ERROR
}

data class OfflinePackInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val state: PackDownloadState
)

data class DrawnPoint(
    val x: Float,
    val y: Float,
    val timestamp: Long
)

data class DrawnStroke(
    val points: List<DrawnPoint>
)
