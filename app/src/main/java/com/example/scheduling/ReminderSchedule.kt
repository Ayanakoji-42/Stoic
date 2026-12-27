package com.example.scheduling

data class ReminderSchedule(
    val morningHour: Int,
    val morningMinute: Int,
    val morningEnabled: Boolean,
    val eveningHour: Int,
    val eveningMinute: Int,
    val eveningEnabled: Boolean,
    val notificationsEnabled: Boolean,
)
