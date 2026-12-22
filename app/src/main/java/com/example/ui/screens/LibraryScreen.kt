package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtmosphereMode
import com.example.data.SoundscapeMode
import com.example.data.Story
import com.example.ui.components.DreamArtwork
import com.example.ui.components.DreamBackdropOptions
import com.example.ui.theme.AuroraMint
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
fun LibraryScreen(
    stories: List<Story>,
    characterCount: Int,
    panelCount: Int,
    activeSoundscape: SoundscapeMode,
    userName: String,
    userEmail: String,
    onStoryClick: (Story) -> Unit,
    onOpenAtmosphereSheet: () -> Unit,
    onCreateStory: (String, String, String, String, String, AtmosphereMode, Int) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filterIndex by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredStories = remember(stories, filterIndex) {
        when (filterIndex) {
            1 -> stories.filter { it.bookmarked }
            2 -> stories.filter { it.customStory }
            else -> stories
        }
    }
    val totalChaptersRead = remember(stories) { stories.sumOf { it.currentChapter.toInt() } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIBRARY",
                        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
                        color = PearlWhite
                    )
                    Text(
                        text = "Bookmarks, custom tales & profile",
                        style = MaterialTheme.typography.labelSmall,
                        color = LanternGold
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IrisViolet,
                        contentColor = ObsidianNight
                    ),
                    modifier = Modifier.height(48.dp).testTag("create_tale_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Tale", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // STATS GRID
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Chapters", "$totalChaptersRead", MoonlightCyan, Modifier.weight(1f))
                StatCard("Codex", "$characterCount", IrisViolet, Modifier.weight(1f))
                StatCard("Panels", "$panelCount", LanternGold, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // ATMOSPHERE / SOUNDSCAPE CARD
        item {
            Surface(
                onClick = onOpenAtmosphereSheet,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = IndigoSurface,
                border = BorderStroke(1.dp, MoonlightCyan.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(MoonlightCyan, IrisViolet))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ObsidianNight)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Atmosphere & Soundscape", style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                        Text(
                            text = "Now playing: ${activeSoundscape.label} · Customize sky & font size",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistLavender
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // FILTER TABS
        item {
            val filters = listOf("All Tales", "Bookmarked", "Custom")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEachIndexed { idx, label ->
                    val active = idx == filterIndex
                    Surface(
                        onClick = { filterIndex = idx },
                        shape = RoundedCornerShape(50),
                        color = if (active) IrisViolet.copy(alpha = 0.24f) else IndigoSurface,
                        border = BorderStroke(1.dp, if (active) IrisViolet else SlateViolet),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) IrisViolet else MistLavender
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (filteredStories.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = IndigoSurface,
                    border = BorderStroke(1.dp, SlateViolet),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = IrisViolet, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Your shelf awaits its first dream", style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Bookmark a tale or tap New Tale to begin.", style = MaterialTheme.typography.bodySmall, color = MistLavender)
                    }
                }
            }
        } else {
            items(filteredStories, key = { "lib_${it.id}" }) { story ->
                Surface(
                    onClick = { onStoryClick(story) },
                    shape = RoundedCornerShape(16.dp),
                    color = IndigoSurface,
                    border = BorderStroke(1.dp, SlateViolet),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DreamArtwork(
                            key = story.coverKey,
                            contentDescription = story.title,
                            modifier = Modifier
                                .size(width = 56.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = PearlWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${story.author} · ${story.genre}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { story.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape),
                                color = MoonlightCyan,
                                trackColor = ObsidianNight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${story.currentChapter}/${story.totalChapters} chapters · ${story.atmosphereMode.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraMint
                            )
                        }
                    }
                }
            }
        }

        // ACCOUNT CARD
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MidnightNavy,
                border = BorderStroke(1.dp, SlateViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = IrisViolet.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, IrisViolet),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = userName.firstOrNull()?.uppercase() ?: "D",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IrisViolet
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userName.ifBlank { "Dreamer" }, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MistLavender, maxLines = 1)
                        }
                        Icon(Icons.Rounded.CloudDone, contentDescription = "Cloud synced", tint = AuroraMint)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateViolet)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MistLavender, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out", color = MistLavender)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateTaleDialog(
            defaultAuthor = userName.ifBlank { "Dreamer" },
            onDismiss = { showCreateDialog = false },
            onCreate = { title, author, synopsis, genre, coverKey, atmosphere, chapters ->
                onCreateStory(title, author, synopsis, genre, coverKey, atmosphere, chapters)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = IndigoSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MistLavender)
        }
    }
}

@Composable
private fun CreateTaleDialog(
    defaultAuthor: String,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, AtmosphereMode, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf(defaultAuthor) }
    var synopsis by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Fantasy") }
    var coverKey by remember { mutableStateOf(DreamBackdropOptions.first().key) }
    var atmosphere by remember { mutableStateOf(AtmosphereMode.STARLIGHT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy,
        title = { Text("Craft New Tale", style = MaterialTheme.typography.headlineLarge, color = PearlWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_tale_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IrisViolet,
                        unfocusedBorderColor = SlateViolet,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = author,
                        onValueChange = { if (it.length <= 80) author = it },
                        label = { Text("Author") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IrisViolet,
                            unfocusedBorderColor = SlateViolet,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite
                        )
                    )
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { if (it.length <= 40) genre = it },
                        label = { Text("Genre") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IrisViolet,
                            unfocusedBorderColor = SlateViolet,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite
                        )
                    )
                }
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { if (it.length <= 1200) synopsis = it },
                    label = { Text("Synopsis") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IrisViolet,
                        unfocusedBorderColor = SlateViolet,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    )
                )
                Text("COVER ART", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DreamBackdropOptions.filter { it.drawableRes != null }) { opt ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { coverKey = opt.key }
                                .then(
                                    if (coverKey == opt.key) Modifier.background(IrisViolet).padding(2.dp)
                                    else Modifier
                                )
                        ) {
                            DreamArtwork(key = opt.key, contentDescription = opt.label, modifier = Modifier.clip(RoundedCornerShape(8.dp)))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onCreate(title, author.ifBlank { "Dreamer" }, synopsis, genre.ifBlank { "Fantasy" }, coverKey, atmosphere, 5) },
                modifier = Modifier.testTag("confirm_create_tale_button")
            ) {
                Text("Create", color = MoonlightCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MistLavender)
            }
        }
    )
}
