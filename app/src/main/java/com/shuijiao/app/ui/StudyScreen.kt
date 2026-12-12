package com.shuijiao.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DictionaryEntry
import com.shuijiao.app.ui.theme.CambridgeBlue
import com.shuijiao.app.ui.theme.CambridgeNavy
import com.shuijiao.app.ui.theme.CambridgeNavyDark
import com.shuijiao.app.ui.theme.CambridgeYellow

private val TocflBands = listOf("ALL" to "All TOCFL", "A1" to "TOCFL A1", "A2" to "TOCFL A2", "B1" to "TOCFL B1")

@Composable
fun StudyScreen(
    selectedBand: String,
    deck: List<DictionaryEntry>,
    masteredCount: Int,
    totalReviews: Int,
    onSelectBand: (String) -> Unit,
    onRecordReview: (String, Int) -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    var isQuizMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Cambridge Navy Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CambridgeNavy)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TOCFL Study & Quiz",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "閃卡複習 (SRS) • 測驗練習",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = CambridgeYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$masteredCount mastered • $totalReviews reviews",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // TOCFL Band filter strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TocflBands) { (code, label) ->
                    val active = selectedBand == code
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) CambridgeYellow else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.clickable { onSelectBand(code) }
                    ) {
                        Text(
                            text = label,
                            color = if (active) CambridgeNavyDark else Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(CambridgeYellow)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isQuizMode,
                    onClick = { isQuizMode = false },
                    label = { Text("Flashcards (${deck.size})") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isQuizMode,
                    onClick = { isQuizMode = true },
                    label = { Text("Multiple-Choice Quiz") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (deck.isEmpty()) {
                Text(
                    text = "No vocabulary entries found for this deck.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (!isQuizMode) {
                FlashcardStudySection(
                    deck = deck,
                    onRecordReview = onRecordReview,
                    onSpeak = onSpeak
                )
            } else {
                QuizStudySection(
                    deck = deck,
                    onRecordReview = onRecordReview,
                    onSpeak = onSpeak
                )
            }
        }
    }
}

@Composable
private fun FlashcardStudySection(
    deck: List<DictionaryEntry>,
    onRecordReview: (String, Int) -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    var cardIndex by remember(deck) { mutableIntStateOf(0) }
    var isFlipped by remember(deck, cardIndex) { mutableStateOf(false) }
    var showPhoneticHint by remember { mutableStateOf(true) }

    val entry = deck[cardIndex % deck.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Card ${(cardIndex % deck.size) + 1} of ${deck.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { showPhoneticHint = !showPhoneticHint }
            ) {
                Text(
                    text = if (showPhoneticHint) "Hide Pinyin/注音" else "Show Pinyin/注音",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Cambridge-styled Flashcard
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isFlipped = !isFlipped },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            shadowElevation = 3.dp
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(if (isFlipped) CambridgeYellow else CambridgeBlue)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CambridgeYellow
                        ) {
                            Text(
                                text = "TOCFL ${entry.tocflBand}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CambridgeNavyDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        IconButton(onClick = { onSpeak(entry.traditional, AppLanguage.TRADITIONAL_CHINESE) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen",
                                tint = CambridgeBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = entry.traditional,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )

                    if (showPhoneticHint || isFlipped) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "/${entry.pinyin}/  •  ${entry.zhuyin}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CambridgeBlue,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (!isFlipped) {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "Tap card to reveal meaning & Hán-Việt",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CambridgeBlue.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Hán-Việt: ${entry.hanViet}  •  ${entry.pos}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CambridgeBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = entry.english,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tiếng Việt: ${entry.vietnamese}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (entry.example.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = entry.example,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // SRS Rating Buttons
        if (isFlipped) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onRecordReview(entry.traditional, 0)
                        cardIndex = (cardIndex + 1) % deck.size
                        isFlipped = false
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Again", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        onRecordReview(entry.traditional, 1)
                        cardIndex = (cardIndex + 1) % deck.size
                        isFlipped = false
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CambridgeBlue)
                ) {
                    Text("Good", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        onRecordReview(entry.traditional, 2)
                        cardIndex = (cardIndex + 1) % deck.size
                        isFlipped = false
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CambridgeYellow,
                        contentColor = CambridgeNavyDark
                    )
                ) {
                    Text("Easy", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuizStudySection(
    deck: List<DictionaryEntry>,
    onRecordReview: (String, Int) -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    var questionSeed by remember(deck) { mutableIntStateOf(0) }
    var selectedAnswer by remember(deck, questionSeed) { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }

    val target = deck[questionSeed % deck.size]
    val options = remember(deck, questionSeed) {
        val distractors = deck.filter { it.traditional != target.traditional }
            .shuffled()
            .take(3)
        (distractors + target).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Question ${questionSeed + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Streak: $streak",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CambridgeBlue
            )
        }

        // Prompt Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "What does this Traditional Chinese word mean?",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = target.traditional,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    IconButton(onClick = { onSpeak(target.traditional, AppLanguage.TRADITIONAL_CHINESE) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen",
                            tint = CambridgeBlue
                        )
                    }
                }
                Text(
                    text = "/${target.pinyin}/ • ${target.zhuyin}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CambridgeBlue
                )
            }
        }

        // 4 Options
        options.forEach { opt ->
            val isCorrect = opt.traditional == target.traditional
            val isChosen = selectedAnswer == opt.traditional
            val bgColor = when {
                selectedAnswer == null -> MaterialTheme.colorScheme.surface
                isCorrect -> Color(0xFFE6F4EA)
                isChosen -> Color(0xFFFCE8E6)
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                selectedAnswer == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                isCorrect -> Color(0xFF137333)
                isChosen -> Color(0xFFC5221F)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = selectedAnswer == null) {
                        selectedAnswer = opt.traditional
                        if (isCorrect) {
                            streak++
                            onRecordReview(target.traditional, 1)
                        } else {
                            streak = 0
                            onRecordReview(target.traditional, 0)
                        }
                    },
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = opt.english.substringBefore(';'),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "${opt.vietnamese.substringBefore(';')} • ${opt.hanViet}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedAnswer != null && (isCorrect || isChosen)) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isCorrect) Color(0xFF137333) else Color(0xFFC5221F)
                        )
                    }
                }
            }
        }

        if (selectedAnswer != null) {
            Button(
                onClick = { questionSeed++ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CambridgeYellow,
                    contentColor = CambridgeNavyDark
                )
            ) {
                Text("Next Question", fontWeight = FontWeight.Bold)
            }
        }
    }
}
