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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.DreamAtmosphereCanvas
import com.example.ui.components.SoundscapePill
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
fun HomeScreen(
    stories: List<Story>,
    activeSoundscape: SoundscapeMode,
    activeAtmosphere: AtmosphereMode,
    onOpenSoundscape: () -> Unit,
    onStoryClick: (Story) -> Unit,
    onReadStory: (Story) -> Unit,
    onToggleBookmark: (Story) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredStories = stories.take(3)
    val continueStories = stories.filter { it.currentChapter > 0L }.ifEmpty { stories.take(3) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentPadding = PaddingValues(bottom = 110.dp)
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
                        text = "DREAMTALE",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            letterSpacing = 2.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PearlWhite
                    )
                    Text(
                        text = "Twilight Edition",
                        style = MaterialTheme.typography.labelSmall,
                        color = IrisViolet
                    )
                }
                SoundscapePill(
                    activeMode = activeSoundscape,
                    onClick = onOpenSoundscape
                )
            }
        }

        if (featuredStories.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { featuredStories.size })
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                    ) { page ->
                        HeroBannerCard(
                            story = featuredStories[page],
                            atmosphere = activeAtmosphere,
                            onRead = { onReadStory(featuredStories[page]) },
                            onDetails = { onStoryClick(featuredStories[page]) }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(featuredStories.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(5.dp)
                                    .width(if (selected) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) IrisViolet else SlateViolet)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(title = "Continue Reading", actionLabel = "Open Reader") {
                continueStories.firstOrNull()?.let(onReadStory)
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(continueStories, key = { "cont_${it.id}" }) { story ->
                    ContinueReadingCard(
                        story = story,
                        onClick = { onReadStory(story) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Most Popular", actionLabel = "Panel Studio") {
                onOpenStudio()
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stories, key = { "pop_${it.id}" }) { story ->
                    PosterStoryCard(
                        story = story,
                        onClick = { onStoryClick(story) },
                        onToggleBookmark = { onToggleBookmark(story) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                onClick = onOpenStudio,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_studio_promo_card"),
                shape = RoundedCornerShape(22.dp),
                color = IndigoSurface,
                border = BorderStroke(1.dp, IrisViolet.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF1F1642),
                                    Color(0xFF13223F),
                                    Color(0xFF0E2A36)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(listOf(IrisViolet, MoonlightCyan))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Open Panel Studio",
                                tint = ObsidianNight,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dream Panel Studio",
                                style = MaterialTheme.typography.titleLarge,
                                color = PearlWhite
                            )
                            Text(
                                text = "Craft comic scenes, speech bubbles, and glowing twilight skies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistLavender
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Updated Tonight", actionLabel = "${stories.size} Tales") {}
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                stories.forEach { story ->
                    UpdatedTonightRow(
                        story = story,
                        onClick = { onStoryClick(story) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    story: Story,
    atmosphere: AtmosphereMode,
    onRead: () -> Unit,
    onDetails: () -> Unit
) {
    Surface(
        onClick = onDetails,
        modifier = Modifier
            .fillMaxSize()
            .testTag("hero_banner_${story.id}"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, IrisViolet.copy(alpha = 0.35f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DreamArtwork(
                key = story.coverKey,
                contentDescription = story.title,
                modifier = Modifier.fillMaxSize()
            )
            DreamAtmosphereCanvas(
                mode = if (atmosphere == AtmosphereMode.NONE) story.atmosphereMode else atmosphere,
                intensity = 0.72f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.35f to ObsidianNight.copy(alpha = 0.25f),
                            1f to ObsidianNight.copy(alpha = 0.94f)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to ObsidianNight.copy(alpha = 0.80f),
                            0.65f to ObsidianNight.copy(alpha = 0.22f),
                            1f to Color.Transparent
                        )
                    )
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightNavy.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, MoonlightCyan.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
            ) {
                Text(
                    text = story.genre.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlightCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
                    .fillMaxWidth(0.84f)
            ) {
                Text(
                    text = story.atmosphereMode.label.uppercase() + " · " + story.totalChapters + " CHAPTERS",
                    style = MaterialTheme.typography.labelSmall,
                    color = LanternGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp, lineHeight = 31.sp),
                    color = PearlWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "by ${story.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onRead,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IrisViolet,
                            contentColor = ObsidianNight
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (story.currentChapter > 0L) "Continue" else "Read Tale",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    story: Story,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(196.dp)
            .height(132.dp)
            .testTag("continue_card_${story.id}"),
        shape = RoundedCornerShape(18.dp),
        color = IndigoSurface,
        border = BorderStroke(1.dp, SlateViolet)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DreamArtwork(
                key = story.coverKey,
                contentDescription = story.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to ObsidianNight.copy(alpha = 0.15f),
                            1f to ObsidianNight.copy(alpha = 0.92f)
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianNight.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = story.genre,
                    style = MaterialTheme.typography.labelSmall,
                    color = PearlWhite,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Chapter ${story.currentChapter.coerceAtLeast(1)} of ${story.totalChapters}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender
                )
                Spacer(modifier = Modifier.height(7.dp))
                LinearProgressIndicator(
                    progress = { story.progressFraction.coerceAtLeast(0.08f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = MoonlightCyan,
                    trackColor = SlateViolet
                )
            }
        }
    }
}

@Composable
private fun PosterStoryCard(
    story: Story,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick)
            .testTag("poster_card_${story.id}")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SlateViolet)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                DreamArtwork(
                    key = story.coverKey,
                    contentDescription = story.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.45f to Color.Transparent,
                                1f to ObsidianNight.copy(alpha = 0.85f)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clickable(onClick = onToggleBookmark),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianNight.copy(alpha = 0.68f),
                        modifier = Modifier
                            .padding(8.dp)
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (story.bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Toggle bookmark",
                                tint = if (story.bookmarked) LanternGold else PearlWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = IrisViolet.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = story.genre,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianNight,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = story.title,
            style = MaterialTheme.typography.titleSmall,
            color = PearlWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = story.author,
            style = MaterialTheme.typography.bodySmall,
            color = MistLavender,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UpdatedTonightRow(
    story: Story,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = IndigoSurface,
        border = BorderStroke(1.dp, SlateViolet),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DreamArtwork(
                key = story.coverKey,
                contentDescription = story.title,
                modifier = Modifier
                    .size(58.dp)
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
                    text = "${story.genre} · ${story.atmosphereMode.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightCyan
                )
                Text(
                    text = story.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = "Open story",
                tint = IrisViolet,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 21.sp),
            color = PearlWhite
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = IrisViolet,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}
