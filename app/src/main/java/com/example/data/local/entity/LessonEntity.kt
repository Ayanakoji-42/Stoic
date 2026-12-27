package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    indices = [
        Index(value = ["date_key"], unique = true),
        Index(value = ["discipline"]),
        Index(value = ["month_number"]),
        Index(value = ["concept"]),
    ],
)
data class LessonEntity(
    @PrimaryKey
    @ColumnInfo(name = "day_number")
    val dayNumber: Int,
    @ColumnInfo(name = "month_number")
    val monthNumber: Int,
    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int,
    @ColumnInfo(name = "month_name")
    val monthName: String,
    @ColumnInfo(name = "month_theme")
    val monthTheme: String,
    @ColumnInfo(name = "date_key")
    val dateKey: String,
    @ColumnInfo(name = "discipline")
    val discipline: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "concept")
    val concept: String,
    @ColumnInfo(name = "principle_statement")
    val principleStatement: String,
    @ColumnInfo(name = "source_reference")
    val sourceReference: String,
    @ColumnInfo(name = "essence")
    val essence: String,
    @ColumnInfo(name = "life_in_practice")
    val lifeInPractice: String,
    @ColumnInfo(name = "stoic_response")
    val stoicResponse: String,
    @ColumnInfo(name = "take_it_forward")
    val takeItForward: String,
    @ColumnInfo(name = "action_question")
    val actionQuestion: String,
    @ColumnInfo(name = "deeper_explanation")
    val deeperExplanation: String? = null,
    @ColumnInfo(name = "audio_ref")
    val audioRef: String? = null,
    @ColumnInfo(name = "audio_duration_seconds")
    val audioDurationSeconds: Int = 0,
    @ColumnInfo(name = "content_status")
    val contentStatus: String = "INDEX_ONLY",
)
