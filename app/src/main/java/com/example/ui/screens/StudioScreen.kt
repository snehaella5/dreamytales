package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtmosphereMode
import com.example.data.BubbleAnchor
import com.example.data.BubbleShape
import com.example.data.CharacterProfile
import com.example.data.PanelLayoutType
import com.example.data.Story
import com.example.data.StoryPanel
import com.example.ui.components.ComicBubbleView
import com.example.ui.components.DreamArtwork
import com.example.ui.components.DreamAtmosphereCanvas
import com.example.ui.components.DreamBackdropOptions
import com.example.ui.components.parseHexColor
import com.example.ui.components.toAlignment
import com.example.ui.theme.AuroraMint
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

private val MoodNodeColors = listOf("#A78BFA", "#5CE1E6", "#F5B971", "#F48FB1", "#6EE7B7")

@Composable
fun StudioScreen(
    panels: List<StoryPanel>,
    stories: List<Story>,
    characters: List<CharacterProfile>,
    preferredStoryId: String?,
    onSavePanel: (StoryPanel, Boolean) -> Unit,
    onDeletePanel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var previewMode by remember { mutableStateOf(false) }
    var selectedPanelId by remember { mutableStateOf(panels.firstOrNull()?.id ?: "") }
    val activeStoryId = preferredStoryId ?: stories.firstOrNull()?.id ?: "story_lanterns"

    LaunchedEffect(panels) {
        if (panels.isNotEmpty() && panels.none { it.id == selectedPanelId }) {
            selectedPanelId = panels.first().id
        }
    }

    val activePanel = remember(panels, selectedPanelId) {
        panels.firstOrNull { it.id == selectedPanelId } ?: panels.firstOrNull()
    }

    if (previewMode) {
        WebtoonPreviewScaffold(
            panels = panels,
            onExitPreview = { previewMode = false },
            onShare = {
                val script = panels.mapIndexed { idx, p ->
                    "Panel ${idx + 1} (${p.layout.label} · ${p.atmosphereMode.label}): ${p.speakerName}: \"${p.dialogue}\""
                }.joinToString("\n")
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Dreamtale Storyboard")
                    putExtra(Intent.EXTRA_TEXT, "My Dreamtale Panel Strip:\n\n$script")
                }
                context.startActivity(Intent.createChooser(intent, "Share Dreamtale Strip"))
            },
            modifier = modifier
        )
        return
    }

    var layoutType by remember(activePanel?.id) { mutableStateOf(activePanel?.layout ?: PanelLayoutType.FULL) }
    var backdropKey by remember(activePanel?.id) { mutableStateOf(activePanel?.backdropKey ?: "hero_lantern_city") }
    var atmosphere by remember(activePanel?.id) { mutableStateOf(activePanel?.atmosphereMode ?: AtmosphereMode.FIREFLIES) }
    var bubbleShape by remember(activePanel?.id) { mutableStateOf(activePanel?.bubble ?: BubbleShape.SPEECH) }
    var bubbleAnchor by remember(activePanel?.id) { mutableStateOf(activePanel?.anchor ?: BubbleAnchor.TOP_LEFT) }
    var dialogue by remember(activePanel?.id) { mutableStateOf(activePanel?.dialogue ?: "The lanterns remember every wish.") }
    var speakerName by remember(activePanel?.id) { mutableStateOf(activePanel?.speakerName ?: "Jenna") }
    var moodColorHex by remember(activePanel?.id) { mutableStateOf(activePanel?.moodColorHex ?: "#A78BFA") }
    var caption by remember(activePanel?.id) { mutableStateOf(activePanel?.caption ?: "Scene I") }

    val moodColor = parseHexColor(moodColorHex, IrisViolet)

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
                        text = "PANEL STUDIO",
                        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
                        color = PearlWhite
                    )
                    Text(
                        text = "${panels.size} timeline beats · Live comic canvas",
                        style = MaterialTheme.typography.labelSmall,
                        color = IrisViolet
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { previewMode = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MoonlightCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MoonlightCyan.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("studio_preview_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = "Preview strip", tint = MoonlightCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview", style = MaterialTheme.typography.labelLarge, color = MoonlightCyan)
                        }
                    }
                }
            }
        }

        // GLOWING TIMELINE NODE STRIP
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(panels, key = { it.id }) { panel ->
                    val selected = panel.id == activePanel?.id
                    val nodeColor = parseHexColor(panel.moodColorHex, IrisViolet)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedPanelId = panel.id }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) nodeColor else SlateViolet,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            DreamArtwork(key = panel.backdropKey, contentDescription = panel.caption)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianNight.copy(alpha = if (selected) 0.12f else 0.45f))
                            )
                            Text(
                                text = "${panel.orderIndex + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PearlWhite,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .size(if (selected) 10.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (selected) nodeColor else SlateViolet)
                        )
                    }
                }
                item {
                    Surface(
                        onClick = {
                            val newPanel = StoryPanel(
                                storyId = activeStoryId,
                                orderIndex = panels.size.toLong(),
                                layoutType = PanelLayoutType.FULL.name,
                                backdropKey = DreamBackdropOptions[panels.size % DreamBackdropOptions.size].key,
                                atmosphere = AtmosphereMode.STARLIGHT.name,
                                bubbleShape = BubbleShape.SPEECH.name,
                                bubbleAnchor = BubbleAnchor.TOP_LEFT.name,
                                dialogue = "A new star drifts above the city.",
                                speakerName = characters.firstOrNull()?.name ?: "Narrator",
                                moodColorHex = MoodNodeColors[panels.size % MoodNodeColors.size],
                                caption = "Scene ${panels.size + 1}"
                            )
                            onSavePanel(newPanel, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = IndigoSurface,
                        border = BorderStroke(1.dp, IrisViolet.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .size(width = 56.dp, height = 50.dp)
                            .testTag("add_panel_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add panel", tint = IrisViolet)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // LIVE INTERACTIVE COMIC CANVAS
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(290.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.8.dp, moodColor.copy(alpha = 0.78f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PanelLayoutRenderer(
                        layout = layoutType,
                        backdropKey = backdropKey,
                        atmosphere = atmosphere,
                        borderColor = moodColor
                    )
                    ComicBubbleView(
                        dialogue = dialogue,
                        speakerName = speakerName,
                        shape = bubbleShape,
                        accentColor = moodColor,
                        modifier = Modifier
                            .align(bubbleAnchor.toAlignment())
                            .padding(16.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianNight.copy(alpha = 0.75f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = caption.ifBlank { layoutType.label },
                            style = MaterialTheme.typography.labelSmall,
                            color = moodColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // DIALOGUE & CAST EDITOR
        item {
            StudioSectionCard(title = "DIALOGUE & SPEAKER", accent = moodColor) {
                OutlinedTextField(
                    value = dialogue,
                    onValueChange = { if (it.length <= 400) dialogue = it },
                    label = { Text("Bubble Dialogue") },
                    modifier = Modifier.fillMaxWidth().testTag("panel_dialogue_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = moodColor,
                        unfocusedBorderColor = SlateViolet,
                        focusedContainerColor = ObsidianNight,
                        unfocusedContainerColor = ObsidianNight,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("TAG SPEAKER", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(6.dp))
                val cast = listOf("Narrator") + characters.map { it.name }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cast.distinct()) { member ->
                        val active = speakerName.equals(member, ignoreCase = true)
                        Surface(
                            onClick = { speakerName = member },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) moodColor.copy(alpha = 0.22f) else ObsidianNight,
                            border = BorderStroke(1.dp, if (active) moodColor else SlateViolet)
                        ) {
                            Text(
                                text = member,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) moodColor else MistLavender,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 240) caption = it },
                    label = { Text("Scene Caption") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = moodColor,
                        unfocusedBorderColor = SlateViolet,
                        focusedContainerColor = ObsidianNight,
                        unfocusedContainerColor = ObsidianNight,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // LAYOUT & BUBBLE SHAPE PICKERS
        item {
            StudioSectionCard(title = "PANEL LAYOUT & BUBBLE", accent = MoonlightCyan) {
                Text("LAYOUT FRAME", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PanelLayoutType.entries.forEach { option ->
                        val active = option == layoutType
                        Surface(
                            onClick = { layoutType = option },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MoonlightCyan.copy(alpha = 0.2f) else ObsidianNight,
                            border = BorderStroke(1.dp, if (active) MoonlightCyan else SlateViolet)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = option.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) MoonlightCyan else MistLavender
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("BUBBLE SHAPE", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BubbleShape.entries) { shape ->
                        val active = shape == bubbleShape
                        Surface(
                            onClick = { bubbleShape = shape },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) IrisViolet.copy(alpha = 0.22f) else ObsidianNight,
                            border = BorderStroke(1.dp, if (active) IrisViolet else SlateViolet)
                        ) {
                            Text(
                                text = shape.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) IrisViolet else MistLavender,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("BUBBLE ANCHOR", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BubbleAnchor.entries) { anchor ->
                        val active = anchor == bubbleAnchor
                        Surface(
                            onClick = { bubbleAnchor = anchor },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LanternGold.copy(alpha = 0.22f) else ObsidianNight,
                            border = BorderStroke(1.dp, if (active) LanternGold else SlateViolet)
                        ) {
                            Text(
                                text = anchor.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) LanternGold else MistLavender,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // BACKDROP & ATMOSPHERE OVERLAY PICKER
        item {
            StudioSectionCard(title = "BACKDROP & SKY MOOD", accent = BlossomRose) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DreamBackdropOptions) { option ->
                        val active = option.key == backdropKey
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { backdropKey = option.key }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 66.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (active) 2.dp else 1.dp,
                                        color = if (active) BlossomRose else SlateViolet,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                DreamArtwork(key = option.key, contentDescription = option.label)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.label.split(" ").first(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) BlossomRose else MistLavender
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AtmosphereMode.entries) { mode ->
                        val active = mode == atmosphere
                        Surface(
                            onClick = { atmosphere = mode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) AuroraMint.copy(alpha = 0.2f) else ObsidianNight,
                            border = BorderStroke(1.dp, if (active) AuroraMint else SlateViolet)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) AuroraMint else MistLavender,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoodNodeColors.forEach { hex ->
                        val c = parseHexColor(hex)
                        val active = hex.equals(moodColorHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { moodColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (active) 32.dp else 24.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (active) 2.dp else 0.dp, PearlWhite, CircleShape)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // SAVE & DELETE ACTIONS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val panelToSave = (activePanel ?: StoryPanel(
                            storyId = activeStoryId,
                            orderIndex = panels.size.toLong()
                        )).copy(
                            layoutType = layoutType.name,
                            backdropKey = backdropKey,
                            atmosphere = atmosphere.name,
                            bubbleShape = bubbleShape.name,
                            bubbleAnchor = bubbleAnchor.name,
                            dialogue = dialogue,
                            speakerName = speakerName,
                            moodColorHex = moodColorHex,
                            caption = caption
                        )
                        onSavePanel(panelToSave, activePanel == null)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_panel_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = moodColor,
                        contentColor = ObsidianNight
                    )
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Panel", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                if (activePanel != null && panels.size > 1) {
                    Surface(
                        onClick = { onDeletePanel(activePanel.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = BlossomRose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BlossomRose.copy(alpha = 0.6f)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete panel", tint = BlossomRose)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelLayoutRenderer(
    layout: PanelLayoutType,
    backdropKey: String,
    atmosphere: AtmosphereMode,
    borderColor: Color
) {
    val altKey = remember(backdropKey) {
        val idx = DreamBackdropOptions.indexOfFirst { it.key == backdropKey }.coerceAtLeast(0)
        DreamBackdropOptions[(idx + 1) % DreamBackdropOptions.size].key
    }
    Box(modifier = Modifier.fillMaxSize()) {
        when (layout) {
            PanelLayoutType.FULL -> {
                DreamArtwork(key = backdropKey, contentDescription = "Panel backdrop", modifier = Modifier.fillMaxSize())
            }
            PanelLayoutType.SPLIT_H -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    DreamArtwork(key = backdropKey, contentDescription = "Top panel", modifier = Modifier.weight(1f).fillMaxWidth())
                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(ObsidianNight))
                    DreamArtwork(key = altKey, contentDescription = "Bottom panel", modifier = Modifier.weight(1f).fillMaxWidth())
                }
            }
            PanelLayoutType.DIAGONAL -> {
                DreamArtwork(key = backdropKey, contentDescription = "Diagonal panel", modifier = Modifier.fillMaxSize())
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = ObsidianNight,
                        start = Offset(0f, size.height * 0.64f),
                        end = Offset(size.width, size.height * 0.36f),
                        strokeWidth = 10f
                    )
                    drawLine(
                        color = borderColor.copy(alpha = 0.85f),
                        start = Offset(0f, size.height * 0.64f),
                        end = Offset(size.width, size.height * 0.36f),
                        strokeWidth = 3f
                    )
                }
            }
            PanelLayoutType.TRIPLE -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    DreamArtwork(key = backdropKey, contentDescription = "Beat 1", modifier = Modifier.weight(1f).fillMaxSize())
                    Box(modifier = Modifier.width(3.dp).fillMaxSize().background(ObsidianNight))
                    DreamArtwork(key = altKey, contentDescription = "Beat 2", modifier = Modifier.weight(1f).fillMaxSize())
                    Box(modifier = Modifier.width(3.dp).fillMaxSize().background(ObsidianNight))
                    DreamArtwork(key = backdropKey, contentDescription = "Beat 3", modifier = Modifier.weight(1f).fillMaxSize())
                }
            }
        }
        DreamAtmosphereCanvas(mode = atmosphere, intensity = 0.78f)
    }
}

@Composable
private fun WebtoonPreviewScaffold(
    panels: List<StoryPanel>,
    onExitPreview: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Webtoon Strip Preview", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                Text("${panels.size} vertical scenes", style = MaterialTheme.typography.labelSmall, color = MoonlightCyan)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share strip", tint = LanternGold)
                }
                Surface(
                    onClick = onExitPreview,
                    shape = RoundedCornerShape(12.dp),
                    color = IrisViolet,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Edit panels", tint = ObsidianNight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", style = MaterialTheme.typography.labelLarge, color = ObsidianNight)
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(panels, key = { "prev_${it.id}" }) { panel ->
                val color = parseHexColor(panel.moodColorHex, IrisViolet)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, color.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PanelLayoutRenderer(
                            layout = panel.layout,
                            backdropKey = panel.backdropKey,
                            atmosphere = panel.atmosphereMode,
                            borderColor = color
                        )
                        ComicBubbleView(
                            dialogue = panel.dialogue,
                            speakerName = panel.speakerName,
                            shape = panel.bubble,
                            accentColor = color,
                            modifier = Modifier
                                .align(panel.anchor.toAlignment())
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = IndigoSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                color = accent
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
