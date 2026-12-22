package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterProfile
import com.example.ui.components.DreamArtwork
import com.example.ui.components.DreamBackdropOptions
import com.example.ui.components.parseHexColor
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

private val HairSwatches = listOf("#9013FE", "#C4B5FD", "#312E81", "#1F2937", "#F48FB1", "#F5B971", "#5CE1E6")
private val AccentSwatches = listOf("#5CE1E6", "#A78BFA", "#6EE7B7", "#F5B971", "#F48FB1")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharactersScreen(
    characters: List<CharacterProfile>,
    onSaveCharacter: (CharacterProfile, Boolean) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedId by remember { mutableStateOf(characters.firstOrNull()?.id ?: "") }
    var isCreatingNew by remember { mutableStateOf(false) }

    LaunchedEffect(characters) {
        if (!isCreatingNew && characters.isNotEmpty() && characters.none { it.id == selectedId }) {
            selectedId = characters.first().id
        }
    }

    val activeProfile = remember(selectedId, characters, isCreatingNew) {
        if (isCreatingNew) {
            CharacterProfile(
                name = "",
                title = "Dream Wanderer",
                realm = "Twilight Quarter",
                age = 22L,
                birthday = "Nov 12",
                portraitKey = "portrait_jenna",
                hairColorHex = "#9013FE",
                accentColorHex = "#5CE1E6",
                hairStyles = listOf("Layered"),
                flaws = listOf("Impulsive"),
                habits = listOf("Night walks"),
                jewelry = listOf("Silver Ring")
            )
        } else {
            characters.firstOrNull { it.id == selectedId } ?: characters.firstOrNull()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight)
    ) {
        if (activeProfile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Tap + to craft your first character.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MistLavender
                )
            }
        } else {
            CharacterCodexEditor(
                characters = characters,
                selectedProfile = activeProfile,
                isNew = isCreatingNew,
                onSelect = {
                    isCreatingNew = false
                    selectedId = it.id
                },
                onSave = { updated, creating ->
                    onSaveCharacter(updated, creating)
                    isCreatingNew = false
                },
                onDelete = { id ->
                    onDeleteCharacter(id)
                    selectedId = ""
                }
            )
        }

        FloatingActionButton(
            onClick = { isCreatingNew = true },
            containerColor = MoonlightCyan,
            contentColor = ObsidianNight,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 96.dp)
                .testTag("add_character_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create new character")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CharacterCodexEditor(
    characters: List<CharacterProfile>,
    selectedProfile: CharacterProfile,
    isNew: Boolean,
    onSelect: (CharacterProfile) -> Unit,
    onSave: (CharacterProfile, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var name by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.name) }
    var title by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.title) }
    var realm by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.realm) }
    var birthday by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.birthday) }
    var age by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.age) }
    var portraitKey by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.portraitKey) }
    var hairColorHex by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.hairColorHex) }
    var accentColorHex by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.accentColorHex) }
    var hairStyles by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.hairStyles) }
    var flaws by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.flaws) }
    var habits by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.habits) }
    var jewelry by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.jewelry) }
    var competence by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.competence) }
    var drive by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.drive) }
    var passion by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.passion) }
    var agreeableness by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.agreeableness) }
    var mystery by remember(selectedProfile.id, isNew) { mutableLongStateOf(selectedProfile.mystery) }
    var backstory by remember(selectedProfile.id, isNew) { mutableStateOf(selectedProfile.backstory) }

    var chipDialogTarget by remember { mutableStateOf<String?>(null) }
    var chipDraft by remember { mutableStateOf("") }

    val accent = parseHexColor(accentColorHex, MoonlightCyan)
    val portraitChoices = remember { DreamBackdropOptions.filter { it.drawableRes != null } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 170.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = "CHARACTER CODEX",
                    style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
                    color = PearlWhite
                )
                Text(
                    text = if (isNew) "Drafting a new profile" else "${realm.ifBlank { "Neon Nights" }} · Interactive dossier",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }

        if (characters.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(characters, key = { it.id }) { profile ->
                        val active = !isNew && profile.id == selectedProfile.id
                        val glow = parseHexColor(profile.accentColorHex, IrisViolet)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { onSelect(profile) }
                                .padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (active) 2.5.dp else 1.dp,
                                        color = if (active) glow else SlateViolet,
                                        shape = CircleShape
                                    )
                                    .padding(3.dp)
                            ) {
                                DreamArtwork(
                                    key = profile.portraitKey,
                                    contentDescription = profile.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = profile.name.take(10),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) glow else MistLavender
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MidnightNavy,
                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        DreamArtwork(
                            key = portraitKey,
                            contentDescription = name.ifBlank { "Character portrait" },
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.35f to Color.Transparent,
                                        1f to ObsidianNight.copy(alpha = 0.90f)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = title.ifBlank { "Unnamed Role" }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = name.ifBlank { "New Character" },
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                                    color = PearlWhite
                                )
                            }
                            if (!isNew) {
                                IconButton(onClick = { onDelete(selectedProfile.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete character",
                                        tint = BlossomRose
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("PORTRAIT PRESET", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        portraitChoices.forEach { option ->
                            val picked = portraitKey == option.key
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (picked) 2.dp else 1.dp,
                                        color = if (picked) accent else SlateViolet,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { portraitKey = option.key }
                            ) {
                                DreamArtwork(key = option.key, contentDescription = option.label)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // ABOUT CARD (Age stepper, Birthday, Name, Realm)
        item {
            CodexCard(title = "ABOUT ${name.ifBlank { "CHARACTER" }.uppercase()}", accent = accent) {
                CodexTextField(value = name, onValueChange = { if (it.length <= 80) name = it }, label = "Name")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CodexTextField(
                        value = title,
                        onValueChange = { if (it.length <= 80) title = it },
                        label = "Role / Epithet",
                        modifier = Modifier.weight(1f)
                    )
                    CodexTextField(
                        value = realm,
                        onValueChange = { if (it.length <= 80) realm = it },
                        label = "Realm",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianNight,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = { if (age > 0L) age-- },
                                modifier = Modifier.testTag("age_minus_button")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease age", tint = accent)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("AGE", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                                Text(
                                    text = "$age",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PearlWhite
                                )
                            }
                            IconButton(
                                onClick = { if (age < 9999L) age++ },
                                modifier = Modifier.testTag("age_plus_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase age", tint = accent)
                            }
                        }
                    }
                    CodexTextField(
                        value = birthday,
                        onValueChange = { if (it.length <= 40) birthday = it },
                        label = "Birthday",
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // PERSONALITY SLIDERS & FLAWS/HABITS
        item {
            CodexCard(title = "PERSONALITY MATRIX", accent = AuroraMint) {
                GlowingTraitSlider("Competence", competence, AuroraMint) { competence = it }
                GlowingTraitSlider("Drive", drive, MoonlightCyan) { drive = it }
                GlowingTraitSlider("Passion", passion, BlossomRose) { passion = it }
                GlowingTraitSlider("Empathy", agreeableness, LanternGold) { agreeableness = it }
                GlowingTraitSlider("Mystery", mystery, IrisViolet) { mystery = it }
                Spacer(modifier = Modifier.height(8.dp))
                ChipGroupSection("Flaws", flaws, BlossomRose, onAdd = { chipDialogTarget = "flaws" }) { chip ->
                    flaws = flaws - chip
                }
                Spacer(modifier = Modifier.height(8.dp))
                ChipGroupSection("Habits", habits, MoonlightCyan, onAdd = { chipDialogTarget = "habits" }) { chip ->
                    habits = habits - chip
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // PHYSICAL APPEARANCE CARD
        item {
            CodexCard(title = "PHYSICAL APPEARANCE", accent = IrisViolet) {
                Text("Hair Color · $hairColorHex", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(8.dp))
                SwatchRow(HairSwatches, hairColorHex) { hairColorHex = it }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Aura Glow · $accentColorHex", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(8.dp))
                SwatchRow(AccentSwatches, accentColorHex) { accentColorHex = it }
                Spacer(modifier = Modifier.height(12.dp))
                ChipGroupSection("Hair Styles", hairStyles, IrisViolet, onAdd = { chipDialogTarget = "hairStyles" }) { chip ->
                    hairStyles = hairStyles - chip
                }
                Spacer(modifier = Modifier.height(8.dp))
                ChipGroupSection("Jewelry & Marks", jewelry, LanternGold, onAdd = { chipDialogTarget = "jewelry" }) { chip ->
                    jewelry = jewelry - chip
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // BACKSTORY & SAVE
        item {
            CodexCard(title = "BACKSTORY", accent = LanternGold) {
                OutlinedTextField(
                    value = backstory,
                    onValueChange = { if (it.length <= 2000) backstory = it },
                    placeholder = { Text("Origin, secret promise, or turning point...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LanternGold,
                        unfocusedBorderColor = SlateViolet,
                        focusedContainerColor = ObsidianNight,
                        unfocusedContainerColor = ObsidianNight,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    val updated = selectedProfile.copy(
                        name = name,
                        title = title,
                        realm = realm,
                        age = age,
                        birthday = birthday,
                        portraitKey = portraitKey,
                        hairColorHex = hairColorHex,
                        accentColorHex = accentColorHex,
                        hairStyles = hairStyles,
                        flaws = flaws,
                        habits = habits,
                        jewelry = jewelry,
                        competence = competence,
                        drive = drive,
                        passion = passion,
                        agreeableness = agreeableness,
                        mystery = mystery,
                        backstory = backstory
                    )
                    onSave(updated, isNew)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp)
                    .testTag("save_character_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianNight
                )
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isNew) "Create Character" else "Save Character Sheet",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    chipDialogTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { chipDialogTarget = null; chipDraft = "" },
            containerColor = MidnightNavy,
            title = { Text("Add trait chip", color = PearlWhite) },
            text = {
                CodexTextField(
                    value = chipDraft,
                    onValueChange = { if (it.length <= 40) chipDraft = it },
                    label = "Trait label"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = chipDraft.trim()
                        if (cleaned.isNotEmpty()) {
                            when (target) {
                                "flaws" -> if (flaws.size < 8) flaws = (flaws + cleaned).distinct()
                                "habits" -> if (habits.size < 8) habits = (habits + cleaned).distinct()
                                "hairStyles" -> if (hairStyles.size < 8) hairStyles = (hairStyles + cleaned).distinct()
                                "jewelry" -> if (jewelry.size < 8) jewelry = (jewelry + cleaned).distinct()
                            }
                        }
                        chipDraft = ""
                        chipDialogTarget = null
                    }
                ) { Text("Add", color = MoonlightCyan) }
            },
            dismissButton = {
                TextButton(onClick = { chipDraft = ""; chipDialogTarget = null }) {
                    Text("Cancel", color = MistLavender)
                }
            }
        )
    }
}

@Composable
private fun CodexCard(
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
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CodexTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IrisViolet,
            unfocusedBorderColor = SlateViolet,
            focusedContainerColor = ObsidianNight,
            unfocusedContainerColor = ObsidianNight,
            focusedTextColor = PearlWhite,
            unfocusedTextColor = PearlWhite,
            focusedLabelColor = IrisViolet,
            unfocusedLabelColor = MistLavender
        )
    )
}

@Composable
private fun GlowingTraitSlider(
    label: String,
    value: Long,
    color: Color,
    onChange: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MistLavender)
            Text("$value%", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toLong().coerceIn(0L, 100L)) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = ObsidianNight
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroupSection(
    label: String,
    chips: List<String>,
    accent: Color,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistLavender)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.forEach { chip ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    onClick = { onRemove(chip) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(chip, style = MaterialTheme.typography.bodySmall, color = PearlWhite)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove $chip",
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            if (chips.size < 8) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianNight,
                    border = BorderStroke(1.dp, SlateViolet),
                    onClick = onAdd
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add $label", tint = accent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.bodySmall, color = MistLavender)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(
    swatches: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        swatches.forEach { hex ->
            val color = parseHexColor(hex)
            val selected = hex.equals(selectedHex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 36.dp else 28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) PearlWhite else SlateViolet,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}
