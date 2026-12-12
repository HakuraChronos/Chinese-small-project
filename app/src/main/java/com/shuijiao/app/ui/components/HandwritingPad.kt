package com.shuijiao.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shuijiao.app.handwriting.ModelState
import com.shuijiao.app.model.DrawnPoint
import com.shuijiao.app.model.DrawnStroke
import com.shuijiao.app.ui.theme.CambridgeBlue
import com.shuijiao.app.ui.theme.CambridgeNavy
import com.shuijiao.app.ui.theme.CambridgeYellow

/**
 * Cambridge-styled Traditional Chinese handwriting pad with a Mizige (米字格) practice grid
 * and prominent live character/word recommendation pills.
 */
@Composable
fun HandwritingPad(
    strokes: List<DrawnStroke>,
    candidates: List<String>,
    isRecognizing: Boolean,
    modelState: ModelState,
    onStrokeFinished: (DrawnStroke, Float, Float) -> Unit,
    onSelectCandidate: (String) -> Unit,
    onUndoStroke: () -> Unit,
    onClearCanvas: () -> Unit,
    onBackspace: () -> Unit,
    onRetryModelDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePoints = remember { mutableStateListOf<DrawnPoint>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val inkColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val accentGridColor = CambridgeBlue.copy(alpha = 0.25f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header row with title + compact engine status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "CHARACTER RECOMMENDATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.6.sp
                    )
                    if (isRecognizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.8.dp
                        )
                    }
                }

                EngineStatusBadge(
                    modelState = modelState,
                    onRetryModelDownload = onRetryModelDownload
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Prominent live recommendation strip (always visible even if offline model is downloading)
            RecommendationStrip(
                candidates = candidates,
                hasStrokes = strokes.isNotEmpty(),
                isRecognizing = isRecognizing,
                onSelectCandidate = onSelectCandidate
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Wide Mizige drawing canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            activePoints.clear()
                            activePoints.add(
                                DrawnPoint(
                                    x = down.position.x,
                                    y = down.position.y,
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (change.pressed) {
                                    val pos = change.position
                                    val last = activePoints.lastOrNull()
                                    if (last == null ||
                                        (pos.x - last.x) * (pos.x - last.x) +
                                        (pos.y - last.y) * (pos.y - last.y) >= 4f
                                    ) {
                                        activePoints.add(
                                            DrawnPoint(
                                                x = pos.x,
                                                y = pos.y,
                                                timestamp = System.currentTimeMillis()
                                            )
                                        )
                                    }
                                    change.consume()
                                }
                            } while (event.changes.any { it.pressed })

                            if (activePoints.isNotEmpty()) {
                                val finished = DrawnStroke(activePoints.toList())
                                activePoints.clear()
                                onStrokeFinished(
                                    finished,
                                    canvasSize.width.toFloat(),
                                    canvasSize.height.toFloat()
                                )
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

                    drawRect(color = gridColor, style = Stroke(width = 2f))
                    drawLine(
                        color = accentGridColor,
                        start = Offset(0f, h / 2f),
                        end = Offset(w, h / 2f),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = accentGridColor,
                        start = Offset(w / 2f, 0f),
                        end = Offset(w / 2f, h),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = gridColor.copy(alpha = 0.25f),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                        strokeWidth = 1.5f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = gridColor.copy(alpha = 0.25f),
                        start = Offset(w, 0f),
                        end = Offset(0f, h),
                        strokeWidth = 1.5f,
                        pathEffect = dashEffect
                    )

                    strokes.forEach { stroke ->
                        drawSmoothStroke(stroke.points, inkColor)
                    }
                    if (activePoints.isNotEmpty()) {
                        drawSmoothStroke(activePoints, inkColor)
                    }
                }

                if (strokes.isEmpty() && activePoints.isEmpty()) {
                    Text(
                        text = "Write 1 or 2 Traditional Chinese characters (e.g. 喜歡)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Controls bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onUndoStroke, enabled = strokes.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo stroke"
                        )
                    }
                    IconButton(onClick = onClearCanvas, enabled = strokes.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Clear canvas"
                        )
                    }
                }

                Text(
                    text = if (strokes.isEmpty()) "繁體手寫 • Tap a suggestion above" else "${strokes.size} strokes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(onClick = onBackspace) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace"
                    )
                }
            }
        }
    }
}

@Composable
private fun EngineStatusBadge(
    modelState: ModelState,
    onRetryModelDownload: () -> Unit
) {
    when (modelState) {
        is ModelState.Ready -> {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFE6F4EA)
            ) {
                Text(
                    text = "Offline Ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF137333),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        is ModelState.Checking, is ModelState.Downloading -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(11.dp),
                    strokeWidth = 1.6.dp
                )
                Text(
                    text = if (modelState is ModelState.Downloading) "Downloading offline..." else "Syncing...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        is ModelState.Error -> {
            TextButton(
                onClick = onRetryModelDownload,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.height(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text("Retry offline", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun RecommendationStrip(
    candidates: List<String>,
    hasStrokes: Boolean,
    isRecognizing: Boolean,
    onSelectCandidate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (candidates.isEmpty()) {
            Text(
                text = when {
                    isRecognizing -> "Recognizing strokes..."
                    hasStrokes -> "No match yet — keep drawing or check connection"
                    else -> "Draw below to see instant character recommendations"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                itemsIndexed(candidates) { index, candidate ->
                    if (index == 0) {
                        // Top match highlighted in Cambridge Yellow for rapid one-tap selection
                        FilledTonalButton(
                            onClick = { onSelectCandidate(candidate) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CambridgeYellow,
                                contentColor = CambridgeNavy
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = candidate,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectCandidate(candidate) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = candidate,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    points: List<DrawnPoint>,
    color: Color
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(
            color = color,
            radius = 5.5f,
            center = Offset(points[0].x, points[0].y)
        )
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) / 2f
            val midY = (prev.y + curr.y) / 2f
            quadraticTo(prev.x, prev.y, midX, midY)
        }
        val last = points.last()
        lineTo(last.x, last.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 10f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
