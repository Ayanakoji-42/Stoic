package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "learning_sessions",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["day_number"],
            childColumns = ["day_number"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["day_number"]),
        Index(value = ["occurred_at_epoch_millis"]),
        Index(value = ["session_type"]),
    ],
)
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "day_number")
    val dayNumber: Int,
    @ColumnInfo(name = "lesson_title")
    val lessonTitle: String,
    @ColumnInfo(name = "session_type")
    val sessionType: String,
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int = 0,
    @ColumnInfo(name = "occurred_at_epoch_millis")
    val occurredAtEpochMillis: Long,
)
