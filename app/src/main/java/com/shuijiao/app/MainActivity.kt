package com.shuijiao.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shuijiao.app.audio.TextToSpeechHelper
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.ui.AppTab
import com.shuijiao.app.ui.MainViewModel
import com.shuijiao.app.ui.StudyScreen
import com.shuijiao.app.ui.TranslateScreen
import com.shuijiao.app.ui.WritePracticeScreen
import com.shuijiao.app.ui.theme.ShuiJiaoTheme

class MainActivity : ComponentActivity() {

    private lateinit var ttsHelper: TextToSpeechHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ttsHelper = TextToSpeechHelper(this)

        setContent {
            ShuiJiaoTheme {
                val mainViewModel: MainViewModel = viewModel()
                val uiState by mainViewModel.uiState.collectAsState()

                // Phase 5: Offline Camera OCR launcher
                val cameraLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.TakePicturePreview()
                ) { bitmap ->
                    if (bitmap != null) {
                        mainViewModel.processOcrBitmap(bitmap)
                    }
                }

                // Phase 5: Voice Search launcher
                val voiceLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val spoken = result.data
                            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            ?.firstOrNull()
                        if (!spoken.isNullOrBlank()) {
                            mainViewModel.onVoiceSearchResult(spoken)
                        }
                    }
                }

                val launchVoiceSearch: (AppLanguage) -> Unit = { lang ->
                    val localeTag = when (lang) {
                        AppLanguage.TRADITIONAL_CHINESE -> "zh-TW"
                        AppLanguage.ENGLISH -> "en-US"
                        AppLanguage.VIETNAMESE -> "vi-VN"
                    }
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak ${lang.nativeName}...")
                    }
                    try {
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                        mainViewModel.showTransientError("Voice search isn't available on this device/emulator")
                    }
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.DICTIONARY,
                                onClick = { mainViewModel.selectTab(AppTab.DICTIONARY) },
                                icon = { Icon(Icons.Default.MenuBook, contentDescription = "Dictionary") },
                                label = { Text("Dictionary") }
                            )
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.WRITE,
                                onClick = { mainViewModel.selectTab(AppTab.WRITE) },
                                icon = { Icon(Icons.Default.Brush, contentDescription = "Write") },
                                label = { Text("Write 筆順") }
                            )
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.STUDY,
                                onClick = { mainViewModel.selectTab(AppTab.STUDY) },
                                icon = { Icon(Icons.Default.School, contentDescription = "Study") },
                                label = { Text("Study 學習") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (uiState.activeTab) {
                            AppTab.DICTIONARY -> TranslateScreen(
                                viewModel = mainViewModel,
                                onSpeak = { text, lang -> ttsHelper.speak(text, lang, 1.0f) },
                                onSpeakSlow = { text, lang -> ttsHelper.speak(text, lang, 0.62f) },
                                onCameraOcr = {
                                    try {
                                        cameraLauncher.launch(null)
                                    } catch (_: Exception) {
                                        mainViewModel.showTransientError("Camera isn't available on this device")
                                    }
                                },
                                onVoiceSearch = launchVoiceSearch
                            )

                            AppTab.WRITE -> WritePracticeScreen(
                                selectedChar = uiState.selectedWriteChar,
                                guide = uiState.selectedStrokeGuide,
                                onSelectChar = mainViewModel::selectWriteChar,
                                onLookupWord = { word ->
                                    mainViewModel.selectTab(AppTab.DICTIONARY)
                                    mainViewModel.lookupWord(word)
                                },
                                onSpeak = { text, lang -> ttsHelper.speak(text, lang) }
                            )

                            AppTab.STUDY -> StudyScreen(
                                selectedBand = uiState.studyBand,
                                deck = uiState.studyDeck,
                                masteredCount = uiState.masteredCount,
                                totalReviews = uiState.totalReviews,
                                onSelectBand = mainViewModel::selectStudyBand,
                                onRecordReview = mainViewModel::recordStudyReview,
                                onSpeak = { text, lang -> ttsHelper.speak(text, lang) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}
