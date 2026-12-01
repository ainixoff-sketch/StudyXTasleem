package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TasleemRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    // ---- STUDY NOTES ----

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addNote(
        className: String,
        subject: String,
        title: String,
        content: String,
        pinned: Boolean = false
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val cleanClass = className.trim().take(40)
            val cleanSubject = subject.trim().take(40)
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(4000)
            require(cleanClass.isNotEmpty() && cleanSubject.isNotEmpty() && cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) {
                "Note fields must not be empty."
            }
            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "className" to cleanClass,
                "subject" to cleanSubject,
                "title" to cleanTitle,
                "content" to cleanContent,
                "pinned" to pinned,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNotePinned(noteId: String, pinned: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- STUDY TASKS ----

    fun observeTasks(userId: String): Flow<List<StudyTask>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            db.collection("users").document(userId).collection("tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addTask(title: String, subject: String, priority: TaskPriority): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSubject = subject.trim().ifBlank { "General" }.take(40)
            require(cleanTitle.isNotEmpty()) { "Task title must not be empty." }
            val docRef = db.collection("users").document(uid).collection("tasks").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "priority" to priority.name,
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- FLASHCARDS ----

    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val path = "users/$userId/flashcards"
        emitAll(
            db.collection("users").document(userId).collection("flashcards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Flashcard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addFlashcard(subject: String, front: String, back: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().ifBlank { "General" }.take(40)
            val cleanFront = front.trim().take(300)
            val cleanBack = back.trim().take(500)
            require(cleanFront.isNotEmpty() && cleanBack.isNotEmpty()) {
                "Flashcard question and answer are required."
            }
            val docRef = db.collection("users").document(uid).collection("flashcards").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to cleanSubject,
                "front" to cleanFront,
                "back" to cleanBack,
                "mastered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFlashcardMastered(cardId: String, mastered: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            require(cardId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("flashcards").document(cardId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "mastered" to mastered,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(cardId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            require(cardId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("flashcards").document(cardId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- GAME & QUIZ HIGH SCORES ----

    fun observeGameScores(userId: String): Flow<List<GameScore>> = flow {
        val path = "users/$userId/game_scores"
        emitAll(
            db.collection("users").document(userId).collection("game_scores")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GameScore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordGameScore(gameKey: String, score: Long): Result<Unit> {
        val safeKey = gameKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(40)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/game_scores/$safeKey"
        return try {
            val uid = requireUserId()
            require(safeKey.isNotBlank() && score >= 0L)
            val docRef = db.collection("users").document(uid).collection("game_scores").document(safeKey)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "gameKey" to safeKey,
                    "highScore" to score.coerceAtMost(100_000_000L),
                    "gamesPlayed" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val currentBest = snapshot.getLong("highScore") ?: 0L
                val nextBest = maxOf(currentBest, score).coerceAtMost(100_000_000L)
                docRef.update(
                    mapOf(
                        "highScore" to nextBest,
                        "gamesPlayed" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ---- CLASS MANAGER COURSES ----

    fun observeClasses(userId: String): Flow<List<CourseClass>> = flow {
        val path = "users/$userId/classes"
        emitAll(
            db.collection("users").document(userId).collection("classes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CourseClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCourseClass(
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes"
        return try {
            val uid = requireUserId()
            val cleanName = courseName.trim().take(80)
            val cleanCode = courseCode.trim().take(24)
            val cleanProfessor = professorName.trim().take(80)
            val cleanRoom = roomLocation.trim().take(60)
            val validDays = daysOfWeek.filter { it in VALID_WEEK_DAYS }.distinct().take(7)
            val cleanStart = startTime.trim().take(20)
            val cleanEnd = endTime.trim().take(20)

            require(cleanName.isNotEmpty() && cleanProfessor.isNotEmpty() && cleanRoom.isNotEmpty()) {
                "Course name, professor name, and room location are required."
            }
            require(validDays.isNotEmpty()) {
                "Select at least one day of the week."
            }
            require(cleanStart.isNotEmpty() && cleanEnd.isNotEmpty()) {
                "Start and end times are required."
            }

            val docRef = db.collection("users").document(uid).collection("classes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "courseName" to cleanName,
                "courseCode" to cleanCode,
                "professorName" to cleanProfessor,
                "roomLocation" to cleanRoom,
                "daysOfWeek" to validDays,
                "startTime" to cleanStart,
                "endTime" to cleanEnd,
                "colorTag" to colorTag.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCourseClass(
        classId: String,
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes/$classId"
        return try {
            val uid = requireUserId()
            require(classId.isNotBlank())
            val cleanName = courseName.trim().take(80)
            val cleanCode = courseCode.trim().take(24)
            val cleanProfessor = professorName.trim().take(80)
            val cleanRoom = roomLocation.trim().take(60)
            val validDays = daysOfWeek.filter { it in VALID_WEEK_DAYS }.distinct().take(7)
            val cleanStart = startTime.trim().take(20)
            val cleanEnd = endTime.trim().take(20)

            require(cleanName.isNotEmpty() && cleanProfessor.isNotEmpty() && cleanRoom.isNotEmpty()) {
                "Course name, professor name, and room location are required."
            }
            require(validDays.isNotEmpty()) {
                "Select at least one day of the week."
            }
            require(cleanStart.isNotEmpty() && cleanEnd.isNotEmpty()) {
                "Start and end times are required."
            }

            val docRef = db.collection("users").document(uid).collection("classes").document(classId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "courseName" to cleanName,
                    "courseCode" to cleanCode,
                    "professorName" to cleanProfessor,
                    "roomLocation" to cleanRoom,
                    "daysOfWeek" to validDays,
                    "startTime" to cleanStart,
                    "endTime" to cleanEnd,
                    "colorTag" to colorTag.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCourseClass(classId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes/$classId"
        return try {
            val uid = requireUserId()
            require(classId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("classes").document(classId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        val VALID_WEEK_DAYS = setOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
}
