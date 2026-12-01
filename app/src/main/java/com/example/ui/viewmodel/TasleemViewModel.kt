package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.TasleemRepository
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TasleemViewModel(
    private val repository: TasleemRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val notesState: StateFlow<UiState<List<StudyNote>>> = repository.observeNotes(currentUserId)
        .map<List<StudyNote>, UiState<List<StudyNote>>> { list ->
            val sorted = list.sortedWith(
                compareByDescending<StudyNote> { it.pinned }
                    .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing notes", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load study notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val tasksState: StateFlow<UiState<List<StudyTask>>> = repository.observeTasks(currentUserId)
        .map<List<StudyTask>, UiState<List<StudyTask>>> { list ->
            val sorted = list.sortedWith(
                compareBy<StudyTask> { it.completed }
                    .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing tasks", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load study tasks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> = repository.observeFlashcards(currentUserId)
        .map<List<Flashcard>, UiState<List<Flashcard>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing flashcards", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load flashcards"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val gameScoresState: StateFlow<UiState<List<GameScore>>> = repository.observeGameScores(currentUserId)
        .map<List<GameScore>, UiState<List<GameScore>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing game scores", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load scores"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val classesState: StateFlow<UiState<List<CourseClass>>> = repository.observeClasses(currentUserId)
        .map<List<CourseClass>, UiState<List<CourseClass>>> { list ->
            val sorted = list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing classes", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load course schedule"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    fun addNote(className: String, subject: String, title: String, content: String) {
        viewModelScope.launch {
            repository.addNote(className, subject, title, content)
                .onSuccess { _events.tryEmit("Note saved to Tasleem Cloud") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save note") }
        }
    }

    fun toggleNotePinned(note: StudyNote) {
        viewModelScope.launch {
            repository.toggleNotePinned(note.id, !note.pinned)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _events.tryEmit("Note deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addTask(title: String, subject: String, priority: TaskPriority) {
        viewModelScope.launch {
            repository.addTask(title, subject, priority)
                .onSuccess { _events.tryEmit("Task added to planner") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add task") }
        }
    }

    fun toggleTask(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addFlashcard(subject: String, front: String, back: String) {
        viewModelScope.launch {
            repository.addFlashcard(subject, front, back)
                .onSuccess { _events.tryEmit("Flashcard added") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add flashcard") }
        }
    }

    fun toggleFlashcardMastered(card: Flashcard) {
        viewModelScope.launch {
            repository.toggleFlashcardMastered(card.id, !card.mastered)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(cardId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun recordScore(gameKey: String, score: Long) {
        viewModelScope.launch {
            repository.recordGameScore(gameKey, score)
                .onFailure { Log.w(TAG, "Score sync failed", it) }
        }
    }

    fun addCourseClass(
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ) {
        viewModelScope.launch {
            repository.addCourseClass(
                courseName = courseName,
                courseCode = courseCode,
                professorName = professorName,
                roomLocation = roomLocation,
                daysOfWeek = daysOfWeek,
                startTime = startTime,
                endTime = endTime,
                colorTag = colorTag
            )
                .onSuccess { _events.tryEmit("Course added to schedule") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save course") }
        }
    }

    fun updateCourseClass(
        classId: String,
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ) {
        viewModelScope.launch {
            repository.updateCourseClass(
                classId = classId,
                courseName = courseName,
                courseCode = courseCode,
                professorName = professorName,
                roomLocation = roomLocation,
                daysOfWeek = daysOfWeek,
                startTime = startTime,
                endTime = endTime,
                colorTag = colorTag
            )
                .onSuccess { _events.tryEmit("Course schedule updated") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not update course") }
        }
    }

    fun deleteCourseClass(classId: String) {
        viewModelScope.launch {
            repository.deleteCourseClass(classId)
                .onSuccess { _events.tryEmit("Course removed from schedule") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    private companion object {
        const val TAG = "TasleemVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
