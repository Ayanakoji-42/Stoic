package com.example.domain.model

enum class ConsistencyRange(val label: String) {
    WEEK("Weekly"),
    MONTH("Monthly"),
    YEAR("Yearly")
}

data class ConsistencyPoint(
    val label: String,
    val value: Float,
    val count: Int
)

data class ProgressSummary(
    val completedCount: Int = 0,
    val revisitedCount: Int = 0,
    val savedCount: Int = 0,
    val thoughtsCount: Int = 0,
    val listeningMinutesTotal: Int = 0,
    val listeningSessionsCount: Int = 0,
    val eveningReflectionsCount: Int = 0,
    val totalLessons: Int = 366,
    val weekSeries: List<ConsistencyPoint> = emptyList(),
    val monthSeries: List<ConsistencyPoint> = emptyList(),
    val yearSeries: List<ConsistencyPoint> = emptyList(),
    val recentSessions: List<LearningSession> = emptyList()
)
