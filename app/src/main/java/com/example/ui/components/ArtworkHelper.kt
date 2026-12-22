package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

data class BackdropOption(
    val key: String,
    val label: String,
    val colors: List<Color>,
    val drawableRes: Int? = null
)

val DreamBackdropOptions: List<BackdropOption> = listOf(
    BackdropOption(
        key = "hero_lantern_city",
        label = "Lantern City",
        colors = listOf(Color(0xFF1A173B), Color(0xFF4B2B5C), Color(0xFFD98757)),
        drawableRes = R.drawable.img_hero_lantern_city_1797952681691
    ),
    BackdropOption(
        key = "tale_starlight_princess",
        label = "Aurora Sky",
        colors = listOf(Color(0xFF0A1433), Color(0xFF284B7B), Color(0xFF6B53B8)),
        drawableRes = R.drawable.img_tale_starlight_princess_1797952680783
    ),
    BackdropOption(
        key = "tale_azure_blade",
        label = "Cloud Peaks",
        colors = listOf(Color(0xFF12102B), Color(0xFF3E2D6B), Color(0xFF2E6F6C)),
        drawableRes = R.drawable.img_tale_azure_blade_1797952680379
    ),
    BackdropOption(
        key = "portrait_jenna",
        label = "Neon Dusk",
        colors = listOf(Color(0xFF090D24), Color(0xFF291B5A), Color(0xFF00A8B5)),
        drawableRes = R.drawable.img_character_portrait_jenna_1797952681536
    ),
    BackdropOption(
        key = "grad_sunset",
        label = "Ember Glow",
        colors = listOf(Color(0xFF1A102E), Color(0xFF7B3B6B), Color(0xFFF5B971))
    ),
    BackdropOption(
        key = "grad_aurora",
        label = "Cyan Mist",
        colors = listOf(Color(0xFF071122), Color(0xFF134E5E), Color(0xFF6EE7B7))
    ),
    BackdropOption(
        key = "grad_nebula",
        label = "Violet Void",
        colors = listOf(Color(0xFF0B071C), Color(0xFF3B1F7A), Color(0xFF9F7AEA))
    )
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFFA78BFA)): Color = try {
    Color(android.graphics.Color.parseColor(hex.trim()))
} catch (_: Exception) {
    fallback
}

fun Color.toHexString(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

@Composable
fun DreamArtwork(
    key: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val option = DreamBackdropOptions.firstOrNull { it.key == key } ?: DreamBackdropOptions.first()
    if (option.drawableRes != null) {
        Image(
            painter = painterResource(id = option.drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(option.colors))
        )
    }
}
