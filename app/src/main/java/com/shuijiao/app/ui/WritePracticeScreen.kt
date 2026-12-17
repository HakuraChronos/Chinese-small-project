package com.shuijiao.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuijiao.app.data.WordKnowledgeRepository
import com.shuijiao.app.model.AppLanguage
import com.shuijiao.app.model.DrawnPoint
import com.shuijiao.app.ui.theme.CambridgeBlue
import com.shuijiao.app.ui.theme.CambridgeNavy
import com.shuijiao.app.ui.theme.CambridgeNavyDark
import com.shuijiao.app.ui.theme.CambridgeYellow
import com.shuijiao.app.writing.CharacterStrokeGuide
import com.shuijiao.app.writing.CharacterStrokeRepository
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WritePracticeScreen(
    selectedChar: Char,
    guide: CharacterStrokeGuide,
    onSelectChar: (Char) -> Unit,
    onLookupWord: (String) -> Unit = {},
    onSpeak: (String, AppLanguage) -> Unit
) {
    var isTraceMode by remember { mutableStateOf(false) }

    // Animation state (Watch mode) — keyed on both selectedChar and guide.character to prevent index race
    var animStrokeIndex by remember(selectedChar, guide.character) { mutableIntStateOf(0) }
    var isPlaying by remember(selectedChar, guide.character) { mutableStateOf(true) }
    val strokeProgress = remember(selectedChar, guide.character) { Animatable(0f) }

    // Tracing state (Practice mode)
    var traceStep by remember(selectedChar, guide.character, isTraceMode) { mutableIntStateOf(0) }
    var traceFeedback by remember(selectedChar, guide.character, isTraceMode) { mutableStateOf("Start at the blue dot and follow the highlighted stroke") }
    val activePoints = remember(selectedChar, guide.character, isTraceMode) { mutableStateListOf<DrawnPoint>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // Run smooth stroke-by-stroke animation in Watch mode
    LaunchedEffect(selectedChar, guide.character, isTraceMode, isPlaying, animStrokeIndex) {
        if (!isTraceMode && isPlaying && guide.strokes.isNotEmpty()) {
            val safeIdx = animStrokeIndex.coerceIn(0, guide.strokes.lastIndex)
            if (safeIdx != animStrokeIndex) {
                animStrokeIndex = safeIdx
                return@LaunchedEffect
            }
            strokeProgress.snapTo(0f)
            strokeProgress.animateTo(1f, animationSpec = tween(durationMillis = 650))
            delay(250)
            if (safeIdx < guide.strokes.lastIndex) {
                animStrokeIndex = safeIdx + 1
            } else {
                delay(700)
                animStrokeIndex = 0
            }
        }
    }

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
                        text = "Stroke Order & Breakdown",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "筆順動畫 • 部件拆解 • 描紅練習",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }
            }

            // Character selector chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CharacterStrokeRepository.guidedCharacters) { item ->
                    val isSelected = item.character == selectedChar
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) CambridgeYellow else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.clickable {
                            onSelectChar(item.character)
                            animStrokeIndex = 0
                            isPlaying = true
                        }
                    ) {
                        Text(
                            text = item.character.toString(),
                            color = if (isSelected) CambridgeNavyDark else Color.White,
                            fontSize = 20.sp,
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
            // Character Breakdown Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = guide.character.toString(),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Column {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (guide.pinyin.isNotBlank()) {
                                        Text("/${guide.pinyin}/", fontWeight = FontWeight.SemiBold)
                                    }
                                    if (guide.zhuyin.isNotBlank()) {
                                        Text(guide.zhuyin, color = CambridgeBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    text = "Hán-Việt: ${guide.hanViet}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CambridgeBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${guide.meaningEn} • ${guide.meaningVi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = { onSpeak(guide.character.toString(), AppLanguage.TRADITIONAL_CHINESE) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Pronounce character",
                                tint = CambridgeBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetaBadge("Radical: ${guide.radical} (${guide.radicalMeaning})")
                        if (guide.strokeCount > 0) {
                            MetaBadge("${guide.strokeCount} strokes")
                        }
                        guide.components.forEach { comp ->
                            MetaBadge(comp)
                        }
                    }
                }
            }

            // Mode switcher (Watch Animation vs Trace Practice)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isTraceMode,
                    onClick = {
                        isTraceMode = false
                        animStrokeIndex = 0
                        isPlaying = true
                    },
                    label = { Text("Watch Stroke Order (看筆順)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isTraceMode,
                    onClick = {
                        isTraceMode = true
                        traceStep = 0
                        traceFeedback = "Start at the blue dot and follow the highlighted stroke"
                    },
                    label = { Text("Trace Practice (描紅)") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Mizige Stroke Canvas Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val isCompleted = isTraceMode && guide.strokes.isNotEmpty() && traceStep >= guide.strokes.size

                    if (isTraceMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF137333),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = if (isCompleted) {
                                    "Completed ${guide.character}! Great stroke order!"
                                } else {
                                    "Stroke ${(traceStep + 1).coerceAtMost(guide.strokeCount.coerceAtLeast(1))}/${guide.strokeCount.coerceAtLeast(1)} • $traceFeedback"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCompleted) Color(0xFF137333) else CambridgeBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val inkColor = MaterialTheme.colorScheme.onSurface
                    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    val ghostColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)

                    Box(
                        modifier = Modifier
                            .size(270.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(isTraceMode, selectedChar, traceStep) {
                                if (!isTraceMode) return@pointerInput
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    activePoints.clear()
                                    activePoints.add(DrawnPoint(down.position.x, down.position.y, System.currentTimeMillis()))
                                    do {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull() ?: break
                                        if (change.pressed) {
                                            activePoints.add(DrawnPoint(change.position.x, change.position.y, System.currentTimeMillis()))
                                            change.consume()
                                        }
                                    } while (event.changes.any { it.pressed })

                                    if (activePoints.isNotEmpty() && traceStep < guide.strokes.size) {
                                        val matched = CharacterStrokeRepository.evaluateStroke(
                                            drawnPoints = activePoints.toList(),
                                            expectedStroke = guide.strokes[traceStep],
                                            canvasWidth = canvasSize.width.toFloat(),
                                            canvasHeight = canvasSize.height.toFloat()
                                        )
                                        if (matched) {
                                            traceStep++
                                            traceFeedback = "Nice! Keep going"
                                        } else {
                                            traceFeedback = "Try starting near the blue dot"
                                        }
                                    }
                                    activePoints.clear()
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawMizigeGrid(gridColor, CambridgeBlue.copy(alpha = 0.25f))

                            if (guide.strokes.isNotEmpty()) {
                                // 1. Faint ghost of all strokes
                                guide.strokes.forEach { stroke ->
                                    drawNormalizedStroke(stroke, ghostColor, 18f, 1f)
                                }

                                if (!isTraceMode) {
                                    // Watch mode: completed strokes in dark ink + current animated stroke in Cambridge Blue
                                    val safeIdx = animStrokeIndex.coerceIn(0, guide.strokes.lastIndex)
                                    for (i in 0 until safeIdx) {
                                        drawNormalizedStroke(guide.strokes[i], inkColor, 18f, 1f)
                                    }
                                    val current = guide.strokes[safeIdx]
                                    drawNormalizedStroke(current, CambridgeBlue, 20f, strokeProgress.value)
                                    val startPt = current.first()
                                    drawCircle(
                                        color = CambridgeYellow,
                                        radius = 10f,
                                        center = Offset(startPt.first * size.width, startPt.second * size.height)
                                    )
                                } else {
                                    // Trace mode: completed strokes in green-navy ink + next expected stroke highlighted
                                    for (i in 0 until traceStep.coerceAtMost(guide.strokes.size)) {
                                        drawNormalizedStroke(guide.strokes[i], Color(0xFF137333), 18f, 1f)
                                    }
                                    if (traceStep < guide.strokes.size) {
                                        val next = guide.strokes[traceStep]
                                        drawNormalizedStroke(next, CambridgeBlue.copy(alpha = 0.45f), 20f, 1f)
                                        val startPt = next.first()
                                        drawCircle(
                                            color = CambridgeBlue,
                                            radius = 12f,
                                            center = Offset(startPt.first * size.width, startPt.second * size.height)
                                        )
                                    }
                                    // User's active ink
                                    if (activePoints.size > 1) {
                                        val path = Path().apply {
                                            moveTo(activePoints[0].x, activePoints[0].y)
                                            for (i in 1 until activePoints.size) {
                                                lineTo(activePoints[i].x, activePoints[i].y)
                                            }
                                        }
                                        drawPath(
                                            path = path,
                                            color = inkColor,
                                            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action buttons below canvas
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isTraceMode) {
                            Button(
                                onClick = {
                                    animStrokeIndex = 0
                                    isPlaying = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CambridgeNavy,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Replay")
                            }
                            OutlinedButton(
                                onClick = {
                                    isPlaying = false
                                    if (guide.strokes.isNotEmpty()) {
                                        animStrokeIndex = (animStrokeIndex + 1) % guide.strokes.size
                                    }
                                }
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Step")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    traceStep = 0
                                    traceFeedback = "Start at the blue dot and follow the highlighted stroke"
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                            Button(
                                onClick = {
                                    val list = CharacterStrokeRepository.guidedCharacters
                                    val idx = list.indexOfFirst { it.character == selectedChar }
                                    val next = list[(idx + 1) % list.size]
                                    onSelectChar(next.character)
                                    traceStep = 0
                                    traceFeedback = "Start at the blue dot and follow the highlighted stroke"
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CambridgeYellow,
                                    contentColor = CambridgeNavyDark
                                )
                            ) {
                                Text("Next Character", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Deep Character Explanation & Word Combinations (Hanzii-style)
            val charExplanation = remember(selectedChar) {
                WordKnowledgeRepository.getCurated(selectedChar.toString())
            }
            if (charExplanation != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CHARACTER USAGE & COMBINATIONS • 字義與組詞",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CambridgeBlue,
                            letterSpacing = 0.5.sp
                        )
                        if (charExplanation.usageNote.isNotBlank()) {
                            Text(
                                text = charExplanation.usageNote,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (charExplanation.etymologyOrTip.isNotBlank()) {
                            Text(
                                text = "Etymology: ${charExplanation.etymologyOrTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        charExplanation.polyphoneNote?.let { poly ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CambridgeYellow.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = poly,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        if (charExplanation.compounds.isNotEmpty()) {
                            charExplanation.compounds.forEach { comp ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onLookupWord(comp.word) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = comp.word,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Serif
                                            )
                                            Text(
                                                text = "/${comp.pinyin}/ • ${comp.hanViet}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CambridgeBlue
                                            )
                                        }
                                        Text(
                                            text = "${comp.meaningEn} • ${comp.meaningVi}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (comp.shiftNote.isNotBlank()) {
                                            Text(
                                                text = comp.shiftNote,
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
            }
        }
    }
}

@Composable
private fun MetaBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.drawMizigeGrid(gridColor: Color, accentColor: Color) {
    val w = size.width
    val h = size.height
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
    drawRect(color = gridColor, style = Stroke(width = 2f))
    drawLine(accentColor, Offset(0f, h / 2f), Offset(w, h / 2f), 2f, pathEffect = dash)
    drawLine(accentColor, Offset(w / 2f, 0f), Offset(w / 2f, h), 2f, pathEffect = dash)
    drawLine(gridColor.copy(alpha = 0.28f), Offset(0f, 0f), Offset(w, h), 1.5f, pathEffect = dash)
    drawLine(gridColor.copy(alpha = 0.28f), Offset(w, 0f), Offset(0f, h), 1.5f, pathEffect = dash)
}

private fun DrawScope.drawNormalizedStroke(
    points: List<Pair<Float, Float>>,
    color: Color,
    strokeWidth: Float,
    progress: Float
) {
    if (points.size < 2 || progress <= 0f) return
    val totalSegments = points.size - 1
    val scaled = (progress.coerceIn(0f, 1f)) * totalSegments
    val fullSegments = scaled.toInt().coerceAtMost(totalSegments)
    val partial = scaled - fullSegments

    val path = Path().apply {
        moveTo(points[0].first * size.width, points[0].second * size.height)
        for (i in 1..fullSegments) {
            lineTo(points[i].first * size.width, points[i].second * size.height)
        }
        if (fullSegments < totalSegments && partial > 0f) {
            val p0 = points[fullSegments]
            val p1 = points[fullSegments + 1]
            val x = (p0.first + (p1.first - p0.first) * partial) * size.width
            val y = (p0.second + (p1.second - p0.second) * partial) * size.height
            lineTo(x, y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
