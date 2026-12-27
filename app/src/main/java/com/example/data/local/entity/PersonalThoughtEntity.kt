package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "personal_thoughts",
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
        Index(value = ["created_at_epoch_millis"]),
    ],
)
data class PersonalThoughtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "day_number")
    val dayNumber: Int,
    @ColumnInfo(name = "lesson_title")
    val lessonTitle: String,
    @ColumnInfo(name = "prompt")
    val prompt: String,
    @ColumnInfo(name = "content")
    val content: String,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
)
