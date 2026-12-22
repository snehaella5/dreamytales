package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtmosphereMode
import com.example.data.DreamtaleCatalog
import com.example.data.SoundscapeMode
import com.example.data.Story
import com.example.data.StoryPanel
import com.example.ui.components.ComicBubbleView
import com.example.ui.components.DreamArtwork
import com.example.ui.components.DreamAtmosphereCanvas
import com.example.ui.components.SoundscapePill
import com.example.ui.components.parseHexColor
import com.example.ui.components.toAlignment
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.IrisViolet
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonlightCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SlateViolet
import kotlinx.coroutines.delay

@Composable
fun ReaderScreen(
    story: Story,
    initialChapter: Int,
    panels: List<StoryPanel>,
    activeSoundscape: SoundscapeMode,
    activeAtmosphere: AtmosphereMode,
    textScalePercent: Int,
    onOpenAtmosphereSheet: () -> Unit,
    onChapterChanged: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val chapters = remember(story.id, story.totalChapters, story.coverKey, story.title) {
        DreamtaleCatalog.chaptersFor(story)
    }
    var chapterIndex by remember(story.id, initialChapter) {
        mutableStateOf((initialChapter - 1).coerceIn(0, (chapters.size - 1).coerceAtLeast(0)))
    }
    val chapter = chapters[chapterIndex]
    var controlsVisible by remember { mutableStateOf(true) }
    var autoScroll by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val scale = textScalePercent.coerceIn(80, 140) / 100f
    val matchingPanels = remember(panels, story.id) { panels.filter { it.storyId == story.id } }

    LaunchedEffect(chapter.number) {
        onChapterChanged(chapter.number)
        scrollState.scrollTo(0)
    }

    LaunchedEffect(autoScroll) {
        while (autoScroll && scrollState.value < scrollState.maxValue) {
            scrollState.scrollTo((scrollState.value + 2).coerceAtMost(scrollState.maxValue))
            delay(32L)
        }
        if (autoScroll && scrollState.value >= scrollState.maxValue) {
            autoScroll = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { controlsVisible = !controlsVisible }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 120.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                DreamArtwork(
                    key = chapter.backdropKey,
                    contentDescription = chapter.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianNight.copy(alpha = 0.45f),
                                0.6f to Color.Transparent,
                                1f to ObsidianNight
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "${story.title.uppercase()} · CH ${chapter.number}/${chapters.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LanternGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = (28 * scale).coerceAtMost(38f).sp,
                            lineHeight = (34 * scale).coerceAtMost(44f).sp
                        ),
                        color = PearlWhite
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                chapter.paragraphs.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (16f * scale).sp,
                            lineHeight = (27f * scale).sp
                        ),
                        color = PearlWhite.copy(alpha = 0.92f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = IndigoSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, IrisViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = chapter.pullQuote,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontStyle = FontStyle.Italic,
                            fontSize = (19f * scale).sp,
                            lineHeight = (28f * scale).sp
                        ),
                        color = MoonlightCyan,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                if (chapterIndex == 0 && matchingPanels.isNotEmpty()) {
                    Text(
                        text = "STORYBOARD PANELS",
                        style = MaterialTheme.typography.labelSmall,
                        color = IrisViolet
                    )
                    matchingPanels.forEach { panel ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, parseHexColor(panel.moodColorHex).copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                DreamArtwork(
                                    key = panel.backdropKey,
                                    contentDescription = panel.caption,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ObsidianNight.copy(alpha = 0.25f))
                                )
                                ComicBubbleView(
                                    dialogue = panel.dialogue,
                                    speakerName = panel.speakerName,
                                    shape = panel.bubble,
                                    accentColor = parseHexColor(panel.moodColorHex),
                                    modifier = Modifier
                                        .align(panel.anchor.toAlignment())
                                        .padding(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (chapterIndex > 0) {
                        Button(
                            onClick = { chapterIndex-- },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SlateViolet,
                                contentColor = PearlWhite
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Previous")
                        }
                    }
                    if (chapterIndex < chapters.lastIndex) {
                        Button(
                            onClick = { chapterIndex++ },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("next_chapter_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IrisViolet,
                                contentColor = ObsidianNight
                            )
                        ) {
                            Text("Next Chapter")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(
                            onClick = onBack,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlightCyan,
                                contentColor = ObsidianNight
                            )
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Finish Tale")
                        }
                    }
                }
            }
        }

        // Full-screen atmospheric overlay above the reading canvas
        DreamAtmosphereCanvas(
            mode = activeAtmosphere,
            intensity = 0.62f,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = MidnightNavy.copy(alpha = 0.90f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PearlWhite)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = story.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = PearlWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "Chapter ${chapter.number} · ${activeAtmosphere.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightCyan
                        )
                    }
                    IconButton(onClick = onOpenAtmosphereSheet, modifier = Modifier.testTag("reader_atmosphere_button")) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Atmosphere and sound settings", tint = IrisViolet)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = MidnightNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, SlateViolet),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoundscapePill(
                        activeMode = activeSoundscape,
                        onClick = onOpenAtmosphereSheet
                    )
                    Surface(
                        onClick = { autoScroll = !autoScroll },
                        shape = RoundedCornerShape(50),
                        color = if (autoScroll) IrisViolet.copy(alpha = 0.22f) else IndigoSurface,
                        border = BorderStroke(1.dp, if (autoScroll) IrisViolet else SlateViolet),
                        modifier = Modifier.testTag("auto_scroll_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (autoScroll) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Auto-scroll dream mode",
                                tint = if (autoScroll) IrisViolet else MistLavender,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (autoScroll) "Drifting" else "Auto-Drift",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (autoScroll) IrisViolet else MistLavender
                            )
                        }
                    }
                }
            }
        }
    }
}
