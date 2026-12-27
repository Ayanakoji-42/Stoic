package com.example.scheduling

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Abstraction for scheduling morning preparation and evening review reminders.
 * Stage 2 will bind this contract to WorkManager / AlarmManager with runtime notification consent.
 */
interface PracticeReminderScheduler {
    val activeSchedule: StateFlow<ReminderSchedule?>
    val isSchedulingActive: Boolean

    fun applySchedule(schedule: ReminderSchedule)
    fun clearAll()
}

/**
 * Stage 1 placeholder implementation that retains the user's preferred schedule in memory
 * without registering system alarms or firing background notifications.
 */
class StageOneReminderScheduler : PracticeReminderScheduler {
    private val _activeSchedule = MutableStateFlow<ReminderSchedule?>(null)
    override val activeSchedule: StateFlow<ReminderSchedule?> = _activeSchedule.asStateFlow()

    override val isSchedulingActive: Boolean = false

    override fun applySchedule(schedule: ReminderSchedule) {
        _activeSchedule.value = schedule
    }

    override fun clearAll() {
        _activeSchedule.value = null
    }
}
