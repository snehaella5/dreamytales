package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AtmosphereMode
import com.example.data.SoundscapeMode
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.IrisViolet
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightCyan
import com.example.ui.theme.SlateViolet

@Composable
fun SoundscapePill(
    activeMode: SoundscapeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = activeMode != SoundscapeMode.OFF
    val borderColor by animateColorAsState(
        if (active) MoonlightCyan.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
        label = "pill_border"
    )
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("soundscape_pill"),
        shape = RoundedCornerShape(50),
        color = if (active) MoonlightCyan.copy(alpha = 0.14f) else IndigoSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (active) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeOff,
                contentDescription = "Ambient soundscape",
                tint = if (active) MoonlightCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (active) activeMode.label else "Sound",
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MoonlightCyan else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamAtmosphereSheet(
    soundscapeMode: SoundscapeMode,
    atmosphereMode: AtmosphereMode,
    textScalePercent: Int,
    onSelectSoundscape: (SoundscapeMode) -> Unit,
    onSelectAtmosphere: (AtmosphereMode) -> Unit,
    onChangeTextScale: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightNavy,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Atmosphere & Soundscape",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tune the live synthesized audio and drifting particle sky.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "AMBIENT AUDIO",
                style = MaterialTheme.typography.labelSmall,
                color = IrisViolet
            )
            Spacer(modifier = Modifier.height(10.dp))
            SoundscapeMode.entries.forEach { mode ->
                val selected = mode == soundscapeMode
                val icon: ImageVector = when (mode) {
                    SoundscapeMode.OFF -> Icons.Rounded.VolumeOff
                    SoundscapeMode.STARLIGHT -> Icons.Rounded.AutoAwesome
                    SoundscapeMode.RAIN -> Icons.Rounded.WaterDrop
                    SoundscapeMode.MUSIC_BOX -> Icons.Rounded.MusicNote
                }
                Surface(
                    onClick = { onSelectSoundscape(mode) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("soundscape_option_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) IrisViolet.copy(alpha = 0.16f) else IndigoSurface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) IrisViolet.copy(alpha = 0.75f) else SlateViolet
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Brush.linearGradient(listOf(IrisViolet, MoonlightCyan))
                                    else Brush.linearGradient(listOf(SlateViolet, SlateViolet))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                tint = if (selected) MidnightNavy else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "SKY PARTICLES",
                style = MaterialTheme.typography.labelSmall,
                color = MoonlightCyan
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AtmosphereMode.entries.take(4).forEach { mode ->
                    AtmosphereMiniChip(
                        mode = mode,
                        selected = mode == atmosphereMode,
                        onClick = { onSelectAtmosphere(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AtmosphereMode.entries.drop(4).forEach { mode ->
                    AtmosphereMiniChip(
                        mode = mode,
                        selected = mode == atmosphereMode,
                        onClick = { onSelectAtmosphere(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "READER TEXT SCALE",
                    style = MaterialTheme.typography.labelSmall,
                    color = IrisViolet
                )
                Text(
                    text = "$textScalePercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MoonlightCyan
                )
            }
            Slider(
                value = textScalePercent.toFloat(),
                onValueChange = { onChangeTextScale(it.toInt().coerceIn(80, 140)) },
                valueRange = 80f..140f,
                colors = SliderDefaults.colors(
                    thumbColor = MoonlightCyan,
                    activeTrackColor = IrisViolet,
                    inactiveTrackColor = SlateViolet
                )
            )
        }
    }
}

@Composable
private fun AtmosphereMiniChip(
    mode: AtmosphereMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MoonlightCyan.copy(alpha = 0.2f) else IndigoSurface,
        border = BorderStroke(1.dp, if (selected) MoonlightCyan else SlateViolet)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MoonlightCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
