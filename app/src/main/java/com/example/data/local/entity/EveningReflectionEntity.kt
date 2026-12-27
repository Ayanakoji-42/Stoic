package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "evening_reflections",
    indices = [
        Index(value = ["date_epoch_day"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class EveningReflectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "date_epoch_day")
    val dateEpochDay: Long,
    @ColumnInfo(name = "handled_well")
    val handledWell: String,
    @ColumnInfo(name = "approach_more_wisely")
    val approachMoreWisely: String,
    @ColumnInfo(name = "principle_carried_forward")
    val principleCarriedForward: String,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
