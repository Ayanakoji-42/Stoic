package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "lesson_progress",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["day_number"],
            childColumns = ["day_number"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LessonProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "day_number")
    val dayNumber: Int,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "is_saved")
    val isSaved: Boolean = false,
    @ColumnInfo(name = "is_revisit")
    val isRevisit: Boolean = false,
    @ColumnInfo(name = "is_principle_saved")
    val isPrincipleSaved: Boolean = false,
    @ColumnInfo(name = "last_opened_epoch_millis")
    val lastOpenedEpochMillis: Long? = null,
    @ColumnInfo(name = "completed_epoch_millis")
    val completedEpochMillis: Long? = null,
)
