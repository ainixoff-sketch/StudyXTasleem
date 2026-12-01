package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val className: String = "Class 10",
    val subject: String = "Mathematics",
    val title: String = "",
    val content: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TaskPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromRaw(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "General",
    val priority: String = TaskPriority.MEDIUM.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun priorityEnum(): TaskPriority = TaskPriority.fromRaw(priority)
}

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val front: String = "",
    val back: String = "",
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameKey: String = "",
    val highScore: Long = 0L,
    val gamesPlayed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class CourseColorTag(val label: String, val hex: Long) {
    CYAN("Cyan", 0xFF00E5FF),
    EMERALD("Emerald", 0xFF00E676),
    GOLD("Gold", 0xFFFFB300),
    VIOLET("Violet", 0xFF9D4EDD);

    companion object {
        fun fromRaw(raw: String?): CourseColorTag =
            entries.firstOrNull { it.name == raw } ?: CYAN
    }
}

@Keep
@IgnoreExtraProperties
data class CourseClass(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseName: String = "",
    val courseCode: String = "",
    val professorName: String = "",
    val roomLocation: String = "",
    val daysOfWeek: List<String> = emptyList(),
    val startTime: String = "",
    val endTime: String = "",
    val colorTag: String = CourseColorTag.CYAN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun colorTagEnum(): CourseColorTag = CourseColorTag.fromRaw(colorTag)
}

// Curriculum & Reference UI Models
data class ClassTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val subjects: List<SubjectModule>
)

data class SubjectModule(
    val id: String,
    val name: String,
    val tagline: String,
    val accentHex: Long,
    val chapters: List<StudyChapter>
)

data class StudyChapter(
    val id: String,
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val formulas: List<String>,
    val quiz: List<QuizQuestion>
)

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ChemicalElement(
    val atomicNumber: Int,
    val symbol: String,
    val name: String,
    val atomicMass: String,
    val category: String,
    val shellConfig: String,
    val summary: String
)

data class FormulaItem(
    val category: String,
    val title: String,
    val expression: String,
    val notes: String
)
