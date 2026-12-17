package com.shuijiao.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuijiao.app.handwriting.ModelState
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.model.DictionarySense
import com.shuijiao.app.model.DrawnStroke
import com.shuijiao.app.model.PackDownloadState
import com.shuijiao.app.model.PronunciationMode
import com.shuijiao.app.model.SentenceAnalysis
import com.shuijiao.app.model.TranslationResult
import com.shuijiao.app.ui.components.HandwritingPad
import com.shuijiao.app.ui.theme.CambridgeBlue
import com.shuijiao.app.ui.theme.CambridgeNavy
import com.shuijiao.app.ui.theme.CambridgeNavyDark
import com.shuijiao.app.ui.theme.CambridgeYellow
import com.shuijiao.app.ui.theme.ShuiJiaoTheme

private data class StarterWord(
    val hanzi: String,
    val pinyin: String,
    val zhuyin: String,
    val hanViet: String,
    val gloss: String
)

private val StarterWords = listOf(
    StarterWord("睡覺", "shuì jiào", "ㄕㄨㄟˋ ㄐㄧㄠˋ", "Thụy Giác", "sleep • ngủ"),
    StarterWord("喜歡", "xǐ huān", "ㄒㄧˇ ㄏㄨㄢ", "Hỷ Hoan", "like • thích"),
    StarterWord("謝謝", "xiè xie", "ㄒㄧㄝˋ ˙ㄒㄧㄝ", "Tạ Tạ", "thank you • cảm ơn"),
    StarterWord("學習", "xué xí", "ㄒㄩㄝˊ ㄒㄧˊ", "Học Tập", "learn • học tập"),
    StarterWord("加油", "jiā yóu", "ㄐㄧㄚ ㄧㄡˊ", "Gia Du", "keep going • cố lên")
)

private data class BeginnerPhrase(
    val tag: String,
    val chinese: String,
    val glossVi: String
)

private val BeginnerPhrases = listOf(
    BeginnerPhrase("Food • Ăn uống", "我明天想去台北吃牛肉麵。", "Ngày mai tôi muốn đi Đài Bắc ăn mì bò."),
    BeginnerPhrase("Travel • Hỏi đường", "請問洗手間在哪裡？", "Xin hỏi nhà vệ sinh ở đâu?"),
    BeginnerPhrase("Shop • Mua sắm", "這杯珍珠奶茶多少錢？", "Ly trà sữa trân châu này bao nhiêu tiền?"),
    BeginnerPhrase("Polite • Giao tiếp", "對不起，我不太會說中文。", "Xin lỗi, tôi chưa biết nói tiếng Trung lắm."),
    BeginnerPhrase("Study • Học tập", "因為我很喜歡台灣，所以開始學繁體中文。", "Vì tôi rất thích Đài Loan nên bắt đầu học tiếng Trung phồn thể.")
)

@Composable
fun TranslateScreen(
    viewModel: MainViewModel,
    onSpeak: (String, AppLanguage) -> Unit,
    onSpeakSlow: (String, AppLanguage) -> Unit = onSpeak,
    onCameraOcr: () -> Unit = {},
    onVoiceSearch: (AppLanguage) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    TranslateScreenContent(
        uiState = uiState,
        onCyclePronunciationMode = viewModel::cyclePronunciationMode,
        onSelectSource = viewModel::setSourceLanguage,
        onSelectTarget = viewModel::setTargetLanguage,
        onSwapLanguages = viewModel::swapLanguages,
        onInputTextChanged = viewModel::onInputTextChanged,
        onSelectSuggestion = viewModel::selectSuggestion,
        onLookupWord = { viewModel.lookupWord(it) },
        onToggleDrawingMode = viewModel::toggleDrawingMode,
        onClearInput = viewModel::clearInput,
        onTranslateNow = viewModel::translateNow,
        onStrokeFinished = viewModel::onStrokeFinished,
        onSelectCandidate = viewModel::selectCandidate,
        onUndoStroke = viewModel::undoLastStroke,
        onClearCanvas = viewModel::clearCanvas,
        onBackspace = viewModel::backspaceInput,
        onRetryModelDownload = viewModel::initializeHandwritingModel,
        onToggleBookmark = viewModel::toggleCurrentBookmark,
        onRemoveBookmark = viewModel::removeBookmark,
        onLoadSavedOrHistory = viewModel::loadSavedOrHistoryItem,
        onOpenSheet = viewModel::openSheet,
        onCloseSheet = viewModel::closeSheet,
        onDownloadOfflinePack = viewModel::downloadOfflinePack,
        onDownloadAllPacks = viewModel::downloadAllOfflinePacks,
        onOpenCharBreakdown = viewModel::openCharacterInWriteTab,
        onCameraOcr = onCameraOcr,
        onVoiceSearch = { onVoiceSearch(uiState.sourceLanguage) },
        onSpeak = onSpeak,
        onSpeakSlow = onSpeakSlow
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslateScreenContent(
    uiState: MainUiState,
    onCyclePronunciationMode: () -> Unit = {},
    onSelectSource: (AppLanguage) -> Unit = {},
    onSelectTarget: (AppLanguage) -> Unit = {},
    onSwapLanguages: () -> Unit = {},
    onInputTextChanged: (String) -> Unit = {},
    onSelectSuggestion: (DictionaryEntry) -> Unit = {},
    onLookupWord: (String) -> Unit = {},
    onToggleDrawingMode: () -> Unit = {},
    onClearInput: () -> Unit = {},
    onTranslateNow: () -> Unit = {},
    onStrokeFinished: (DrawnStroke, Float, Float) -> Unit = { _, _, _ -> },
    onSelectCandidate: (String) -> Unit = {},
    onUndoStroke: () -> Unit = {},
    onClearCanvas: () -> Unit = {},
    onBackspace: () -> Unit = {},
    onRetryModelDownload: () -> Unit = {},
    onToggleBookmark: () -> Unit = {},
    onRemoveBookmark: (TranslationResult) -> Unit = {},
    onLoadSavedOrHistory: (TranslationResult) -> Unit = {},
    onOpenSheet: (ActiveSheet) -> Unit = {},
    onCloseSheet: () -> Unit = {},
    onDownloadOfflinePack: (AppLanguage) -> Unit = {},
    onDownloadAllPacks: () -> Unit = {},
    onOpenCharBreakdown: (Char) -> Unit = {},
    onCameraOcr: () -> Unit = {},
    onVoiceSearch: () -> Unit = {},
    onSpeak: (String, AppLanguage) -> Unit = { _, _ -> },
    onSpeakSlow: (String, AppLanguage) -> Unit = { _, _ -> }
) {
    val clipboard = LocalClipboardManager.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CambridgeDictionaryHeader(
                uiState = uiState,
                onCyclePronunciationMode = onCyclePronunciationMode,
                onSelectSource = onSelectSource,
                onSelectTarget = onSelectTarget,
                onSwapLanguages = onSwapLanguages,
                onInputTextChanged = onInputTextChanged,
                onToggleDrawingMode = onToggleDrawingMode,
                onClearInput = onClearInput,
                onSearch = onTranslateNow,
                onOpenBookmarks = { onOpenSheet(ActiveSheet.BOOKMARKS) },
                onOpenOfflinePacks = { onOpenSheet(ActiveSheet.OFFLINE_PACKS) },
                onCameraOcr = onCameraOcr,
                onVoiceSearch = onVoiceSearch
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Instant offline search-as-you-type autocomplete suggestions
            AnimatedVisibility(visible = uiState.suggestions.isNotEmpty()) {
                AutocompleteSuggestionsCard(
                    suggestions = uiState.suggestions,
                    onSelect = onSelectSuggestion
                )
            }

            // Collapsible Handwriting Pad directly below the Cambridge search header
            AnimatedVisibility(visible = uiState.isDrawingMode) {
                HandwritingPad(
                    strokes = uiState.strokes,
                    candidates = uiState.candidates,
                    isRecognizing = uiState.isRecognizing,
                    modelState = uiState.handwritingModelState,
                    onStrokeFinished = onStrokeFinished,
                    onSelectCandidate = onSelectCandidate,
                    onUndoStroke = onUndoStroke,
                    onClearCanvas = onClearCanvas,
                    onBackspace = onBackspace,
                    onRetryModelDownload = onRetryModelDownload
                )
            }

            // Error Banner
            uiState.errorMessage?.let { error ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Main Dictionary Entry Card (Cambridge Dictionary layout + Hán-Việt + TOCFL)
            if (uiState.translationResult != null) {
                DictionaryEntryCard(
                    result = uiState.translationResult,
                    isBookmarked = uiState.isCurrentBookmarked,
                    pronunciationMode = uiState.pronunciationMode,
                    onToggleBookmark = onToggleBookmark,
                    onOpenCharBreakdown = onOpenCharBreakdown,
                    onLookupWord = onLookupWord,
                    onSpeakChinese = { onSpeak(it, AppLanguage.TRADITIONAL_CHINESE) },
                    onSpeakSource = {
                        onSpeak(uiState.translationResult.sourceText, uiState.translationResult.sourceLang)
                    },
                    onSpeakSourceSlow = {
                        onSpeakSlow(uiState.translationResult.sourceText, uiState.translationResult.sourceLang)
                    },
                    onSpeakTarget = {
                        onSpeak(uiState.translationResult.translatedText, uiState.translationResult.targetLang)
                    },
                    onSpeakTargetSlow = {
                        onSpeakSlow(uiState.translationResult.translatedText, uiState.translationResult.targetLang)
                    },
                    onCopyTarget = {
                        clipboard.setText(AnnotatedString(uiState.translationResult.translatedText))
                    }
                )
            } else if (!uiState.isTranslating) {
                StarterWordsSection(onWordClick = onLookupWord)
                BeginnerPhrasesSection(onPhraseClick = onLookupWord)
            }

            // Recent Lookups (persisted in SQLite)
            if (uiState.history.isNotEmpty()) {
                RecentLookupsSection(
                    history = uiState.history,
                    onClick = onLoadSavedOrHistory
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Saved Bookmarks & Offline Packs Modal Bottom Sheets
    when (uiState.activeSheet) {
        ActiveSheet.BOOKMARKS -> {
            ModalBottomSheet(onDismissRequest = onCloseSheet) {
                BookmarksSheetContent(
                    bookmarks = uiState.bookmarks,
                    onSelect = onLoadSavedOrHistory,
                    onRemove = onRemoveBookmark
                )
            }
        }
        ActiveSheet.OFFLINE_PACKS -> {
            ModalBottomSheet(onDismissRequest = onCloseSheet) {
                OfflinePacksSheetContent(
                    dictionaryCount = uiState.offlineDictionaryCount,
                    charInfoCount = uiState.offlineCharInfoCount,
                    handwritingState = uiState.handwritingModelState,
                    packStates = uiState.offlinePackStates,
                    onRetryHandwriting = onRetryModelDownload,
                    onDownloadPack = onDownloadOfflinePack,
                    onDownloadAll = onDownloadAllPacks
                )
            }
        }
        null -> Unit
    }
}

@Composable
private fun CambridgeDictionaryHeader(
    uiState: MainUiState,
    onCyclePronunciationMode: () -> Unit,
    onSelectSource: (AppLanguage) -> Unit,
    onSelectTarget: (AppLanguage) -> Unit,
    onSwapLanguages: () -> Unit,
    onInputTextChanged: (String) -> Unit,
    onToggleDrawingMode: () -> Unit,
    onClearInput: () -> Unit,
    onSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenOfflinePacks: () -> Unit,
    onCameraOcr: () -> Unit,
    onVoiceSearch: () -> Unit
) {
    val allPacksDownloaded = uiState.offlinePackStates.values.all { it == PackDownloadState.DOWNLOADED }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CambridgeNavy)
            .statusBarsPadding()
    ) {
        // Brand row + Offline Packs + Bookmarks + Pronunciation toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFFFCF7),
                    border = BorderStroke(1.8.dp, Color(0xFFC62828))
                ) {
                    Text(
                        text = "睡覺",
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Column {
                    Text(
                        text = "ShuiJiao",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "繁體 • EN • VI",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(onClick = onOpenOfflinePacks, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (allPacksDownloaded) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                        contentDescription = "Offline packs",
                        tint = if (allPacksDownloaded) Color(0xFF81C995) else CambridgeYellow,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onOpenBookmarks, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (uiState.bookmarks.isNotEmpty()) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Saved words",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.clickable(onClick = onCyclePronunciationMode)
                ) {
                    Text(
                        text = uiState.pronunciationMode.label,
                        color = CambridgeYellow,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Cambridge-style integrated search bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (uiState.inputText.isEmpty()) {
                        Text(
                            text = "Search Hanzi, Pinyin, EN, VI...",
                            color = Color(0xFF7B879E),
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = uiState.inputText,
                        onValueChange = onInputTextChanged,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = CambridgeNavyDark,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(CambridgeBlue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (uiState.inputText.isNotEmpty()) {
                    IconButton(onClick = onClearInput, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = Color(0xFF6B778C),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(onClick = onVoiceSearch, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice search",
                        tint = Color(0xFF4F5B72),
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(onClick = onCameraOcr, modifier = Modifier.size(32.dp)) {
                    if (uiState.isScanningOcr) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Offline Camera OCR",
                            tint = Color(0xFF4F5B72),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (uiState.isDrawingMode) CambridgeBlue.copy(alpha = 0.14f) else Color.Transparent,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleDrawingMode)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Draw,
                            contentDescription = "Toggle handwriting",
                            tint = if (uiState.isDrawingMode) CambridgeBlue else Color(0xFF4F5B72),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Surface(
                    shape = CircleShape,
                    color = CambridgeYellow,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(enabled = uiState.inputText.isNotBlank() && !uiState.isTranslating) {
                            onSearch()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (uiState.isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = CambridgeNavyDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = CambridgeNavyDark,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Compact dictionary direction selector strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HeaderLanguagePicker(
                selected = uiState.sourceLanguage,
                onSelected = onSelectSource
            )
            IconButton(
                onClick = onSwapLanguages,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Swap languages",
                    tint = CambridgeYellow,
                    modifier = Modifier.size(19.dp)
                )
            }
            HeaderLanguagePicker(
                selected = uiState.targetLanguage,
                onSelected = onSelectTarget
            )
        }

        // Signature Cambridge Golden-Yellow accent stripe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(CambridgeYellow)
        )
    }
}

@Composable
private fun HeaderLanguagePicker(
    selected: AppLanguage,
    onSelected: (AppLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selected.nativeName,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(lang.nativeName, fontWeight = FontWeight.SemiBold)
                            Text(
                                lang.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelected(lang)
                    }
                )
            }
        }
    }
}

@Composable
private fun AutocompleteSuggestionsCard(
    suggestions: List<DictionaryEntry>,
    onSelect: (DictionaryEntry) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CambridgeBlue.copy(alpha = 0.35f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            suggestions.forEachIndexed { index, entry ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(entry) }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = entry.traditional,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "/${entry.pinyin}/",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = entry.hanViet,
                                style = MaterialTheme.typography.labelSmall,
                                color = CambridgeBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val gloss = listOf(
                            entry.english.substringBefore(';').trim(),
                            entry.vietnamese.substringBefore(';').trim()
                        ).filter { it.isNotEmpty() }.joinToString(" • ")
                        Text(
                            text = gloss,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (entry.tocflBand.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CambridgeYellow.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = entry.tocflBand,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictionaryEntryCard(
    result: TranslationResult,
    isBookmarked: Boolean,
    pronunciationMode: PronunciationMode,
    onToggleBookmark: () -> Unit,
    onOpenCharBreakdown: (Char) -> Unit,
    onLookupWord: (String) -> Unit,
    onSpeakChinese: (String) -> Unit,
    onSpeakSource: () -> Unit,
    onSpeakSourceSlow: () -> Unit,
    onSpeakTarget: () -> Unit,
    onSpeakTargetSlow: () -> Unit,
    onCopyTarget: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(CambridgeBlue)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Header: Language + TOCFL + Offline badge + Bookmark + Audio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = result.sourceLang.displayName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CambridgeBlue,
                                letterSpacing = 0.6.sp
                            )
                            result.tocflBand?.takeIf { it.isNotBlank() }?.let { band ->
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = CambridgeYellow
                                ) {
                                    Text(
                                        text = "TOCFL $band",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CambridgeNavyDark,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (result.isOfflineResult) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFE6F4EA)
                                ) {
                                    Text(
                                        text = "Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF137333),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.sourceText,
                            fontSize = if (result.sourceText.length <= 6) 30.sp else 21.sp,
                            lineHeight = if (result.sourceText.length <= 6) 36.sp else 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = onToggleBookmark, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Save word",
                                tint = if (isBookmarked) CambridgeYellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AudioCircleButton(
                            label = if (result.sourceLang.isChinese) "TW" else result.sourceLang.code.uppercase(),
                            onClick = onSpeakSource
                        )
                        if (result.sourceLang.isChinese) {
                            AudioCircleButton(
                                label = "0.6x",
                                onClick = onSpeakSourceSlow
                            )
                        }
                    }
                }

                // Phonetics & Hán-Việt strip
                val hasMeta = !result.pinyin.isNullOrBlank() ||
                    !result.zhuyin.isNullOrBlank() ||
                    !result.hanViet.isNullOrBlank()

                if (hasMeta) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (pronunciationMode == PronunciationMode.BOTH || pronunciationMode == PronunciationMode.PINYIN) {
                            result.pinyin?.let { pinyin ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "/$pinyin/",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        if (pronunciationMode == PronunciationMode.BOTH || pronunciationMode == PronunciationMode.ZHUYIN) {
                            result.zhuyin?.let { zhuyin ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CambridgeYellow.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = zhuyin,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        result.hanViet?.let { hv ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CambridgeBlue.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Hán-Việt: $hv",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CambridgeBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(14.dp))

                // Primary Meaning Block with Cambridge Blue left border
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(54.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(CambridgeBlue)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = result.targetLang.nativeName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (result.targetLang.isChinese) {
                                    AudioCircleButton(label = "0.6x", onClick = onSpeakTargetSlow)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                IconButton(onClick = onSpeakTarget, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak translation",
                                        tint = CambridgeBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = onCopyTarget, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy translation",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = result.translatedText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Bilingual Cross-Reference (shows the 3rd language when available offline!)
                if (!result.secondaryTranslation.isNullOrBlank() && result.secondaryLang != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${result.secondaryLang.nativeName}:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CambridgeBlue
                            )
                            Text(
                                text = result.secondaryTranslation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Beginner Sentence Analysis: Ruby Text (Pinyin/注音 + Tone Colors), Word-by-Word Gloss, Tone Sandhi & Grammar
                result.sentenceAnalysis?.let { analysis ->
                    val chineseTokens = analysis.tokens.filter { !it.isPunctuation }
                    if (chineseTokens.size >= 2 || analysis.grammarTips.isNotEmpty() || analysis.toneSandhiNotes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        SentenceAnalysisSection(
                            analysis = analysis,
                            pronunciationMode = pronunciationMode,
                            onTokenClick = onLookupWord
                        )
                    }
                }

                // Dictionary Senses / Parts of Speech
                if (result.senses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    result.senses.forEach { sense ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = sense.partOfSpeech,
                            style = MaterialTheme.typography.labelMedium,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            color = CambridgeBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sense.meanings.forEach { meaning ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = meaning,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Contextual Bilingual Examples OR basic fallback examples
                val exp = result.explanation
                if (exp != null && exp.contextualExamples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "REAL-LIFE EXAMPLES • 情境例句",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CambridgeBlue,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exp.contextualExamples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = CambridgeBlue.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = ex.context,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CambridgeBlue,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onSpeakChinese(ex.chinese) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Listen example",
                                                tint = CambridgeBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = ex.chinese,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = ex.pinyin,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CambridgeBlue
                                    )
                                    Text(
                                        text = "EN: ${ex.english}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "VI: ${ex.vietnamese}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else if (result.examples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "EXAMPLES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.6.sp
                            )
                            result.examples.forEach { ex ->
                                Text(
                                    text = "• $ex",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }

                // Deep Usage, Etymology, Polyphone Alert, Synonyms/Antonyms, and Word Combinations (Hanzii-style)
                if (exp != null) {
                    if (exp.usageNote.isNotBlank() || exp.etymologyOrTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CambridgeBlue.copy(alpha = 0.07f),
                            border = BorderStroke(1.dp, CambridgeBlue.copy(alpha = 0.22f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "USAGE & CHARACTER INSIGHT • 用法說明",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CambridgeBlue,
                                    letterSpacing = 0.5.sp
                                )
                                if (exp.usageNote.isNotBlank()) {
                                    Text(
                                        text = exp.usageNote,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (exp.etymologyOrTip.isNotBlank()) {
                                    Text(
                                        text = "Memory Tip: ${exp.etymologyOrTip}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    exp.polyphoneNote?.takeIf { it.isNotBlank() }?.let { poly ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CambridgeYellow.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, CambridgeYellow)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text(
                                    text = "PRONUNCIATION SHIFT • 多音字",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CambridgeNavyDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = poly,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (exp.synonyms.isNotEmpty() || exp.antonyms.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            exp.synonyms.forEach { syn ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFE6F4EA),
                                    modifier = Modifier.clickable { onLookupWord(syn) }
                                ) {
                                    Text(
                                        text = "≈ $syn",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF137333),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            exp.antonyms.forEach { ant ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFCE8E6),
                                    modifier = Modifier.clickable { onLookupWord(ant) }
                                ) {
                                    Text(
                                        text = "≠ $ant",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFC5221F),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (exp.compounds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "WORD COMBINATIONS • 詞彙組合 (TAP TO LOOK UP)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CambridgeBlue,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            exp.compounds.forEach { comp ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onLookupWord(comp.word) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = comp.word,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Serif
                                            )
                                            Text(
                                                text = "/${comp.pinyin}/",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = comp.hanViet,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CambridgeBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = "${comp.meaningEn} • ${comp.meaningVi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (comp.shiftNote.isNotBlank()) {
                                            Text(
                                                text = comp.shiftNote,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CambridgeBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tappable Character Breakdown & Stroke Order links (Phase 3 integration)
                val hanziChars = remember(result.sourceText, result.translatedText) {
                    val text = if (result.sourceLang.isChinese) result.sourceText else result.translatedText
                    text.filter { ch -> ch.code in 0x4E00..0x9FFF }.toList().distinct().take(8)
                }
                if (hanziChars.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "STROKE ORDER & BREAKDOWN (TAP A CHARACTER)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CambridgeBlue,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        hanziChars.forEach { ch ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CambridgeYellow.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, CambridgeBlue.copy(alpha = 0.3f)),
                                modifier = Modifier.clickable { onOpenCharBreakdown(ch) }
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toneColorFor(tone: Int, defaultColor: Color): Color = when (tone) {
    1 -> Color(0xFFC62828) // Tone 1: Crimson Red
    2 -> Color(0xFF2E7D32) // Tone 2: Forest Green
    3 -> Color(0xFF1565C0) // Tone 3: Cobalt Blue
    4 -> Color(0xFF6A1B9A) // Tone 4: Deep Purple
    5 -> Color(0xFF616161) // Neutral: Slate Gray
    else -> defaultColor
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceAnalysisSection(
    analysis: SentenceAnalysis,
    pronunciationMode: PronunciationMode,
    onTokenClick: (String) -> Unit
) {
    var useToneColors by remember { mutableStateOf(true) }
    val defaultInk = MaterialTheme.colorScheme.onSurface

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Section header + Tone Colors toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SENTENCE BREAKDOWN • PHÂN TÍCH TỪNG TỪ",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = CambridgeBlue,
                letterSpacing = 0.5.sp
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (useToneColors) CambridgeBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { useToneColors = !useToneColors }
            ) {
                Text(
                    text = if (useToneColors) "Tone Colors: ON" else "Tone Colors: OFF",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (useToneColors) CambridgeBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Compact 4-tone legend for beginners
        if (useToneColors) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("T1 ¯", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = toneColorFor(1, defaultInk))
                Text("T2 ˊ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = toneColorFor(2, defaultInk))
                Text("T3 ˇ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = toneColorFor(3, defaultInk))
                Text("T4 ˋ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = toneColorFor(4, defaultInk))
                Text("• Tap any word", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Ruby Text Word-by-Word Tiles
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            analysis.tokens.forEach { tok ->
                if (tok.isPunctuation) {
                    Box(
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tok.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val inkColor = if (useToneColors) toneColorFor(tok.primaryTone, defaultInk) else defaultInk
                    val shortGloss = tok.meaningVi.ifBlank { tok.meaningEn }.ifBlank { tok.hanViet }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (useToneColors && tok.primaryTone in 1..4) {
                                inkColor.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier.clickable { onTokenClick(tok.text) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (pronunciationMode == PronunciationMode.BOTH || pronunciationMode == PronunciationMode.PINYIN) {
                                if (tok.pinyin.isNotBlank()) {
                                    Text(
                                        text = tok.pinyin,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = inkColor
                                    )
                                }
                            }
                            if (pronunciationMode == PronunciationMode.BOTH || pronunciationMode == PronunciationMode.ZHUYIN) {
                                if (tok.zhuyin.isNotBlank()) {
                                    Text(
                                        text = tok.zhuyin,
                                        fontSize = 10.sp,
                                        color = inkColor.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            Text(
                                text = tok.text,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = inkColor
                            )
                            if (shortGloss.isNotBlank()) {
                                Text(
                                    text = shortGloss,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tone Sandhi Alerts (Biến điệu)
        if (analysis.toneSandhiNotes.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CambridgeYellow.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, CambridgeYellow)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "TONE SANDHI • LƯU Ý BIẾN ĐIỆU",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CambridgeNavyDark
                    )
                    analysis.toneSandhiNotes.forEach { note ->
                        Column {
                            Text(
                                text = "${note.segment} — ${note.ruleTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = note.detailVi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Beginner Grammar Explanations
        if (analysis.grammarTips.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CambridgeBlue.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, CambridgeBlue.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "BEGINNER GRAMMAR • NGỮ PHÁP TRONG CÂU",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CambridgeBlue,
                        letterSpacing = 0.5.sp
                    )
                    analysis.grammarTips.forEachIndexed { idx, tip ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = CambridgeBlue.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = tip.pattern,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CambridgeBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = tip.titleVi,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = tip.explanationVi,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = tip.explanationEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeginnerPhrasesSection(onPhraseClick: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "BEGINNER PHRASES • CÂU GIAO TIẾP MẪU (TAP TO ANALYZE)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = CambridgeBlue,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            BeginnerPhrases.forEachIndexed { index, phrase ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPhraseClick(phrase.chinese) }
                        .padding(vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = phrase.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = CambridgeBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = phrase.chinese,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = phrase.glossVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioCircleButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CambridgeBlue.copy(alpha = 0.12f),
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen",
                tint = CambridgeBlue,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = CambridgeBlue
            )
        }
    }
}

@Composable
private fun StarterWordsSection(onWordClick: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "QUICK LOOKUP • 常用詞 (OFFLINE READY)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = CambridgeBlue,
                letterSpacing = 0.7.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            StarterWords.forEachIndexed { index, word ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onWordClick(word.hanzi) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = word.hanzi,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "/${word.pinyin}/",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${word.zhuyin}  •  ${word.hanViet}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CambridgeBlue
                        )
                    }
                    Text(
                        text = word.gloss,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentLookupsSection(
    history: List<TranslationResult>,
    onClick: (TranslationResult) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "RECENT LOOKUPS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            history.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClick(item) }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.sourceText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = item.translatedText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${item.sourceLang.code} → ${item.targetLang.code}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CambridgeBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun BookmarksSheetContent(
    bookmarks: List<TranslationResult>,
    onSelect: (TranslationResult) -> Unit,
    onRemove: (TranslationResult) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Saved Words (${bookmarks.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        if (bookmarks.isEmpty()) {
            Text(
                text = "Tap the bookmark icon on any dictionary entry to save it for offline review.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            bookmarks.forEach { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(item) },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.sourceText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                                item.hanViet?.let { hv ->
                                    Text(
                                        text = hv,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CambridgeBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                text = item.translatedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRemove(item) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove bookmark"
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun OfflinePacksSheetContent(
    dictionaryCount: Int,
    charInfoCount: Int,
    handwritingState: ModelState,
    packStates: Map<AppLanguage, PackDownloadState>,
    onRetryHandwriting: () -> Unit,
    onDownloadPack: (AppLanguage) -> Unit,
    onDownloadAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Offline Packs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "Download once on Wi-Fi to translate without internet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onDownloadAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CambridgeYellow,
                    contentColor = CambridgeNavyDark
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Download All", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        HorizontalDivider()

        // Built-in massive offline dictionary + MakeMeAHanzi + Unihan
        OfflinePackRow(
            title = "Full Offline Dictionary + Stroke Order",
            subtitle = "%,d entries • %,d stroke-order chars • Hán-Việt • 注音".format(dictionaryCount, charInfoCount),
            statusText = "Installed",
            isDownloaded = true,
            isLoading = false,
            onAction = {}
        )

        // Handwriting model
        OfflinePackRow(
            title = "Traditional Chinese Handwriting",
            subtitle = "ML Kit Digital Ink (zh-Hant-TW)",
            statusText = when (handwritingState) {
                is ModelState.Ready -> "Installed"
                is ModelState.Checking, is ModelState.Downloading -> "Downloading..."
                is ModelState.Error -> "Retry"
            },
            isDownloaded = handwritingState is ModelState.Ready,
            isLoading = handwritingState is ModelState.Checking || handwritingState is ModelState.Downloading,
            onAction = onRetryHandwriting
        )

        // ML Kit Translate language packs
        AppLanguage.entries.forEach { lang ->
            val st = packStates[lang] ?: PackDownloadState.NOT_DOWNLOADED
            OfflinePackRow(
                title = "Offline Translate: ${lang.nativeName}",
                subtitle = "${lang.displayName} on-device sentence pack (~30 MB)",
                statusText = when (st) {
                    PackDownloadState.DOWNLOADED -> "Installed"
                    PackDownloadState.DOWNLOADING -> "Downloading..."
                    PackDownloadState.ERROR -> "Retry"
                    PackDownloadState.NOT_DOWNLOADED -> "Download"
                },
                isDownloaded = st == PackDownloadState.DOWNLOADED,
                isLoading = st == PackDownloadState.DOWNLOADING,
                onAction = { onDownloadPack(lang) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun OfflinePackRow(
    title: String,
    subtitle: String,
    statusText: String,
    isDownloaded: Boolean,
    isLoading: Boolean,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            when {
                isDownloaded -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF137333),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF137333),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
                else -> {
                    FilledTonalButton(
                        onClick = onAction,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(statusText, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Preview(name = "Cambridge Light", showSystemUi = true, showBackground = true)
@Composable
fun TranslateScreenLightPreview() {
    val sampleResult = TranslationResult(
        sourceText = "喜歡",
        translatedText = "to like",
        sourceLang = AppLanguage.TRADITIONAL_CHINESE,
        targetLang = AppLanguage.ENGLISH,
        pinyin = "xǐ huān",
        zhuyin = "ㄒㄧˇ ㄏㄨㄢ",
        hanViet = "Hỷ Hoan",
        tocflBand = "A1",
        secondaryTranslation = "thích; yêu thích",
        secondaryLang = AppLanguage.VIETNAMESE,
        senses = listOf(DictionarySense("verb", listOf("to like", "to be fond of", "to enjoy"))),
        examples = listOf("我很喜歡學習繁體中文。"),
        isOfflineResult = true
    )
    ShuiJiaoTheme(darkTheme = false) {
        TranslateScreenContent(
            uiState = MainUiState(
                sourceLanguage = AppLanguage.TRADITIONAL_CHINESE,
                targetLanguage = AppLanguage.ENGLISH,
                inputText = "喜歡",
                translationResult = sampleResult,
                pronunciationMode = PronunciationMode.BOTH,
                isDrawingMode = false,
                handwritingModelState = ModelState.Ready
            )
        )
    }
}
