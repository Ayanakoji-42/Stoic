package com.example.data.repository

import com.example.data.local.dao.StoicDao
import com.example.data.local.entity.LearningSessionEntity
import com.example.domain.model.ConsistencyPoint
import com.example.domain.model.LearningSession
import com.example.domain.model.ProgressSummary
import com.example.domain.model.SessionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ProgressRepository(
    private val dao: StoicDao
) {
    fun observeProgressSummary(): Flow<ProgressSummary> = combine(
        dao.observeCompletedCount(),
        dao.observeRevisitCount(),
        dao.observeSavedCount(),
        dao.observeThoughtsCount(),
        dao.observeAllSessions()
    ) { completed, revisited, saved, thoughts, sessions ->
        val domainSessions = sessions.map { it.toDomain() }
        ProgressSummary(
            completedCount = completed,
            revisitedCount = revisited,
            savedCount = saved,
            thoughtsCount = thoughts,
            totalLessons = 366,
            weekSeries = buildWeekSeries(sessions),
            monthSeries = buildMonthSeries(sessions),
            yearSeries = buildYearSeries(sessions),
            recentSessions = domainSessions.take(15)
        )
    }

    private fun LearningSessionEntity.toDomain(): LearningSession {
        val parsedType = SessionType.entries.firstOrNull { it.name == sessionType } ?: SessionType.READ
        return LearningSession(
            id = id,
            dayNumber = dayNumber,
            lessonTitle = lessonTitle,
            sessionType = parsedType,
            timestampEpochMillis = occurredAtEpochMillis
        )
    }

    private fun buildWeekSeries(sessions: List<LearningSessionEntity>): List<ConsistencyPoint> {
        val labelFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val counts = MutableList(7) { 0 }
        val labels = MutableList(7) { "" }

        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val dayMs = 24L * 60L * 60L * 1000L
        val cal = Calendar.getInstance()

        for (i in 0..6) {
            val offsetDays = 6 - i
            val dayStart = todayStart - offsetDays * dayMs
            cal.timeInMillis = dayStart
            labels[i] = labelFmt.format(Date(dayStart)).take(3)
        }

        sessions.forEach { session ->
            val sessionDayStart = startOfDayMillis(session.occurredAtEpochMillis)
            val diffDays = ((todayStart - sessionDayStart) / dayMs).toInt()
            if (diffDays in 0..6) {
                counts[6 - diffDays]++
            }
        }

        val maxCount = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
        return counts.mapIndexed { index, count ->
            ConsistencyPoint(
                label = labels[index],
                value = count.toFloat() / maxCount.toFloat(),
                count = count
            )
        }
    }

    private fun buildMonthSeries(sessions: List<LearningSessionEntity>): List<ConsistencyPoint> {
        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val dayMs = 24L * 60L * 60L * 1000L
        val weekMs = 7L * dayMs
        val counts = MutableList(4) { 0 }
        val labels = listOf("Wk 1", "Wk 2", "Wk 3", "Wk 4")

        sessions.forEach { session ->
            val ageMs = todayStart + dayMs - session.occurredAtEpochMillis
            if (ageMs >= 0L) {
                val weekBucketFromEnd = (ageMs / weekMs).toInt()
                if (weekBucketFromEnd in 0..3) {
                    counts[3 - weekBucketFromEnd]++
                }
            }
        }

        val maxCount = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
        return counts.mapIndexed { index, count ->
            ConsistencyPoint(
                label = labels[index],
                value = count.toFloat() / maxCount.toFloat(),
                count = count
            )
        }
    }

    private fun buildYearSeries(sessions: List<LearningSessionEntity>): List<ConsistencyPoint> {
        val monthFmt = SimpleDateFormat("MMM", Locale.getDefault())
        val nowCal = Calendar.getInstance()
        val currentYear = nowCal.get(Calendar.YEAR)
        val currentMonth = nowCal.get(Calendar.MONTH)

        val keys = ArrayList<Pair<Int, Int>>(12)
        val labels = ArrayList<String>(12)
        for (i in 11 downTo 0) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.YEAR, currentYear)
                set(Calendar.MONTH, currentMonth)
                add(Calendar.MONTH, -i)
            }
            keys.add(cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH))
            labels.add(monthFmt.format(cal.time).take(1))
        }

        val counts = MutableList(12) { 0 }
        val sessionCal = Calendar.getInstance()
        sessions.forEach { session ->
            sessionCal.timeInMillis = session.occurredAtEpochMillis
            val key = sessionCal.get(Calendar.YEAR) to sessionCal.get(Calendar.MONTH)
            val idx = keys.indexOf(key)
            if (idx >= 0) {
                counts[idx]++
            }
        }

        val maxCount = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
        return counts.mapIndexed { index, count ->
            ConsistencyPoint(
                label = labels[index],
                value = count.toFloat() / maxCount.toFloat(),
                count = count
            )
        }
    }

    private fun startOfDayMillis(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
