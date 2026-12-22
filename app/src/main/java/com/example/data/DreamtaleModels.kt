package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AtmosphereMode(val label: String) {
    STARLIGHT("Starlight"),
    EMBERS("Lanterns"),
    AURORA("Aurora"),
    PETALS("Petals"),
    FIREFLIES("Fireflies"),
    RAIN("Night Rain"),
    NONE("Clear")
}

enum class SoundscapeMode(val label: String, val subtitle: String) {
    OFF("Silent", "Natural quiet"),
    STARLIGHT("Starlight Pad", "Warm twilight synth drone"),
    RAIN("Night Rain", "Soft rooftop drizzle"),
    MUSIC_BOX("Music Box", "Gentle lullaby chimes")
}

enum class PanelLayoutType(val label: String) {
    FULL("Full Bleed"),
    SPLIT_H("Split Horizon"),
    DIAGONAL("Diagonal Cut"),
    TRIPLE("3-Beat Strip")
}

enum class BubbleShape(val label: String) {
    SPEECH("Speech"),
    THOUGHT("Thought"),
    SHOUT("Burst"),
    NARRATION("Narration"),
    WHISPER("Whisper"),
    NONE("No Bubble")
}

enum class BubbleAnchor(val label: String) {
    TOP_LEFT("Top Left"),
    TOP_RIGHT("Top Right"),
    CENTER("Center"),
    BOTTOM_LEFT("Bottom Left"),
    BOTTOM_RIGHT("Bottom Right")
}

inline fun <reified T : Enum<T>> safeEnum(raw: String, fallback: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: fallback

@Keep
@IgnoreExtraProperties
data class Story(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val author: String = "",
    val synopsis: String = "",
    val genre: String = "Fantasy",
    val coverKey: String = "hero_lantern_city",
    val atmosphere: String = AtmosphereMode.STARLIGHT.name,
    val bookmarked: Boolean = false,
    val liked: Boolean = false,
    val currentChapter: Long = 0L,
    val totalChapters: Long = 6L,
    val customStory: Boolean = false,
    val readerNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val atmosphereMode: AtmosphereMode
        get() = safeEnum(atmosphere, AtmosphereMode.STARLIGHT)

    val progressFraction: Float
        get() = if (totalChapters <= 0L) 0f else (currentChapter.toFloat() / totalChapters.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class CharacterProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val title: String = "",
    val realm: String = "",
    val age: Long = 20L,
    val birthday: String = "",
    val portraitKey: String = "portrait_jenna",
    val hairColorHex: String = "#9013FE",
    val accentColorHex: String = "#5CE1E6",
    val hairStyles: List<String> = emptyList(),
    val flaws: List<String> = emptyList(),
    val habits: List<String> = emptyList(),
    val jewelry: List<String> = emptyList(),
    val competence: Long = 70L,
    val drive: Long = 70L,
    val passion: Long = 70L,
    val agreeableness: Long = 50L,
    val mystery: Long = 65L,
    val backstory: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryPanel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val storyId: String = "story_lanterns",
    val orderIndex: Long = 0L,
    val layoutType: String = PanelLayoutType.FULL.name,
    val backdropKey: String = "hero_lantern_city",
    val atmosphere: String = AtmosphereMode.FIREFLIES.name,
    val bubbleShape: String = BubbleShape.SPEECH.name,
    val bubbleAnchor: String = BubbleAnchor.TOP_LEFT.name,
    val dialogue: String = "",
    val speakerName: String = "",
    val moodColorHex: String = "#A78BFA",
    val caption: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val layout: PanelLayoutType
        get() = safeEnum(layoutType, PanelLayoutType.FULL)
    val atmosphereMode: AtmosphereMode
        get() = safeEnum(atmosphere, AtmosphereMode.FIREFLIES)
    val bubble: BubbleShape
        get() = safeEnum(bubbleShape, BubbleShape.SPEECH)
    val anchor: BubbleAnchor
        get() = safeEnum(bubbleAnchor, BubbleAnchor.TOP_LEFT)
}

@Keep
@IgnoreExtraProperties
data class ReaderPreferences(
    val userId: String = "",
    val soundscape: String = SoundscapeMode.OFF.name,
    val defaultAtmosphere: String = AtmosphereMode.STARLIGHT.name,
    val readerTextScale: Long = 100L,
    val autoScrollSpeed: Long = 28L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val soundscapeMode: SoundscapeMode
        get() = safeEnum(soundscape, SoundscapeMode.OFF)
    val atmosphereMode: AtmosphereMode
        get() = safeEnum(defaultAtmosphere, AtmosphereMode.STARLIGHT)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ChapterPage(
    val number: Int,
    val title: String,
    val subtitle: String,
    val backdropKey: String,
    val paragraphs: List<String>,
    val pullQuote: String
)

object DreamtaleCatalog {
    val starterStories: List<Story> = listOf(
        Story(
            id = "story_lanterns",
            title = "Lanterns of Dusk",
            author = "Elara Nightvale",
            synopsis = "Above a thousand floating spires, an apprentice cartographer discovers that every sky lantern released at sunset carries a forgotten promise waiting to be read.",
            genre = "Fantasy",
            coverKey = "hero_lantern_city",
            atmosphere = AtmosphereMode.EMBERS.name,
            bookmarked = true,
            liked = true,
            currentChapter = 2L,
            totalChapters = 6L,
            customStory = false,
            readerNote = "Save the balcony monologue for inspiration in Panel Studio."
        ),
        Story(
            id = "story_starlight_vow",
            title = "The Aurora Duchess",
            author = "Sora Bellcourt",
            synopsis = "Beneath shimmering curtains of pale cyan aurora, Lady Mireille receives a midnight letter written in her own handwriting from a winter ten years in the future.",
            genre = "Romance Fantasy",
            coverKey = "tale_starlight_princess",
            atmosphere = AtmosphereMode.AURORA.name,
            bookmarked = true,
            liked = false,
            currentChapter = 1L,
            totalChapters = 5L,
            customStory = false,
            readerNote = ""
        ),
        Story(
            id = "story_azure_blade",
            title = "Plum Blossom Horizon",
            author = "K. Haneul",
            synopsis = "When the crescent moon rises over the violet cloud peaks, a wandering sword-poet returns to awaken the drifting lanterns of a forgotten mountain sect.",
            genre = "Wuxia Dream",
            coverKey = "tale_azure_blade",
            atmosphere = AtmosphereMode.PETALS.name,
            bookmarked = false,
            liked = true,
            currentChapter = 0L,
            totalChapters = 6L,
            customStory = false,
            readerNote = ""
        ),
        Story(
            id = "story_neon_echoes",
            title = "Neon Nights Archive",
            author = "J. Veyra",
            synopsis = "In a rain-slicked twilight metropolis where memories are traded as prism glass, a quiet archivist tunes into signals drifting from the upper sky bridge.",
            genre = "Urban Myth",
            coverKey = "portrait_jenna",
            atmosphere = AtmosphereMode.RAIN.name,
            bookmarked = false,
            liked = false,
            currentChapter = 0L,
            totalChapters = 4L,
            customStory = false,
            readerNote = ""
        )
    )

    val starterCharacters: List<CharacterProfile> = listOf(
        CharacterProfile(
            id = "char_jenna",
            name = "Jenna",
            title = "Starlight Archivist",
            realm = "Neon Nights",
            age = 24L,
            birthday = "Oct 18",
            portraitKey = "portrait_jenna",
            hairColorHex = "#9013FE",
            accentColorHex = "#5CE1E6",
            hairStyles = listOf("Bangs", "Layered"),
            flaws = listOf("Perfectionist", "Guarded"),
            habits = listOf("Rooftop sketches", "Midnight tea"),
            jewelry = listOf("Silver Ring", "Prism Pendant"),
            competence = 88L,
            drive = 76L,
            passion = 92L,
            agreeableness = 54L,
            mystery = 84L,
            backstory = "Jenna learned to map starlight frequencies from the observatory balcony long before the city began bottling memories in lantern glass."
        ),
        CharacterProfile(
            id = "char_mireille",
            name = "Mireille",
            title = "Aurora Heiress",
            realm = "Silver Spire",
            age = 21L,
            birthday = "Feb 04",
            portraitKey = "tale_starlight_princess",
            hairColorHex = "#C4B5FD",
            accentColorHex = "#A78BFA",
            hairStyles = listOf("Flowing Waves", "Star Clips"),
            flaws = listOf("Overprotective", "Nostalgic"),
            habits = listOf("Pressing blossoms", "Counting chimes"),
            jewelry = listOf("Moon Drop Earrings"),
            competence = 79L,
            drive = 85L,
            passion = 81L,
            agreeableness = 86L,
            mystery = 72L,
            backstory = "Born during a rare violet aurora, Mireille hears echoes of unwritten letters whenever frost settles on the crystal parapet."
        ),
        CharacterProfile(
            id = "char_ren",
            name = "Ren",
            title = "Wind-Scroll Wanderer",
            realm = "Cloud Peaks",
            age = 26L,
            birthday = "Apr 27",
            portraitKey = "tale_azure_blade",
            hairColorHex = "#312E81",
            accentColorHex = "#6EE7B7",
            hairStyles = listOf("High Tie", "Swept"),
            flaws = listOf("Restless", "Cryptic"),
            habits = listOf("Catching petals", "Flute at dusk"),
            jewelry = listOf("Jade Ribbon"),
            competence = 94L,
            drive = 89L,
            passion = 75L,
            agreeableness = 61L,
            mystery = 90L,
            backstory = "Once sworn to guard the lantern pass, Ren vanished into the plum-blossom mist carrying a single jade ribbon tied to a vanished friend."
        )
    )

    val starterPanels: List<StoryPanel> = listOf(
        StoryPanel(
            id = "panel_opening_1",
            storyId = "story_lanterns",
            orderIndex = 0L,
            layoutType = PanelLayoutType.FULL.name,
            backdropKey = "hero_lantern_city",
            atmosphere = AtmosphereMode.EMBERS.name,
            bubbleShape = BubbleShape.NARRATION.name,
            bubbleAnchor = BubbleAnchor.TOP_LEFT.name,
            dialogue = "Every dusk, the floating spires release one thousand paper stars.",
            speakerName = "Narrator",
            moodColorHex = "#F5B971",
            caption = "Act I · Rooftop Prelude"
        ),
        StoryPanel(
            id = "panel_opening_2",
            storyId = "story_lanterns",
            orderIndex = 1L,
            layoutType = PanelLayoutType.SPLIT_H.name,
            backdropKey = "portrait_jenna",
            atmosphere = AtmosphereMode.STARLIGHT.name,
            bubbleShape = BubbleShape.SPEECH.name,
            bubbleAnchor = BubbleAnchor.TOP_RIGHT.name,
            dialogue = "Wait—that lantern isn't drifting east. It's answering us.",
            speakerName = "Jenna",
            moodColorHex = "#5CE1E6",
            caption = "Act I · The Signal"
        ),
        StoryPanel(
            id = "panel_opening_3",
            storyId = "story_lanterns",
            orderIndex = 2L,
            layoutType = PanelLayoutType.DIAGONAL.name,
            backdropKey = "tale_starlight_princess",
            atmosphere = AtmosphereMode.AURORA.name,
            bubbleShape = BubbleShape.THOUGHT.name,
            bubbleAnchor = BubbleAnchor.BOTTOM_LEFT.name,
            dialogue = "If the letter arrived early, the winter vow must still be alive.",
            speakerName = "Mireille",
            moodColorHex = "#A78BFA",
            caption = "Act II · Aurora Reply"
        ),
        StoryPanel(
            id = "panel_opening_4",
            storyId = "story_lanterns",
            orderIndex = 3L,
            layoutType = PanelLayoutType.TRIPLE.name,
            backdropKey = "tale_azure_blade",
            atmosphere = AtmosphereMode.PETALS.name,
            bubbleShape = BubbleShape.WHISPER.name,
            bubbleAnchor = BubbleAnchor.CENTER.name,
            dialogue = "Follow the jade wind before midnight fades.",
            speakerName = "Ren",
            moodColorHex = "#6EE7B7",
            caption = "Act II · Cloud Bridge"
        )
    )

    fun chaptersFor(story: Story): List<ChapterPage> {
        val count = story.totalChapters.toInt().coerceIn(1, 12)
        val backdrops = listOf("hero_lantern_city", "tale_starlight_princess", "tale_azure_blade", "portrait_jenna")
        return (1..count).map { chapterNum ->
            val key = if (chapterNum == 1) story.coverKey else backdrops[(chapterNum - 1) % backdrops.size]
            when (chapterNum % 4) {
                1 -> ChapterPage(
                    number = chapterNum,
                    title = if (chapterNum == 1) "Prologue · Beneath Paper Stars" else "Chapter $chapterNum · The Rising Tide",
                    subtitle = "Lantern Glow · 4 min read",
                    backdropKey = key,
                    paragraphs = listOf(
                        "Twilight settled gently across ${story.title}, painting slate rooftops in violet dust and warm amber reflection. Far below, bell towers answered each other in slow, glassy chords.",
                        "A single wind current lifted from the harbor arches, carrying tiny sparks that refused to burn out. Anyone watching closely could almost trace letters written in the drift.",
                        "\"Keep the parchment dry,\" came a quiet voice beside the rail. \"Only stories spoken aloud before the last chime stay tethered until morning.\""
                    ),
                    pullQuote = "“Some nights do not end—they simply fold themselves between two pages.”"
                )
                2 -> ChapterPage(
                    number = chapterNum,
                    title = "Chapter $chapterNum · Glass & Aurora",
                    subtitle = "Moonlit Passage · 5 min read",
                    backdropKey = key,
                    paragraphs = listOf(
                        "High above the balcony mist, ribbons of pale cyan unfolded across the dark expanse. Fireflies hovered motionless along the carved stone ledge as if listening for a familiar footstep.",
                        "Inside the folded envelope lay a compass whose needle ignored north entirely. Instead, it trembled toward the warmest glow on the horizon—a window no map remembered.",
                        "She tucked the note beside her sketchbook and smiled into the breeze. At last, the mystery had found its voice."
                    ),
                    pullQuote = "“Follow the light that refuses to hurry.”"
                )
                3 -> ChapterPage(
                    number = chapterNum,
                    title = "Chapter $chapterNum · Mist Over the Ridge",
                    subtitle = "Wind & Petals · 4 min read",
                    backdropKey = key,
                    paragraphs = listOf(
                        "Plum petals swept sideways through the mountain gap, flashing bright against the indigo fog. Every bridge between the spires swayed like a painted ribbon suspended over silence.",
                        "From the far peak, a reed melody drifted downward—three rising notes, a pause, and one low echo. It was the old signal travelers used to promise they would meet again before dawn.",
                        "No lantern flickered out as the clouds parted. The entire valley shimmered softly, waking just enough to witness the crossing."
                    ),
                    pullQuote = "“Even fleeting petals remember the sky they danced across.”"
                )
                else -> ChapterPage(
                    number = chapterNum,
                    title = "Chapter $chapterNum · Signal in the Rain",
                    subtitle = "Midnight Finale · 6 min read",
                    backdropKey = key,
                    paragraphs = listOf(
                        "Soft rain stippled the dark canopy into rings of silver and electric violet. Neon reflections pooled across cobblestones like miniature constellations waiting to be stepped through.",
                        "On the upper terrace, every clue clicked into harmony—the midnight lantern, the compass tuned to memory, the quiet verse tucked inside the archive drawer.",
                        "When the rain slowed to a whisper, dawn laid its first warm brushstroke along the clouds. Their next chapter was already glowing in the distance."
                    ),
                    pullQuote = "“Dawn is just a twilight that learned how to hope.”"
                )
            }
        }
    }
}
