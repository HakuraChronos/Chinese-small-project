package com.shuijiao.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shuijiao.app.data.ShuiJiaoDatabase
import com.shuijiao.app.handwriting.ModelState
import com.shuijiao.app.handwriting.OnlineHandwritingRecognizer
import com.shuijiao.app.handwriting.TraditionalChineseHandwritingRecognizer
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.model.DrawnStroke
import com.shuijiao.app.model.PackDownloadState
import com.shuijiao.app.model.PronunciationMode
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.ocr.OfflineChineseOcrRecognizer
import com.shuijiao.app.translation.HybridDictionaryRepository
import com.shuijiao.app.translation.OfflineTranslationEngine
import com.shuijiao.app.translation.OnlineTranslationRepository
import com.shuijiao.app.writing.CharacterStrokeGuide
import com.shuijiao.app.writing.CharacterStrokeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val label: String) {
    DICTIONARY("Dictionary"),
    WRITE("Write 筆順"),
    STUDY("Study 學習")
}

enum class ActiveSheet {
    BOOKMARKS,
    OFFLINE_PACKS
}

data class MainUiState(
    val activeTab: AppTab = AppTab.DICTIONARY,
    val selectedWriteChar: Char = '睡',
    val selectedStrokeGuide: CharacterStrokeGuide = CharacterStrokeRepository.getOrFallback('睡'),
    val studyBand: String = "ALL",
    val studyDeck: List<DictionaryEntry> = emptyList(),
    val masteredCount: Int = 0,
    val totalReviews: Int = 0,
    val sourceLanguage: AppLanguage = AppLanguage.TRADITIONAL_CHINESE,
    val targetLanguage: AppLanguage = AppLanguage.ENGLISH,
    val inputText: String = "",
    val suggestions: List<DictionaryEntry> = emptyList(),
    val translationResult: TranslationResult? = null,
    val isCurrentBookmarked: Boolean = false,
    val isTranslating: Boolean = false,
    val isScanningOcr: Boolean = false,
    val errorMessage: String? = null,
    val pronunciationMode: PronunciationMode = PronunciationMode.BOTH,
    val isDrawingMode: Boolean = true,
    val strokes: List<DrawnStroke> = emptyList(),
    val candidates: List<String> = emptyList(),
    val isRecognizing: Boolean = false,
    val handwritingModelState: ModelState = ModelState.Checking,
    val history: List<TranslationResult> = emptyList(),
    val bookmarks: List<TranslationResult> = emptyList(),
    val offlinePackStates: Map<AppLanguage, PackDownloadState> = AppLanguage.entries.associateWith {
        PackDownloadState.NOT_DOWNLOADED
    },
    val offlineDictionaryCount: Int = 0,
    val offlineCharInfoCount: Int = 0,
    val activeSheet: ActiveSheet? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Lazy initialization keeps heavy DB decompression (28.8 MB) and ML Kit native OCR loading off the UI main thread!
    private val databaseLazy = lazy { ShuiJiaoDatabase(application.applicationContext) }
    private val database: ShuiJiaoDatabase by databaseLazy

    private val offlineEngine = OfflineTranslationEngine()
    private val repository by lazy {
        HybridDictionaryRepository(
            database = database,
            onlineService = OnlineTranslationRepository(),
            offlineEngine = offlineEngine
        )
    }
    private val handwritingRecognizer = TraditionalChineseHandwritingRecognizer()
    private val onlineHandwritingRecognizer = OnlineHandwritingRecognizer()
    private val ocrRecognizerLazy = lazy { OfflineChineseOcrRecognizer() }
    private val ocrRecognizer: OfflineChineseOcrRecognizer by ocrRecognizerLazy

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var translateJob: Job? = null
    private var recognizeJob: Job? = null
    private var suggestJob: Job? = null
    private var lastCanvasWidth: Float = 0f
    private var lastCanvasHeight: Float = 0f

    init {
        loadInitialLocalState()
        initializeHandwritingModel()
        refreshOfflinePackStates()
    }

    private fun loadInitialLocalState() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = database.getDictionaryCount()
            val charCount = database.getCharInfoCount()
            val history = database.getRecentHistory(20)
            val bookmarks = database.getBookmarks()
            val deck = database.getDictionaryByBand("ALL")
            val (mastered, reviews) = database.getSrsStats()
            val initialGuide = database.getCharStrokeGuide('睡') ?: CharacterStrokeRepository.getOrFallback('睡')
            _uiState.update {
                it.copy(
                    offlineDictionaryCount = count,
                    offlineCharInfoCount = charCount,
                    selectedStrokeGuide = initialGuide,
                    history = history,
                    bookmarks = bookmarks,
                    studyDeck = deck,
                    masteredCount = mastered,
                    totalReviews = reviews
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == AppTab.STUDY) {
            refreshStudyDeck(_uiState.value.studyBand)
        }
    }

    fun selectWriteChar(ch: Char) {
        _uiState.update { it.copy(selectedWriteChar = ch) }
        viewModelScope.launch(Dispatchers.IO) {
            val guide = database.getCharStrokeGuide(ch) ?: CharacterStrokeRepository.getOrFallback(ch)
            _uiState.update { it.copy(selectedStrokeGuide = guide) }
        }
    }

    fun openCharacterInWriteTab(ch: Char) {
        _uiState.update { it.copy(selectedWriteChar = ch, activeTab = AppTab.WRITE) }
        viewModelScope.launch(Dispatchers.IO) {
            val guide = database.getCharStrokeGuide(ch) ?: CharacterStrokeRepository.getOrFallback(ch)
            _uiState.update { it.copy(selectedStrokeGuide = guide) }
        }
    }

    fun selectStudyBand(band: String) {
        _uiState.update { it.copy(studyBand = band) }
        refreshStudyDeck(band)
    }

    private fun refreshStudyDeck(band: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val deck = database.getDictionaryByBand(band)
            val (mastered, reviews) = database.getSrsStats()
            _uiState.update {
                it.copy(
                    studyDeck = deck,
                    masteredCount = mastered,
                    totalReviews = reviews
                )
            }
        }
    }

    fun recordStudyReview(traditional: String, rating: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            database.recordSrsReview(traditional, rating)
            val (mastered, reviews) = database.getSrsStats()
            _uiState.update {
                it.copy(
                    masteredCount = mastered,
                    totalReviews = reviews
                )
            }
        }
    }

    fun processOcrBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningOcr = true, errorMessage = null) }
            val result = withContext(Dispatchers.IO) {
                ocrRecognizer.recognizeFromBitmap(bitmap)
            }
            result.onSuccess { extracted ->
                _uiState.update { current ->
                    val target = if (current.targetLanguage == AppLanguage.TRADITIONAL_CHINESE) {
                        AppLanguage.ENGLISH
                    } else {
                        current.targetLanguage
                    }
                    current.copy(
                        activeTab = AppTab.DICTIONARY,
                        sourceLanguage = AppLanguage.TRADITIONAL_CHINESE,
                        targetLanguage = target,
                        inputText = extracted,
                        isDrawingMode = false,
                        isScanningOcr = false,
                        errorMessage = null
                    )
                }
                translateNow()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isScanningOcr = false,
                        errorMessage = err.localizedMessage ?: "Could not detect Traditional Chinese text in image"
                    )
                }
            }
        }
    }

    fun onVoiceSearchResult(spokenText: String) {
        if (spokenText.isBlank()) return
        _uiState.update {
            it.copy(
                activeTab = AppTab.DICTIONARY,
                inputText = spokenText.trim(),
                isDrawingMode = false,
                errorMessage = null
            )
        }
        translateNow()
    }

    fun showTransientError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun initializeHandwritingModel() {
        viewModelScope.launch {
            handwritingRecognizer.ensureModelDownloaded { state ->
                _uiState.update { it.copy(handwritingModelState = state) }
            }
        }
    }

    fun refreshOfflinePackStates() {
        viewModelScope.launch {
            val states = offlineEngine.getPackStates()
            _uiState.update { it.copy(offlinePackStates = states) }
        }
    }

    fun downloadOfflinePack(language: AppLanguage) {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    offlinePackStates = current.offlinePackStates + (language to PackDownloadState.DOWNLOADING)
                )
            }
            val ok = offlineEngine.downloadLanguagePack(language)
            _uiState.update { current ->
                current.copy(
                    offlinePackStates = current.offlinePackStates + (
                        language to if (ok) PackDownloadState.DOWNLOADED else PackDownloadState.ERROR
                    )
                )
            }
        }
    }

    fun downloadAllOfflinePacks() {
        initializeHandwritingModel()
        AppLanguage.entries.forEach { lang ->
            if (_uiState.value.offlinePackStates[lang] != PackDownloadState.DOWNLOADED) {
                downloadOfflinePack(lang)
            }
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.OFFLINE_PACKS) {
            refreshOfflinePackStates()
        }
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun setSourceLanguage(language: AppLanguage) {
        _uiState.update { current ->
            val newTarget = if (current.targetLanguage == language) {
                current.sourceLanguage
            } else {
                current.targetLanguage
            }
            current.copy(
                sourceLanguage = language,
                targetLanguage = newTarget,
                errorMessage = null
            )
        }
        if (_uiState.value.inputText.isNotBlank()) {
            translateNow()
        }
    }

    fun setTargetLanguage(language: AppLanguage) {
        _uiState.update { current ->
            val newSource = if (current.sourceLanguage == language) {
                current.targetLanguage
            } else {
                current.sourceLanguage
            }
            current.copy(
                sourceLanguage = newSource,
                targetLanguage = language,
                errorMessage = null
            )
        }
        if (_uiState.value.inputText.isNotBlank()) {
            translateNow()
        }
    }

    fun swapLanguages() {
        _uiState.update { current ->
            val swappedInput = current.translationResult?.translatedText ?: current.inputText
            current.copy(
                sourceLanguage = current.targetLanguage,
                targetLanguage = current.sourceLanguage,
                inputText = swappedInput,
                suggestions = emptyList(),
                translationResult = null,
                errorMessage = null
            )
        }
        if (_uiState.value.inputText.isNotBlank()) {
            translateNow()
        }
    }

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
        if (text.isBlank()) {
            translateJob?.cancel()
            suggestJob?.cancel()
            _uiState.update {
                it.copy(
                    suggestions = emptyList(),
                    translationResult = null,
                    isTranslating = false
                )
            }
            return
        }
        updateSuggestions(text)
        scheduleAutoTranslate()
    }

    private fun updateSuggestions(query: String) {
        suggestJob?.cancel()
        suggestJob = viewModelScope.launch(Dispatchers.IO) {
            val matches = database.searchSuggestions(query, limit = 6)
            _uiState.update { it.copy(suggestions = matches) }
        }
    }

    fun selectSuggestion(entry: DictionaryEntry) {
        val current = _uiState.value
        val source = AppLanguage.TRADITIONAL_CHINESE
        val target = if (current.targetLanguage == AppLanguage.TRADITIONAL_CHINESE) {
            AppLanguage.ENGLISH
        } else {
            current.targetLanguage
        }
        val result = repository.entryToTranslationResult(entry, source, target)
        viewModelScope.launch(Dispatchers.IO) {
            database.saveHistory(result)
            val bookmarked = database.isBookmarked(result.sourceText, result.sourceLang, result.targetLang)
            val updatedHistory = database.getRecentHistory(20)
            _uiState.update {
                it.copy(
                    sourceLanguage = source,
                    targetLanguage = target,
                    inputText = entry.traditional,
                    suggestions = emptyList(),
                    translationResult = result,
                    isCurrentBookmarked = bookmarked,
                    isDrawingMode = false,
                    history = updatedHistory,
                    errorMessage = null
                )
            }
        }
    }

    fun lookupWord(word: String, source: AppLanguage = AppLanguage.TRADITIONAL_CHINESE) {
        _uiState.update { current ->
            val target = if (current.targetLanguage == source) {
                if (source == AppLanguage.TRADITIONAL_CHINESE) AppLanguage.ENGLISH else AppLanguage.TRADITIONAL_CHINESE
            } else {
                current.targetLanguage
            }
            current.copy(
                sourceLanguage = source,
                targetLanguage = target,
                inputText = word,
                suggestions = emptyList(),
                isDrawingMode = false,
                errorMessage = null
            )
        }
        translateNow()
    }

    fun clearInput() {
        translateJob?.cancel()
        suggestJob?.cancel()
        _uiState.update {
            it.copy(
                inputText = "",
                suggestions = emptyList(),
                translationResult = null,
                isCurrentBookmarked = false,
                isTranslating = false,
                errorMessage = null
            )
        }
    }

    fun backspaceInput() {
        val current = _uiState.value.inputText
        if (current.isEmpty()) return
        onInputTextChanged(current.dropLast(1))
    }

    fun toggleCurrentBookmark() {
        val result = _uiState.value.translationResult ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val nowBookmarked = database.toggleBookmark(result)
            val updatedBookmarks = database.getBookmarks()
            _uiState.update {
                it.copy(
                    isCurrentBookmarked = nowBookmarked,
                    bookmarks = updatedBookmarks
                )
            }
        }
    }

    fun removeBookmark(item: TranslationResult) {
        viewModelScope.launch(Dispatchers.IO) {
            database.toggleBookmark(item)
            val updatedBookmarks = database.getBookmarks()
            val current = _uiState.value.translationResult
            val stillBookmarked = if (current != null) {
                database.isBookmarked(current.sourceText, current.sourceLang, current.targetLang)
            } else {
                false
            }
            _uiState.update {
                it.copy(
                    bookmarks = updatedBookmarks,
                    isCurrentBookmarked = stillBookmarked
                )
            }
        }
    }

    fun cyclePronunciationMode() {
        _uiState.update { current ->
            val next = when (current.pronunciationMode) {
                PronunciationMode.BOTH -> PronunciationMode.PINYIN
                PronunciationMode.PINYIN -> PronunciationMode.ZHUYIN
                PronunciationMode.ZHUYIN -> PronunciationMode.BOTH
            }
            current.copy(pronunciationMode = next)
        }
    }

    fun toggleDrawingMode() {
        _uiState.update { it.copy(isDrawingMode = !it.isDrawingMode) }
    }

    fun onStrokeFinished(stroke: DrawnStroke, canvasWidth: Float, canvasHeight: Float) {
        if (stroke.points.isEmpty()) return
        lastCanvasWidth = canvasWidth
        lastCanvasHeight = canvasHeight
        _uiState.update { it.copy(strokes = it.strokes + stroke) }
        scheduleHandwritingRecognition()
    }

    fun undoLastStroke() {
        _uiState.update { current ->
            val updated = current.strokes.dropLast(1)
            current.copy(
                strokes = updated,
                candidates = if (updated.isEmpty()) emptyList() else current.candidates
            )
        }
        if (_uiState.value.strokes.isNotEmpty()) {
            scheduleHandwritingRecognition()
        }
    }

    fun clearCanvas() {
        recognizeJob?.cancel()
        _uiState.update {
            it.copy(
                strokes = emptyList(),
                candidates = emptyList(),
                isRecognizing = false
            )
        }
    }

    fun selectCandidate(character: String) {
        _uiState.update { current ->
            val adjustedSource = AppLanguage.TRADITIONAL_CHINESE
            val adjustedTarget = if (current.targetLanguage == AppLanguage.TRADITIONAL_CHINESE) {
                if (current.sourceLanguage != AppLanguage.TRADITIONAL_CHINESE) {
                    current.sourceLanguage
                } else {
                    AppLanguage.ENGLISH
                }
            } else {
                current.targetLanguage
            }

            current.copy(
                sourceLanguage = adjustedSource,
                targetLanguage = adjustedTarget,
                inputText = current.inputText + character,
                strokes = emptyList(),
                candidates = emptyList(),
                isRecognizing = false,
                errorMessage = null
            )
        }
        updateSuggestions(_uiState.value.inputText)
        translateNow()
    }

    fun loadSavedOrHistoryItem(item: TranslationResult) {
        viewModelScope.launch(Dispatchers.IO) {
            val bookmarked = database.isBookmarked(item.sourceText, item.sourceLang, item.targetLang)
            _uiState.update {
                it.copy(
                    sourceLanguage = item.sourceLang,
                    targetLanguage = item.targetLang,
                    inputText = item.sourceText,
                    suggestions = emptyList(),
                    translationResult = item,
                    isCurrentBookmarked = bookmarked,
                    activeSheet = null,
                    isDrawingMode = false,
                    errorMessage = null
                )
            }
        }
    }

    fun translateNow() {
        translateJob?.cancel()
        val snapshot = _uiState.value
        val text = snapshot.inputText.trim()
        if (text.isEmpty()) return

        translateJob = viewModelScope.launch {
            _uiState.update { it.copy(isTranslating = true, errorMessage = null) }
            val result = withContext(Dispatchers.IO) {
                repository.translate(
                    text = text,
                    source = snapshot.sourceLanguage,
                    target = snapshot.targetLanguage
                )
            }
            result.onSuccess { translated ->
                val (bookmarked, updatedHistory) = withContext(Dispatchers.IO) {
                    database.saveHistory(translated)
                    val isBm = database.isBookmarked(
                        translated.sourceText,
                        translated.sourceLang,
                        translated.targetLang
                    )
                    isBm to database.getRecentHistory(20)
                }
                _uiState.update { current ->
                    current.copy(
                        translationResult = translated,
                        isCurrentBookmarked = bookmarked,
                        isTranslating = false,
                        errorMessage = null,
                        history = updatedHistory
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isTranslating = false,
                        errorMessage = err.localizedMessage ?: "Lookup failed — check internet or download offline packs"
                    )
                }
            }
        }
    }

    private fun scheduleAutoTranslate() {
        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            delay(450)
            translateNow()
        }
    }

    private fun scheduleHandwritingRecognition() {
        recognizeJob?.cancel()
        recognizeJob = viewModelScope.launch {
            delay(180)
            val state = _uiState.value
            if (state.strokes.isEmpty()) return@launch

            _uiState.update { it.copy(isRecognizing = true) }

            val results = try {
                if (state.handwritingModelState is ModelState.Ready) {
                    val mlKitCandidates = handwritingRecognizer.recognize(
                        strokes = state.strokes,
                        canvasWidth = lastCanvasWidth,
                        canvasHeight = lastCanvasHeight,
                        preContext = state.inputText
                    )
                    if (mlKitCandidates.isNotEmpty()) {
                        mlKitCandidates
                    } else {
                        onlineHandwritingRecognizer.recognize(
                            strokes = state.strokes,
                            canvasWidth = lastCanvasWidth,
                            canvasHeight = lastCanvasHeight,
                            preContext = state.inputText
                        )
                    }
                } else {
                    onlineHandwritingRecognizer.recognize(
                        strokes = state.strokes,
                        canvasWidth = lastCanvasWidth,
                        canvasHeight = lastCanvasHeight,
                        preContext = state.inputText
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }

            _uiState.update {
                it.copy(
                    candidates = if (results.isNotEmpty()) results else it.candidates,
                    isRecognizing = false
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        handwritingRecognizer.close()
        if (ocrRecognizerLazy.isInitialized()) {
            ocrRecognizer.close()
        }
        if (databaseLazy.isInitialized()) {
            database.close()
        }
    }
}
