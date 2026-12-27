package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_principles",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["day_number"],
            childColumns = ["day_number"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["day_number"], unique = true),
        Index(value = ["saved_at_epoch_millis"]),
    ],
)
data class SavedPrincipleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "day_number")
    val dayNumber: Int,
    @ColumnInfo(name = "lesson_title")
    val lessonTitle: String,
    @ColumnInfo(name = "principle_statement")
    val principleStatement: String,
    @ColumnInfo(name = "source_reference")
    val sourceReference: String,
    @ColumnInfo(name = "concept")
    val concept: String,
    @ColumnInfo(name = "saved_at_epoch_millis")
    val savedAtEpochMillis: Long,
)
