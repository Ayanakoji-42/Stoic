package com.example.domain.model

data class PersonalThought(
    val id: Long,
    val dayNumber: Int,
    val lessonTitle: String,
    val dateLabel: String,
    val body: String,
    val createdEpochMillis: Long,
    val updatedEpochMillis: Long
)

data class SavedPrinciple(
    val id: Long,
    val dayNumber: Int,
    val lessonTitle: String,
    val principleStatement: String,
    val sourceReference: String,
    val concept: VirtueConcept,
    val savedEpochMillis: Long
)

data class EveningReflection(
    val id: Long,
    val dateEpochDay: Long,
    val dateLabel: String,
    val handledWell: String,
    val approachMoreWisely: String,
    val principleCarriedForward: String,
    val createdEpochMillis: Long
)

data class LearningSession(
    val id: Long,
    val dayNumber: Int,
    val lessonTitle: String,
    val sessionType: SessionType,
    val timestampEpochMillis: Long
)

enum class SessionType(val label: String) {
    READ("Read"),
    COMPLETED("Completed"),
    REVISITED("Revisited"),
    REFLECTED("Reflected"),
    AUDIO_ATTEMPTED("Audio"),
    AUDIO_LISTENED("Listened"),
    EVENING_EXAMINATION("Evening review");

    companion object {
        fun fromStored(value: String): SessionType =
            entries.firstOrNull { it.name == value } ?: READ
    }
}
