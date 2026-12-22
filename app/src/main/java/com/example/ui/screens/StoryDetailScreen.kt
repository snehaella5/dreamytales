package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.DreamtaleCatalog
import com.example.data.Story
import com.example.ui.components.DreamArtwork
import com.example.ui.components.DreamAtmosphereCanvas
import com.example.ui.theme.BlossomRose
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.IrisViolet
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonlightCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SlateViolet

@Composable
fun StoryDetailScreen(
    story: Story,
    onBack: () -> Unit,
    onReadChapter: (Int) -> Unit,
    onOpenInStudio: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleLike: () -> Unit,
    onSaveNote: (String) -> Unit,
    onDeleteCustomStory: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var noteDraft by remember(story.id, story.readerNote) { mutableStateOf(story.readerNote) }
    val chapters = remember(story.id, story.totalChapters, story.coverKey, story.title) {
        DreamtaleCatalog.chaptersFor(story)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                DreamArtwork(
                    key = story.coverKey,
                    contentDescription = story.title,
                    modifier = Modifier.fillMaxSize()
                )
                DreamAtmosphereCanvas(mode = story.atmosphereMode, intensity = 0.65f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianNight.copy(alpha = 0.55f),
                                0.5f to ObsidianNight.copy(alpha = 0.30f),
                                1f to ObsidianNight
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianNight.copy(alpha = 0.65f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PearlWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row {
                        IconButton(onClick = onToggleLike, modifier = Modifier.testTag("detail_like_button")) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianNight.copy(alpha = 0.65f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (story.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Like story",
                                        tint = if (story.liked) BlossomRose else PearlWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("detail_bookmark_button")) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianNight.copy(alpha = 0.65f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (story.bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark story",
                                        tint = if (story.bookmarked) LanternGold else PearlWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IrisViolet.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, IrisViolet.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = story.genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = PearlWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MoonlightCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MoonlightCyan.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = story.atmosphereMode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = PearlWhite
                    )
                    Text(
                        text = "by ${story.author} · ${story.currentChapter}/${story.totalChapters} chapters read",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onReadChapter(story.currentChapter.toInt().coerceAtLeast(1)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("detail_read_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IrisViolet,
                        contentColor = ObsidianNight
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (story.currentChapter > 0L) "Resume Ch. ${story.currentChapter}" else "Start Reading",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onOpenInStudio,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("detail_studio_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MoonlightCyan.copy(alpha = 0.65f))
                ) {
                    Icon(Icons.Rounded.Brush, contentDescription = "Open in Studio", tint = MoonlightCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Studio", color = MoonlightCyan, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            val tabs = listOf("Episodes", "Lore & Info", "Notes")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianNight,
                contentColor = IrisViolet,
                indicator = { positions ->
                    if (selectedTab < positions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = IrisViolet
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == idx) PearlWhite else MistLavender
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        when (selectedTab) {
            0 -> {
                items(chapters, key = { it.number }) { chapter ->
                    val completed = chapter.number <= story.currentChapter.toInt()
                    Surface(
                        onClick = { onReadChapter(chapter.number) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = IndigoSurface,
                        border = BorderStroke(1.dp, if (completed) MoonlightCyan.copy(alpha = 0.35f) else SlateViolet)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightNavy,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = String.format("%02d", chapter.number),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (completed) MoonlightCyan else IrisViolet
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PearlWhite
                                )
                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistLavender
                                )
                            }
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Read",
                                    tint = MoonlightCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = IndigoSurface,
                            border = BorderStroke(1.dp, SlateViolet),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "SYNOPSIS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IrisViolet
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = story.synopsis.ifBlank { "A dreamy tale awaiting its opening verse." },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PearlWhite
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = IndigoSurface,
                            border = BorderStroke(1.dp, SlateViolet),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("STORY DETAILS", style = MaterialTheme.typography.labelSmall, color = MoonlightCyan)
                                DetailStatRow("Genre", story.genre)
                                DetailStatRow("Default Sky", story.atmosphereMode.label)
                                DetailStatRow("Chapters", "${story.totalChapters}")
                                DetailStatRow("Edition", if (story.customStory) "Original User Tale" else "Curated Anthology")
                            }
                        }
                        if (story.customStory) {
                            OutlinedButton(
                                onClick = onDeleteCustomStory,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Delete Custom Tale", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            2 -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Save favorite quotes, theories, or scene ideas directly to this tale.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MistLavender
                        )
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { if (it.length <= 1000) noteDraft = it },
                            placeholder = { Text("Write a reflection or dream note...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("story_note_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IrisViolet,
                                unfocusedBorderColor = SlateViolet,
                                focusedContainerColor = IndigoSurface,
                                unfocusedContainerColor = IndigoSurface,
                                focusedTextColor = PearlWhite,
                                unfocusedTextColor = PearlWhite
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Button(
                            onClick = { onSaveNote(noteDraft) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_story_note_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlightCyan,
                                contentColor = ObsidianNight
                            )
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Note", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MistLavender)
        Text(value, style = MaterialTheme.typography.labelMedium, color = PearlWhite)
    }
}
