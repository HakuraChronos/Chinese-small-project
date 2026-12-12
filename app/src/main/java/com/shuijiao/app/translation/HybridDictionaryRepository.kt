package com.shuijiao.app.translation

import com.shuijiao.app.data.ShuiJiaoDatabase
import com.shuijiao.app.data.WordKnowledgeRepository
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.model.DictionarySense
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.phonetics.HanVietDictionary

/**
 * Offline-first hybrid dictionary & translation repository:
 * 1. Instant local SQLite dictionary lookup (with Hán-Việt, TOCFL, Pinyin, 注音, examples)
 * 2. Online Cambridge-style dictionary/translation API (enriched with local Hán-Việt)
 * 3. Automatic ML Kit on-device offline sentence translation fallback when offline
 */
class HybridDictionaryRepository(
    private val database: ShuiJiaoDatabase,
    private val onlineService: TranslationService = OnlineTranslationRepository(),
    private val offlineEngine: OfflineTranslationEngine = OfflineTranslationEngine()
) : TranslationService {

    override suspend fun translate(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): Result<TranslationResult> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Input text is empty"))
        }

        // Tier 1: Instant local SQLite dictionary match (125k+ entries, 100% offline)
        val localMatch = database.findExactMatch(trimmed, source)
        if (localMatch != null) {
            // If target is Vietnamese and this CC-CEDICT entry doesn't have curated Vietnamese yet,
            // try translating to Vietnamese via offline ML Kit or online API while preserving rich local metadata
            if (target == AppLanguage.VIETNAMESE && localMatch.vietnamese.isBlank()) {
                val baseEntry = entryToTranslationResult(localMatch, source, target)
                val viTranslated = offlineEngine.translateOffline(localMatch.traditional, AppLanguage.TRADITIONAL_CHINESE, AppLanguage.VIETNAMESE)
                    .getOrNull()?.translatedText
                    ?: onlineService.translate(localMatch.traditional, AppLanguage.TRADITIONAL_CHINESE, AppLanguage.VIETNAMESE)
                        .getOrNull()?.translatedText
                return Result.success(
                    if (!viTranslated.isNullOrBlank()) {
                        baseEntry.copy(
                            translatedText = viTranslated,
                            secondaryTranslation = localMatch.english,
                            secondaryLang = AppLanguage.ENGLISH
                        )
                    } else {
                        baseEntry.copy(
                            translatedText = localMatch.english.substringBefore(';').trim(),
                            secondaryTranslation = "Hán-Việt: ${localMatch.hanViet.ifBlank { "—" }} (Download VI offline pack for full Vietnamese)",
                            secondaryLang = AppLanguage.ENGLISH
                        )
                    }
                )
            }
            return Result.success(entryToTranslationResult(localMatch, source, target))
        }

        // Tier 2: Online API (for full sentences or words outside local DB), enriched with Unihan Hán-Việt
        val onlineResult = onlineService.translate(trimmed, source, target)
        if (onlineResult.isSuccess) {
            val base = onlineResult.getOrThrow()
            val chineseText = when {
                source.isChinese -> base.sourceText
                target.isChinese -> base.translatedText
                else -> null
            }
            val enriched = base.copy(
                hanViet = base.hanViet ?: chineseText?.let { database.lookupHanViet(it) ?: HanVietDictionary.lookup(it) },
                explanation = chineseText?.let { WordKnowledgeRepository.buildExplanation(it, database) },
                isOfflineResult = false
            )
            return Result.success(enriched)
        }

        // Tier 3: Automatic on-device ML Kit offline sentence translation fallback
        val offlineResult = offlineEngine.translateOffline(trimmed, source, target)
        if (offlineResult.isSuccess) {
            val base = offlineResult.getOrThrow()
            val finalTranslated = if (target.isChinese) {
                database.convertSimplifiedWithUnihan(base.translatedText)
            } else {
                base.translatedText
            }
            val chineseText = when {
                source.isChinese -> base.sourceText
                target.isChinese -> finalTranslated
                else -> null
            }
            return Result.success(
                base.copy(
                    translatedText = finalTranslated,
                    hanViet = chineseText?.let { database.lookupHanViet(it) ?: HanVietDictionary.lookup(it) },
                    explanation = chineseText?.let { WordKnowledgeRepository.buildExplanation(it, database) }
                )
            )
        }

        return Result.failure(
            offlineResult.exceptionOrNull()
                ?: onlineResult.exceptionOrNull()
                ?: IllegalStateException("Unable to translate offline or online")
        )
    }

    fun entryToTranslationResult(
        entry: DictionaryEntry,
        source: AppLanguage,
        target: AppLanguage
    ): TranslationResult {
        val sourceText = when (source) {
            AppLanguage.TRADITIONAL_CHINESE -> entry.traditional
            AppLanguage.ENGLISH -> entry.english.substringBefore(';').trim()
            AppLanguage.VIETNAMESE -> entry.vietnamese.substringBefore(';').trim()
        }

        val targetAll = when (target) {
            AppLanguage.TRADITIONAL_CHINESE -> entry.traditional
            AppLanguage.ENGLISH -> entry.english
            AppLanguage.VIETNAMESE -> entry.vietnamese
        }
        val primaryTarget = targetAll.substringBefore(';').trim()
        val meaningsList = targetAll.split(';').map { it.trim() }.filter { it.isNotEmpty() }

        // Show the third language as a compact bilingual cross-reference!
        val (secondaryText, secondaryLang) = when {
            source.isChinese && target == AppLanguage.ENGLISH -> entry.vietnamese to AppLanguage.VIETNAMESE
            source.isChinese && target == AppLanguage.VIETNAMESE -> entry.english to AppLanguage.ENGLISH
            else -> null to null
        }

        return TranslationResult(
            sourceText = sourceText,
            translatedText = primaryTarget,
            sourceLang = source,
            targetLang = target,
            pinyin = entry.pinyin,
            zhuyin = entry.zhuyin,
            hanViet = entry.hanViet,
            tocflBand = entry.tocflBand,
            secondaryTranslation = secondaryText,
            secondaryLang = secondaryLang,
            senses = listOf(DictionarySense(partOfSpeech = entry.pos, meanings = meaningsList)),
            examples = if (entry.example.isNotBlank()) listOf(entry.example) else emptyList(),
            explanation = WordKnowledgeRepository.buildExplanation(entry.traditional, database),
            isOfflineResult = true
        )
    }
}
