package com.example.data.repository

import com.example.data.local.dao.LessonWithProgressRow
import com.example.data.local.dao.StoicDao
import com.example.data.local.entity.LearningSessionEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.PersonalThoughtEntity
import com.example.data.local.entity.SavedPrincipleEntity
import com.example.data.seed.LessonIndexSeed
import com.example.domain.model.ContentStatus
import com.example.domain.model.Discipline
import com.example.domain.model.Lesson
import com.example.domain.model.PersonalThought
import com.example.domain.model.SavedPrinciple
import com.example.domain.model.SessionType
import com.example.domain.model.VirtueConcept
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LessonRepository(
    private val dao: StoicDao
) {
    private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    suspend fun ensureSeeded() {
        // Seed only when empty so user progress and thoughts are never cascade-deleted.
        if (dao.getLessonCount() == 0) {
            dao.insertLessons(LessonIndexSeed.buildAll366())
        }
    }

    fun observeAllLessons(): Flow<List<Lesson>> =
        dao.observeAllLessonsWithProgress().map { rows -> rows.map { it.toDomain() } }

    fun observeLesson(dayNumber: Int): Flow<Lesson?> =
        dao.observeLessonWithProgress(dayNumber).map { it?.toDomain() }

    fun observeSavedLessons(): Flow<List<Lesson>> =
        dao.observeSavedLessons().map { rows -> rows.map { it.toDomain() } }

    fun observeRevisitLessons(): Flow<List<Lesson>> =
        dao.observeRevisitLessons().map { rows -> rows.map { it.toDomain() } }

    fun observeAllThoughts(): Flow<List<PersonalThought>> =
        dao.observeAllThoughts().map { rows -> rows.map { it.toDomain() } }

    fun observeThoughtsForDay(dayNumber: Int): Flow<List<PersonalThought>> =
        dao.observeThoughtsForDay(dayNumber).map { rows -> rows.map { it.toDomain() } }

    fun observeSavedPrinciples(): Flow<List<SavedPrinciple>> =
        dao.observeSavedPrinciples().map { rows -> rows.map { it.toDomain() } }

    suspend fun markOpened(dayNumber: Int) {
        val now = System.currentTimeMillis()
        val existing = dao.getProgressForDay(dayNumber)
        val alreadyOpenedRecently = existing?.lastOpenedEpochMillis != null &&
            (now - existing.lastOpenedEpochMillis) < 12 * 60 * 60 * 1000L

        dao.upsertProgress(
            (existing ?: LessonProgressEntity(dayNumber = dayNumber)).copy(
                lastOpenedEpochMillis = now
            )
        )

        if (!alreadyOpenedRecently) {
            val lesson = dao.getLessonEntity(dayNumber) ?: return
            dao.insertSession(
                LearningSessionEntity(
                    dayNumber = dayNumber,
                    lessonTitle = lesson.title,
                    sessionType = SessionType.READ.name,
                    occurredAtEpochMillis = now
                )
            )
        }
    }

    suspend fun toggleSaved(dayNumber: Int): Boolean {
        val existing = dao.getProgressForDay(dayNumber) ?: LessonProgressEntity(dayNumber = dayNumber)
        val updated = !existing.isSaved
        dao.upsertProgress(existing.copy(isSaved = updated))
        return updated
    }

    suspend fun toggleCompleted(dayNumber: Int): Boolean {
        val now = System.currentTimeMillis()
        val existing = dao.getProgressForDay(dayNumber) ?: LessonProgressEntity(dayNumber = dayNumber)
        val updated = !existing.isCompleted
        dao.upsertProgress(
            existing.copy(
                isCompleted = updated,
                completedEpochMillis = if (updated) now else null,
                lastOpenedEpochMillis = now
            )
        )
        if (updated) {
            val lesson = dao.getLessonEntity(dayNumber)
            if (lesson != null) {
                dao.insertSession(
                    LearningSessionEntity(
                        dayNumber = dayNumber,
                        lessonTitle = lesson.title,
                        sessionType = SessionType.COMPLETED.name,
                        occurredAtEpochMillis = now
                    )
                )
            }
        }
        return updated
    }

    suspend fun toggleRevisit(dayNumber: Int): Boolean {
        val now = System.currentTimeMillis()
        val existing = dao.getProgressForDay(dayNumber) ?: LessonProgressEntity(dayNumber = dayNumber)
        val updated = !existing.isRevisit
        dao.upsertProgress(existing.copy(isRevisit = updated))
        if (updated) {
            val lesson = dao.getLessonEntity(dayNumber)
            if (lesson != null) {
                dao.insertSession(
                    LearningSessionEntity(
                        dayNumber = dayNumber,
                        lessonTitle = lesson.title,
                        sessionType = SessionType.REVISITED.name,
                        occurredAtEpochMillis = now
                    )
                )
            }
        }
        return updated
    }

    suspend fun toggleSavedPrinciple(dayNumber: Int): Boolean {
        val now = System.currentTimeMillis()
        val existing = dao.getProgressForDay(dayNumber) ?: LessonProgressEntity(dayNumber = dayNumber)
        val lesson = dao.getLessonEntity(dayNumber) ?: return existing.isPrincipleSaved
        val updated = !existing.isPrincipleSaved
        dao.upsertProgress(existing.copy(isPrincipleSaved = updated))
        if (updated) {
            dao.insertSavedPrinciple(
                SavedPrincipleEntity(
                    dayNumber = lesson.dayNumber,
                    lessonTitle = lesson.title,
                    principleStatement = lesson.principleStatement,
                    sourceReference = lesson.sourceReference,
                    concept = lesson.concept,
                    savedAtEpochMillis = now
                )
            )
        } else {
            dao.deleteSavedPrincipleForDay(dayNumber)
        }
        return updated
    }

    suspend fun addThought(dayNumber: Int, rawBody: String): Boolean {
        val cleaned = rawBody.trim()
        if (cleaned.isEmpty()) return false
        val lesson = dao.getLessonEntity(dayNumber) ?: return false
        val now = System.currentTimeMillis()
        dao.insertThought(
            PersonalThoughtEntity(
                dayNumber = lesson.dayNumber,
                lessonTitle = lesson.title,
                prompt = lesson.actionQuestion,
                content = cleaned,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )
        dao.insertSession(
            LearningSessionEntity(
                dayNumber = lesson.dayNumber,
                lessonTitle = lesson.title,
                sessionType = SessionType.REFLECTED.name,
                occurredAtEpochMillis = now
            )
        )
        return true
    }

    suspend fun deleteThought(thoughtId: Long) {
        dao.deleteThought(thoughtId)
    }

    suspend fun logAudioAttempt(dayNumber: Int) {
        val lesson = dao.getLessonEntity(dayNumber) ?: return
        dao.insertSession(
            LearningSessionEntity(
                dayNumber = lesson.dayNumber,
                lessonTitle = lesson.title,
                sessionType = SessionType.AUDIO_ATTEMPTED.name,
                occurredAtEpochMillis = System.currentTimeMillis()
            )
        )
    }

    private fun LessonWithProgressRow.toDomain(): Lesson = Lesson(
        dayNumber = dayNumber,
        monthNumber = monthNumber,
        dayOfMonth = dayOfMonth,
        monthName = monthName,
        monthTheme = monthTheme,
        dateKey = dateKey,
        discipline = Discipline.fromKey(discipline),
        title = title,
        concept = VirtueConcept.fromKey(concept),
        principleStatement = principleStatement,
        sourceReference = sourceReference,
        essence = essence,
        lifeInPractice = lifeInPractice,
        stoicResponse = stoicResponse,
        takeItForward = takeItForward,
        actionQuestion = actionQuestion,
        deeperExplanation = deeperExplanation,
        audioRef = audioRef,
        audioDurationSeconds = audioDurationSeconds,
        contentStatus = ContentStatus.fromKey(contentStatus),
        isCompleted = isCompleted,
        isSaved = isSaved,
        isRevisit = isRevisit,
        isPrincipleSaved = isPrincipleSaved,
        lastOpenedEpochMillis = lastOpenedEpochMillis,
        completedEpochMillis = completedEpochMillis
    )

    private fun PersonalThoughtEntity.toDomain(): PersonalThought = PersonalThought(
        id = id,
        dayNumber = dayNumber,
        lessonTitle = lessonTitle,
        dateLabel = synchronized(dateFormatter) { dateFormatter.format(Date(createdAtEpochMillis)) },
        body = content,
        createdEpochMillis = createdAtEpochMillis,
        updatedEpochMillis = updatedAtEpochMillis
    )

    private fun SavedPrincipleEntity.toDomain(): SavedPrinciple = SavedPrinciple(
        id = id,
        dayNumber = dayNumber,
        lessonTitle = lessonTitle,
        principleStatement = principleStatement,
        sourceReference = sourceReference,
        concept = VirtueConcept.fromKey(concept),
        savedEpochMillis = savedAtEpochMillis
    )
}
