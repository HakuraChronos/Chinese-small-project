package com.shuijiao.app.translation

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.PackDownloadState
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.phonetics.HanVietDictionary
import com.shuijiao.app.phonetics.SimplifiedToTraditionalConverter
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * On-device offline sentence translator powered by Google ML Kit Translate.
 * Automatically converts Chinese output into Taiwan Traditional Chinese and
 * attaches Hán-Việt readings.
 */
class OfflineTranslationEngine {

    private val modelManager = RemoteModelManager.getInstance()

    private fun toMlKitCode(lang: AppLanguage): String = when (lang) {
        AppLanguage.TRADITIONAL_CHINESE -> TranslateLanguage.CHINESE
        AppLanguage.ENGLISH -> TranslateLanguage.ENGLISH
        AppLanguage.VIETNAMESE -> TranslateLanguage.VIETNAMESE
    }

    suspend fun getPackStates(): Map<AppLanguage, PackDownloadState> {
        return try {
            val downloaded = withTimeout(5_000L) {
                modelManager.getDownloadedModels(TranslateRemoteModel::class.java).await()
            }.map { it.language }.toSet()

            AppLanguage.entries.associateWith { lang ->
                if (toMlKitCode(lang) in downloaded) {
                    PackDownloadState.DOWNLOADED
                } else {
                    PackDownloadState.NOT_DOWNLOADED
                }
            }
        } catch (_: Exception) {
            AppLanguage.entries.associateWith { PackDownloadState.NOT_DOWNLOADED }
        }
    }

    suspend fun downloadLanguagePack(lang: AppLanguage): Boolean {
        return try {
            val model = TranslateRemoteModel.Builder(toMlKitCode(lang)).build()
            val conditions = DownloadConditions.Builder().build()
            withTimeout(90_000L) {
                modelManager.download(model, conditions).await()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun isPairReady(source: AppLanguage, target: AppLanguage): Boolean {
        val states = getPackStates()
        return states[source] == PackDownloadState.DOWNLOADED &&
            states[target] == PackDownloadState.DOWNLOADED
    }

    suspend fun translateOffline(
        text: String,
        source: AppLanguage,
        target: AppLanguage
    ): Result<TranslationResult> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty text"))
        }

        if (!isPairReady(source, target)) {
            return Result.failure(
                IllegalStateException(
                    "Offline packs for ${source.nativeName} & ${target.nativeName} aren't downloaded yet. Tap the Offline Packs icon in the top bar to download them."
                )
            )
        }

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(toMlKitCode(source))
            .setTargetLanguage(toMlKitCode(target))
            .build()
        val translator = Translation.getClient(options)

        return try {
            val inputForMlKit = if (source.isChinese) {
                SimplifiedToTraditionalConverter.toSimplified(trimmed)
            } else {
                trimmed
            }

            val rawTranslated = withTimeout(15_000L) {
                translator.translate(inputForMlKit).await()
            }

            val finalTranslated = if (target.isChinese) {
                SimplifiedToTraditionalConverter.toTraditional(rawTranslated)
            } else {
                rawTranslated
            }

            val chineseText = when {
                source.isChinese -> trimmed
                target.isChinese -> finalTranslated
                else -> null
            }

            Result.success(
                TranslationResult(
                    sourceText = trimmed,
                    translatedText = finalTranslated,
                    sourceLang = source,
                    targetLang = target,
                    hanViet = chineseText?.let { HanVietDictionary.lookup(it) },
                    isOfflineResult = true
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            translator.close()
        }
    }
}
