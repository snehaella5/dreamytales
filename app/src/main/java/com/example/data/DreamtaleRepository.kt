package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DreamtaleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun requireMatches(userId: String): String {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user access." }
        return uid
    }

    private fun <T> safeSnapshotFlow(
        userId: String,
        path: String,
        op: OperationType,
        flowProvider: () -> Flow<T>
    ): Flow<T> = flow {
        requireMatches(userId)
        emitAll(
            flowProvider().catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, op, path)
                }
                throw error
            }
        )
    }

    fun observeStories(userId: String): Flow<List<Story>> =
        safeSnapshotFlow(userId, "users/$userId/stories", OperationType.LIST) {
            db.collection("users").document(userId).collection("stories")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Story::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        }

    fun observeCharacters(userId: String): Flow<List<CharacterProfile>> =
        safeSnapshotFlow(userId, "users/$userId/characters", OperationType.LIST) {
            db.collection("users").document(userId).collection("characters")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CharacterProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
        }

    fun observePanels(userId: String): Flow<List<StoryPanel>> =
        safeSnapshotFlow(userId, "users/$userId/panels", OperationType.LIST) {
            db.collection("users").document(userId).collection("panels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoryPanel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.orderIndex }
                }
        }

    fun observePreferences(userId: String): Flow<ReaderPreferences> =
        safeSnapshotFlow(userId, "users/$userId/preferences/settings", OperationType.GET) {
            db.collection("users").document(userId).collection("preferences").document("settings")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            ReaderPreferences::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: ReaderPreferences(userId = userId)
                    } else {
                        ReaderPreferences(userId = userId)
                    }
                }
        }

    suspend fun seedStarterDataIfEmpty(userId: String): Result<Unit> = runMutation(
        userId = userId,
        op = OperationType.WRITE,
        path = "users/$userId"
    ) {
        val userRef = db.collection("users").document(userId)
        val existingStories = userRef.collection("stories").limit(1).get().await()
        if (existingStories.isEmpty) {
            val batch = db.batch()
            DreamtaleCatalog.starterStories.forEach { story ->
                batch.set(
                    userRef.collection("stories").document(story.id),
                    storyCreatePayload(userId, story)
                )
            }
            val existingChars = userRef.collection("characters").limit(1).get().await()
            if (existingChars.isEmpty) {
                DreamtaleCatalog.starterCharacters.forEach { character ->
                    batch.set(
                        userRef.collection("characters").document(character.id),
                        characterCreatePayload(userId, character)
                    )
                }
            }
            val existingPanels = userRef.collection("panels").limit(1).get().await()
            if (existingPanels.isEmpty) {
                DreamtaleCatalog.starterPanels.forEach { panel ->
                    batch.set(
                        userRef.collection("panels").document(panel.id),
                        panelCreatePayload(userId, panel)
                    )
                }
            }
            batch.set(
                userRef.collection("preferences").document("settings"),
                mapOf(
                    "userId" to userId,
                    "soundscape" to SoundscapeMode.OFF.name,
                    "defaultAtmosphere" to AtmosphereMode.STARLIGHT.name,
                    "readerTextScale" to 100L,
                    "autoScrollSpeed" to 28L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
    }

    suspend fun createStory(userId: String, story: Story): Result<String> {
        var docPath = "users/$userId/stories"
        return try {
            val uid = requireMatches(userId)
            val safeTitle = story.title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Story title cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("stories").document()
            docPath = docRef.path
            docRef.set(storyCreatePayload(uid, story.copy(title = safeTitle))).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStoryFields(
        userId: String,
        storyId: String,
        updates: Map<String, Any>
    ): Result<Unit> = runMutation(userId, OperationType.UPDATE, "users/$userId/stories/$storyId") {
        require(storyId.isNotBlank()) { "Story ID required." }
        val payload = updates.toMutableMap().apply {
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("users").document(userId).collection("stories").document(storyId)
            .update(payload).await()
    }

    suspend fun deleteStory(userId: String, storyId: String): Result<Unit> =
        runMutation(userId, OperationType.DELETE, "users/$userId/stories/$storyId") {
            require(storyId.isNotBlank()) { "Story ID required." }
            db.collection("users").document(userId).collection("stories").document(storyId)
                .delete().await()
        }

    suspend fun saveCharacter(userId: String, character: CharacterProfile, isNew: Boolean): Result<String> {
        var docPath = "users/$userId/characters/${character.id}"
        return try {
            val uid = requireMatches(userId)
            val safeName = character.name.trim().take(80)
            require(safeName.isNotEmpty()) { "Character name cannot be empty." }
            val sanitized = character.copy(
                name = safeName,
                title = character.title.trim().take(80),
                realm = character.realm.trim().take(80),
                birthday = character.birthday.trim().take(40),
                age = character.age.coerceIn(0L, 9999L),
                hairColorHex = normalizeHex(character.hairColorHex, "#9013FE"),
                accentColorHex = normalizeHex(character.accentColorHex, "#5CE1E6"),
                hairStyles = sanitizeChips(character.hairStyles),
                flaws = sanitizeChips(character.flaws),
                habits = sanitizeChips(character.habits),
                jewelry = sanitizeChips(character.jewelry),
                competence = character.competence.coerceIn(0L, 100L),
                drive = character.drive.coerceIn(0L, 100L),
                passion = character.passion.coerceIn(0L, 100L),
                agreeableness = character.agreeableness.coerceIn(0L, 100L),
                mystery = character.mystery.coerceIn(0L, 100L),
                backstory = character.backstory.trim().take(2000)
            )
            val colRef = db.collection("users").document(uid).collection("characters")
            val docRef = if (isNew || character.id.isBlank()) colRef.document() else colRef.document(character.id)
            docPath = docRef.path
            if (isNew || character.id.isBlank()) {
                docRef.set(characterCreatePayload(uid, sanitized)).await()
            } else {
                docRef.update(characterUpdatePayload(sanitized)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCharacter(userId: String, characterId: String): Result<Unit> =
        runMutation(userId, OperationType.DELETE, "users/$userId/characters/$characterId") {
            require(characterId.isNotBlank()) { "Character ID required." }
            db.collection("users").document(userId).collection("characters").document(characterId)
                .delete().await()
        }

    suspend fun savePanel(userId: String, panel: StoryPanel, isNew: Boolean): Result<String> {
        var docPath = "users/$userId/panels/${panel.id}"
        return try {
            val uid = requireMatches(userId)
            val safeStoryId = panel.storyId.trim().ifBlank { "story_lanterns" }.take(128)
            val sanitized = panel.copy(
                storyId = safeStoryId,
                orderIndex = panel.orderIndex.coerceIn(0L, 500L),
                dialogue = panel.dialogue.trim().take(400),
                speakerName = panel.speakerName.trim().take(80),
                caption = panel.caption.trim().take(240),
                moodColorHex = normalizeHex(panel.moodColorHex, "#A78BFA")
            )
            val colRef = db.collection("users").document(uid).collection("panels")
            val docRef = if (isNew || panel.id.isBlank()) colRef.document() else colRef.document(panel.id)
            docPath = docRef.path
            if (isNew || panel.id.isBlank()) {
                docRef.set(panelCreatePayload(uid, sanitized)).await()
            } else {
                docRef.update(panelUpdatePayload(sanitized)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePanel(userId: String, panelId: String): Result<Unit> =
        runMutation(userId, OperationType.DELETE, "users/$userId/panels/$panelId") {
            require(panelId.isNotBlank()) { "Panel ID required." }
            db.collection("users").document(userId).collection("panels").document(panelId)
                .delete().await()
        }

    suspend fun savePreferences(userId: String, prefs: ReaderPreferences): Result<Unit> =
        runMutation(userId, OperationType.WRITE, "users/$userId/preferences/settings") {
            val ref = db.collection("users").document(userId).collection("preferences").document("settings")
            val payload = mapOf(
                "userId" to userId,
                "soundscape" to prefs.soundscapeMode.name,
                "defaultAtmosphere" to prefs.atmosphereMode.name,
                "readerTextScale" to prefs.readerTextScale.coerceIn(80L, 140L),
                "autoScrollSpeed" to prefs.autoScrollSpeed.coerceIn(0L, 100L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
        }

    private suspend fun runMutation(
        userId: String,
        op: OperationType,
        path: String,
        block: suspend () -> Unit
    ): Result<Unit> = try {
        requireMatches(userId)
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    private fun normalizeHex(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        return if (Regex("^#[0-9a-fA-F]{6,8}$").matches(trimmed)) trimmed else fallback
    }

    private fun sanitizeChips(chips: List<String>): List<String> =
        chips.map { it.trim().take(40) }.filter { it.isNotEmpty() }.distinct().take(8)

    private fun storyCreatePayload(userId: String, story: Story): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to story.title.trim().take(120).ifEmpty { "Untitled Tale" },
        "author" to story.author.trim().take(80).ifEmpty { "Dreamer" },
        "synopsis" to story.synopsis.trim().take(1200),
        "genre" to story.genre.trim().take(40).ifEmpty { "Fantasy" },
        "coverKey" to story.coverKey.trim().take(60).ifEmpty { "hero_lantern_city" },
        "atmosphere" to story.atmosphereMode.name,
        "bookmarked" to story.bookmarked,
        "liked" to story.liked,
        "currentChapter" to story.currentChapter.coerceIn(0L, 999L),
        "totalChapters" to story.totalChapters.coerceIn(1L, 999L),
        "customStory" to story.customStory,
        "readerNote" to story.readerNote.trim().take(1000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun characterCreatePayload(userId: String, c: CharacterProfile): Map<String, Any> =
        characterUpdatePayload(c) + mapOf(
            "userId" to userId,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun characterUpdatePayload(c: CharacterProfile): Map<String, Any> = mapOf(
        "name" to c.name.trim().take(80).ifEmpty { "Unnamed" },
        "title" to c.title.trim().take(80),
        "realm" to c.realm.trim().take(80),
        "age" to c.age.coerceIn(0L, 9999L),
        "birthday" to c.birthday.trim().take(40),
        "portraitKey" to c.portraitKey.trim().take(60).ifEmpty { "portrait_jenna" },
        "hairColorHex" to normalizeHex(c.hairColorHex, "#9013FE"),
        "accentColorHex" to normalizeHex(c.accentColorHex, "#5CE1E6"),
        "hairStyles" to sanitizeChips(c.hairStyles),
        "flaws" to sanitizeChips(c.flaws),
        "habits" to sanitizeChips(c.habits),
        "jewelry" to sanitizeChips(c.jewelry),
        "competence" to c.competence.coerceIn(0L, 100L),
        "drive" to c.drive.coerceIn(0L, 100L),
        "passion" to c.passion.coerceIn(0L, 100L),
        "agreeableness" to c.agreeableness.coerceIn(0L, 100L),
        "mystery" to c.mystery.coerceIn(0L, 100L),
        "backstory" to c.backstory.trim().take(2000),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun panelCreatePayload(userId: String, p: StoryPanel): Map<String, Any> =
        panelUpdatePayload(p) + mapOf(
            "userId" to userId,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun panelUpdatePayload(p: StoryPanel): Map<String, Any> = mapOf(
        "storyId" to p.storyId.trim().take(128).ifEmpty { "story_lanterns" },
        "orderIndex" to p.orderIndex.coerceIn(0L, 500L),
        "layoutType" to p.layout.name,
        "backdropKey" to p.backdropKey.trim().take(60).ifEmpty { "hero_lantern_city" },
        "atmosphere" to p.atmosphereMode.name,
        "bubbleShape" to p.bubble.name,
        "bubbleAnchor" to p.anchor.name,
        "dialogue" to p.dialogue.trim().take(400),
        "speakerName" to p.speakerName.trim().take(80),
        "moodColorHex" to normalizeHex(p.moodColorHex, "#A78BFA"),
        "caption" to p.caption.trim().take(240),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
