package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BubbleAnchor
import com.example.data.BubbleShape
import com.example.ui.theme.BubbleInk
import com.example.ui.theme.BubblePaper
import com.example.ui.theme.IrisViolet
import com.example.ui.theme.ObsidianNight

@Composable
fun ComicBubbleView(
    dialogue: String,
    speakerName: String,
    shape: BubbleShape,
    modifier: Modifier = Modifier,
    accentColor: Color = IrisViolet
) {
    if (shape == BubbleShape.NONE || dialogue.isBlank()) return

    when (shape) {
        BubbleShape.NARRATION -> {
            Surface(
                modifier = modifier.widthIn(max = 260.dp),
                shape = RoundedCornerShape(6.dp),
                color = ObsidianNight.copy(alpha = 0.88f),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.75f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (speakerName.isNotBlank()) {
                        Text(
                            text = speakerName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Text(
                        text = dialogue,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic,
                            lineHeight = 19.sp
                        ),
                        color = Color(0xFFF3F5FF)
                    )
                }
            }
        }
        BubbleShape.SHOUT -> {
            Surface(
                modifier = modifier.widthIn(max = 240.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF8E1),
                border = BorderStroke(2.2.dp, accentColor),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (speakerName.isNotBlank()) {
                        Text(
                            text = speakerName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                    }
                    Text(
                        text = dialogue.uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp
                        ),
                        color = BubbleInk,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        BubbleShape.WHISPER -> {
            Box(modifier = modifier.widthIn(max = 240.dp)) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = BubblePaper.copy(alpha = 0.9f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
                    )
                    drawRoundRect(
                        color = accentColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                        style = Stroke(
                            width = 3.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                }
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (speakerName.isNotBlank()) {
                        Text(
                            text = speakerName,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                    Text(
                        text = dialogue,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = BubbleInk
                    )
                }
            }
        }
        BubbleShape.THOUGHT -> {
            Column(
                modifier = modifier.widthIn(max = 240.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BubblePaper.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        if (speakerName.isNotBlank()) {
                            Text(
                                text = speakerName,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor
                            )
                        }
                        Text(
                            text = dialogue,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = BubbleInk
                        )
                    }
                }
                RowThoughtDots(accentColor)
            }
        }
        BubbleShape.SPEECH, BubbleShape.NONE -> {
            Column(
                modifier = modifier.widthIn(max = 250.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BubblePaper,
                    border = BorderStroke(1.5.dp, BubbleInk.copy(alpha = 0.16f)),
                    shadowElevation = 6.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)) {
                        if (speakerName.isNotBlank()) {
                            Text(
                                text = speakerName.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor
                            )
                        }
                        Text(
                            text = dialogue,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = BubbleInk
                        )
                    }
                }
                Canvas(modifier = Modifier.padding(start = 20.dp).height(10.dp)) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(18f, 0f)
                        lineTo(4f, size.height)
                        close()
                    }
                    drawPath(path, color = BubblePaper)
                }
            }
        }
    }
}

@Composable
private fun RowThoughtDots(accentColor: Color) {
    Canvas(modifier = Modifier.padding(start = 18.dp, top = 3.dp).height(14.dp)) {
        drawCircle(color = BubblePaper, radius = 6f, center = androidx.compose.ui.geometry.Offset(8f, 4f))
        drawCircle(color = accentColor.copy(alpha = 0.6f), radius = 6f, center = androidx.compose.ui.geometry.Offset(8f, 4f), style = Stroke(1.5f))
        drawCircle(color = BubblePaper, radius = 3.5f, center = androidx.compose.ui.geometry.Offset(18f, 11f))
    }
}

fun BubbleAnchor.toAlignment(): Alignment = when (this) {
    BubbleAnchor.TOP_LEFT -> Alignment.TopStart
    BubbleAnchor.TOP_RIGHT -> Alignment.TopEnd
    BubbleAnchor.CENTER -> Alignment.Center
    BubbleAnchor.BOTTOM_LEFT -> Alignment.BottomStart
    BubbleAnchor.BOTTOM_RIGHT -> Alignment.BottomEnd
}
