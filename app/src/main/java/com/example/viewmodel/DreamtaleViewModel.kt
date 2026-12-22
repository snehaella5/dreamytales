package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientSoundscapeEngine
import com.example.data.AtmosphereMode
import com.example.data.CharacterProfile
import com.example.data.DreamtaleRepository
import com.example.data.ReaderPreferences
import com.example.data.SoundscapeMode
import com.example.data.Story
import com.example.data.StoryPanel
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DreamtaleViewModel(
    private val repository: DreamtaleRepository,
    private val currentUserId: String,
    private val soundscapeEngine: AmbientSoundscapeEngine = AmbientSoundscapeEngine()
) : ViewModel() {

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val _activeSoundscape = MutableStateFlow(SoundscapeMode.OFF)
    val activeSoundscape: StateFlow<SoundscapeMode> = _activeSoundscape.asStateFlow()

    private val _activeAtmosphere = MutableStateFlow(AtmosphereMode.STARLIGHT)
    val activeAtmosphere: StateFlow<AtmosphereMode> = _activeAtmosphere.asStateFlow()

    private val _readerTextScale = MutableStateFlow(100)
    val readerTextScale: StateFlow<Int> = _readerTextScale.asStateFlow()

    val storiesState: StateFlow<UiState<List<Story>>> =
        wrapUiFlow(repository.observeStories(currentUserId), "stories")

    val charactersState: StateFlow<UiState<List<CharacterProfile>>> =
        wrapUiFlow(repository.observeCharacters(currentUserId), "characters")

    val panelsState: StateFlow<UiState<List<StoryPanel>>> =
        wrapUiFlow(repository.observePanels(currentUserId), "panels")

    val preferencesState: StateFlow<UiState<ReaderPreferences>> =
        wrapUiFlow(repository.observePreferences(currentUserId), "preferences")

    init {
        viewModelScope.launch {
            repository.seedStarterDataIfEmpty(currentUserId)
                .onFailure { emitToast("Could not prepare starter tales.") }
        }
        viewModelScope.launch {
            preferencesState.collect { state ->
                if (state is UiState.Success) {
                    val prefs = state.data
                    _readerTextScale.value = prefs.readerTextScale.toInt().coerceIn(80, 140)
                    _activeAtmosphere.value = prefs.atmosphereMode
                }
            }
        }
    }

    private fun <T> wrapUiFlow(
        source: kotlinx.coroutines.flow.Flow<T>,
        label: String
    ): StateFlow<UiState<T>> = source
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing $label", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load $label."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun setSoundscape(mode: SoundscapeMode) {
        _activeSoundscape.value = mode
        soundscapeEngine.setMode(mode)
        persistPreferences(soundscape = mode)
    }

    fun setAtmosphere(mode: AtmosphereMode) {
        _activeAtmosphere.value = mode
        persistPreferences(atmosphere = mode)
    }

    fun setReaderTextScale(scale: Int) {
        val clamped = scale.coerceIn(80, 140)
        _readerTextScale.value = clamped
        persistPreferences(textScale = clamped)
    }

    private fun persistPreferences(
        soundscape: SoundscapeMode = _activeSoundscape.value,
        atmosphere: AtmosphereMode = _activeAtmosphere.value,
        textScale: Int = _readerTextScale.value
    ) {
        viewModelScope.launch {
            repository.savePreferences(
                currentUserId,
                ReaderPreferences(
                    userId = currentUserId,
                    soundscape = soundscape.name,
                    defaultAtmosphere = atmosphere.name,
                    readerTextScale = textScale.toLong(),
                    autoScrollSpeed = 28L
                )
            )
        }
    }

    fun toggleBookmark(story: Story) {
        viewModelScope.launch {
            repository.updateStoryFields(
                currentUserId,
                story.id,
                mapOf("bookmarked" to !story.bookmarked)
            ).onSuccess {
                emitToast(if (!story.bookmarked) "Added to Library" else "Removed from Library")
            }.onFailure {
                emitToast("Could not update bookmark.")
            }
        }
    }

    fun toggleLike(story: Story) {
        viewModelScope.launch {
            repository.updateStoryFields(
                currentUserId,
                story.id,
                mapOf("liked" to !story.liked)
            ).onFailure { emitToast("Could not update like.") }
        }
    }

    fun updateStoryProgress(story: Story, chapter: Int) {
        val clamped = chapter.coerceIn(0, story.totalChapters.toInt().coerceAtLeast(1))
        if (clamped.toLong() == story.currentChapter) return
        viewModelScope.launch {
            repository.updateStoryFields(
                currentUserId,
                story.id,
                mapOf("currentChapter" to clamped.toLong())
            )
        }
    }

    fun saveReaderNote(story: Story, note: String) {
        viewModelScope.launch {
            repository.updateStoryFields(
                currentUserId,
                story.id,
                mapOf("readerNote" to note.trim().take(1000))
            ).onSuccess {
                emitToast("Note saved to cloud")
            }.onFailure {
                emitToast("Failed to save note.")
            }
        }
    }

    fun createStory(
        title: String,
        author: String,
        synopsis: String,
        genre: String,
        coverKey: String,
        atmosphere: AtmosphereMode,
        totalChapters: Int,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createStory(
                currentUserId,
                Story(
                    title = title,
                    author = author,
                    synopsis = synopsis,
                    genre = genre,
                    coverKey = coverKey,
                    atmosphere = atmosphere.name,
                    bookmarked = true,
                    liked = false,
                    currentChapter = 0L,
                    totalChapters = totalChapters.toLong().coerceIn(1L, 99L),
                    customStory = true,
                    readerNote = ""
                )
            ).onSuccess { id ->
                emitToast("New tale crafted!")
                onCreated(id)
            }.onFailure {
                emitToast("Please enter a valid tale title.")
            }
        }
    }

    fun deleteStory(storyId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteStory(currentUserId, storyId)
                .onSuccess {
                    emitToast("Tale removed")
                    onDeleted()
                }
                .onFailure { emitToast("Could not delete tale.") }
        }
    }

    fun saveCharacter(character: CharacterProfile, isNew: Boolean, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCharacter(currentUserId, character, isNew)
                .onSuccess { id ->
                    emitToast(if (isNew) "${character.name} added to Codex" else "${character.name} saved")
                    onSaved(id)
                }
                .onFailure { emitToast("Please enter a character name.") }
        }
    }

    fun deleteCharacter(characterId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCharacter(currentUserId, characterId)
                .onSuccess {
                    emitToast("Character removed")
                    onDeleted()
                }
                .onFailure { emitToast("Could not remove character.") }
        }
    }

    fun savePanel(panel: StoryPanel, isNew: Boolean, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.savePanel(currentUserId, panel, isNew)
                .onSuccess { id ->
                    emitToast(if (isNew) "New panel added to timeline" else "Panel saved")
                    onSaved(id)
                }
                .onFailure { emitToast("Could not save panel.") }
        }
    }

    fun deletePanel(panelId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePanel(currentUserId, panelId)
                .onSuccess {
                    emitToast("Panel deleted")
                    onDeleted()
                }
                .onFailure { emitToast("Could not delete panel.") }
        }
    }

    fun stopAudioForSignOut() {
        _activeSoundscape.value = SoundscapeMode.OFF
        soundscapeEngine.setMode(SoundscapeMode.OFF)
    }

    private fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        soundscapeEngine.release()
    }

    private companion object {
        const val TAG = "DreamtaleVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
