package com.example.domain.model

enum class ContentStatus(val label: String) {
    AUTHORED("Authored"),
    STAGE_ONE_PREVIEW("Stage 1 Preview"),
    INDEX_ONLY("Index Only");

    companion object {
        fun fromKey(key: String): ContentStatus =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: INDEX_ONLY
    }
}

data class Lesson(
    val dayNumber: Int,
    val monthNumber: Int,
    val dayOfMonth: Int,
    val monthName: String,
    val monthTheme: String,
    val dateKey: String,
    val discipline: Discipline,
    val title: String,
    val concept: VirtueConcept,
    val principleStatement: String,
    val sourceReference: String,
    val essence: String,
    val lifeInPractice: String,
    val stoicResponse: String,
    val takeItForward: String,
    val actionQuestion: String,
    val deeperExplanation: String? = null,
    val audioRef: String? = null,
    val audioDurationSeconds: Int = 0,
    val contentStatus: ContentStatus = ContentStatus.INDEX_ONLY,
    val isCompleted: Boolean = false,
    val isSaved: Boolean = false,
    val isRevisit: Boolean = false,
    val isPrincipleSaved: Boolean = false,
    val lastOpenedEpochMillis: Long? = null,
    val completedEpochMillis: Long? = null
) {
    val formattedDate: String
        get() = "$monthName $dayOfMonth"

    val hasAudioStream: Boolean
        get() = !audioRef.isNullOrBlank() &&
            (audioRef.startsWith("http") || audioRef.startsWith("content://") || audioRef.startsWith("asset://") || audioRef.startsWith("file://"))
}
