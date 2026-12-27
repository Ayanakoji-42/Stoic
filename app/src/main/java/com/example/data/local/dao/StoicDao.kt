package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.ColumnInfo
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.EveningReflectionEntity
import com.example.data.local.entity.LearningSessionEntity
import com.example.data.local.entity.LessonEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.PersonalThoughtEntity
import com.example.data.local.entity.SavedPrincipleEntity
import kotlinx.coroutines.flow.Flow

data class LessonWithProgressRow(
    @ColumnInfo(name = "day_number") val dayNumber: Int,
    @ColumnInfo(name = "month_number") val monthNumber: Int,
    @ColumnInfo(name = "day_of_month") val dayOfMonth: Int,
    @ColumnInfo(name = "month_name") val monthName: String,
    @ColumnInfo(name = "month_theme") val monthTheme: String,
    @ColumnInfo(name = "date_key") val dateKey: String,
    @ColumnInfo(name = "discipline") val discipline: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "concept") val concept: String,
    @ColumnInfo(name = "principle_statement") val principleStatement: String,
    @ColumnInfo(name = "source_reference") val sourceReference: String,
    @ColumnInfo(name = "essence") val essence: String,
    @ColumnInfo(name = "life_in_practice") val lifeInPractice: String,
    @ColumnInfo(name = "stoic_response") val stoicResponse: String,
    @ColumnInfo(name = "take_it_forward") val takeItForward: String,
    @ColumnInfo(name = "action_question") val actionQuestion: String,
    @ColumnInfo(name = "deeper_explanation") val deeperExplanation: String?,
    @ColumnInfo(name = "audio_ref") val audioRef: String?,
    @ColumnInfo(name = "audio_duration_seconds") val audioDurationSeconds: Int,
    @ColumnInfo(name = "content_status") val contentStatus: String,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "is_saved") val isSaved: Boolean,
    @ColumnInfo(name = "is_revisit") val isRevisit: Boolean,
    @ColumnInfo(name = "is_principle_saved") val isPrincipleSaved: Boolean,
    @ColumnInfo(name = "last_opened_epoch_millis") val lastOpenedEpochMillis: Long?,
    @ColumnInfo(name = "completed_epoch_millis") val completedEpochMillis: Long?
)

@Dao
interface StoicDao {

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun getLessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM lesson_progress WHERE day_number = :dayNumber LIMIT 1")
    suspend fun getProgressForDay(dayNumber: Int): LessonProgressEntity?

    @Query("SELECT * FROM lessons WHERE day_number = :dayNumber LIMIT 1")
    suspend fun getLessonEntity(dayNumber: Int): LessonEntity?

    @Query(
        """
        SELECT l.day_number,
               l.month_number,
               l.day_of_month,
               l.month_name,
               l.month_theme,
               l.date_key,
               l.discipline,
               l.title,
               l.concept,
               l.principle_statement,
               l.source_reference,
               l.essence,
               l.life_in_practice,
               l.stoic_response,
               l.take_it_forward,
               l.action_question,
               l.deeper_explanation,
               l.audio_ref,
               l.audio_duration_seconds,
               l.content_status,
               COALESCE(p.is_completed, 0) AS is_completed,
               COALESCE(p.is_saved, 0) AS is_saved,
               COALESCE(p.is_revisit, 0) AS is_revisit,
               COALESCE(p.is_principle_saved, 0) AS is_principle_saved,
               p.last_opened_epoch_millis,
               p.completed_epoch_millis
        FROM lessons l
        LEFT JOIN lesson_progress p ON l.day_number = p.day_number
        ORDER BY l.day_number ASC
        """
    )
    fun observeAllLessonsWithProgress(): Flow<List<LessonWithProgressRow>>

    @Query(
        """
        SELECT l.day_number,
               l.month_number,
               l.day_of_month,
               l.month_name,
               l.month_theme,
               l.date_key,
               l.discipline,
               l.title,
               l.concept,
               l.principle_statement,
               l.source_reference,
               l.essence,
               l.life_in_practice,
               l.stoic_response,
               l.take_it_forward,
               l.action_question,
               l.deeper_explanation,
               l.audio_ref,
               l.audio_duration_seconds,
               l.content_status,
               COALESCE(p.is_completed, 0) AS is_completed,
               COALESCE(p.is_saved, 0) AS is_saved,
               COALESCE(p.is_revisit, 0) AS is_revisit,
               COALESCE(p.is_principle_saved, 0) AS is_principle_saved,
               p.last_opened_epoch_millis,
               p.completed_epoch_millis
        FROM lessons l
        LEFT JOIN lesson_progress p ON l.day_number = p.day_number
        WHERE l.day_number = :dayNumber
        LIMIT 1
        """
    )
    fun observeLessonWithProgress(dayNumber: Int): Flow<LessonWithProgressRow?>

    @Query(
        """
        SELECT l.day_number,
               l.month_number,
               l.day_of_month,
               l.month_name,
               l.month_theme,
               l.date_key,
               l.discipline,
               l.title,
               l.concept,
               l.principle_statement,
               l.source_reference,
               l.essence,
               l.life_in_practice,
               l.stoic_response,
               l.take_it_forward,
               l.action_question,
               l.deeper_explanation,
               l.audio_ref,
               l.audio_duration_seconds,
               l.content_status,
               COALESCE(p.is_completed, 0) AS is_completed,
               COALESCE(p.is_saved, 0) AS is_saved,
               COALESCE(p.is_revisit, 0) AS is_revisit,
               COALESCE(p.is_principle_saved, 0) AS is_principle_saved,
               p.last_opened_epoch_millis,
               p.completed_epoch_millis
        FROM lessons l
        INNER JOIN lesson_progress p ON l.day_number = p.day_number
        WHERE p.is_saved = 1
        ORDER BY l.day_number ASC
        """
    )
    fun observeSavedLessons(): Flow<List<LessonWithProgressRow>>

    @Query(
        """
        SELECT l.day_number,
               l.month_number,
               l.day_of_month,
               l.month_name,
               l.month_theme,
               l.date_key,
               l.discipline,
               l.title,
               l.concept,
               l.principle_statement,
               l.source_reference,
               l.essence,
               l.life_in_practice,
               l.stoic_response,
               l.take_it_forward,
               l.action_question,
               l.deeper_explanation,
               l.audio_ref,
               l.audio_duration_seconds,
               l.content_status,
               COALESCE(p.is_completed, 0) AS is_completed,
               COALESCE(p.is_saved, 0) AS is_saved,
               COALESCE(p.is_revisit, 0) AS is_revisit,
               COALESCE(p.is_principle_saved, 0) AS is_principle_saved,
               p.last_opened_epoch_millis,
               p.completed_epoch_millis
        FROM lessons l
        INNER JOIN lesson_progress p ON l.day_number = p.day_number
        WHERE p.is_revisit = 1
        ORDER BY l.day_number ASC
        """
    )
    fun observeRevisitLessons(): Flow<List<LessonWithProgressRow>>

    @Query("SELECT * FROM personal_thoughts ORDER BY created_at_epoch_millis DESC")
    fun observeAllThoughts(): Flow<List<PersonalThoughtEntity>>

    @Query("SELECT * FROM personal_thoughts WHERE day_number = :dayNumber ORDER BY created_at_epoch_millis DESC")
    fun observeThoughtsForDay(dayNumber: Int): Flow<List<PersonalThoughtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThought(thought: PersonalThoughtEntity): Long

    @Query("DELETE FROM personal_thoughts WHERE id = :thoughtId")
    suspend fun deleteThought(thoughtId: Long)

    @Query("SELECT * FROM saved_principles ORDER BY saved_at_epoch_millis DESC")
    fun observeSavedPrinciples(): Flow<List<SavedPrincipleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedPrinciple(principle: SavedPrincipleEntity): Long

    @Query("DELETE FROM saved_principles WHERE day_number = :dayNumber")
    suspend fun deleteSavedPrincipleForDay(dayNumber: Int)

    @Query("SELECT * FROM learning_sessions ORDER BY occurred_at_epoch_millis DESC")
    fun observeAllSessions(): Flow<List<LearningSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: LearningSessionEntity): Long

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE is_completed = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE is_revisit = 1")
    fun observeRevisitCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE is_saved = 1")
    fun observeSavedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM personal_thoughts")
    fun observeThoughtsCount(): Flow<Int>
    @Query("SELECT day_number FROM lessons WHERE content_status != 'AUTHORED'")
    suspend fun getNonAuthoredDayNumbers(): List<Int>

    @Query(
        """
        UPDATE lessons SET
            month_number = :monthNumber,
            day_of_month = :dayOfMonth,
            month_name = :monthName,
            month_theme = :monthTheme,
            date_key = :dateKey,
            discipline = :discipline,
            title = :title,
            concept = :concept,
            principle_statement = :principleStatement,
            source_reference = :sourceReference,
            essence = :essence,
            life_in_practice = :lifeInPractice,
            stoic_response = :stoicResponse,
            take_it_forward = :takeItForward,
            action_question = :actionQuestion,
            audio_duration_seconds = :audioDurationSeconds,
            content_status = :contentStatus
        WHERE day_number = :dayNumber
        """
    )
    suspend fun updateLessonContentPreserveMeta(
        dayNumber: Int,
        monthNumber: Int,
        dayOfMonth: Int,
        monthName: String,
        monthTheme: String,
        dateKey: String,
        discipline: String,
        title: String,
        concept: String,
        principleStatement: String,
        sourceReference: String,
        essence: String,
        lifeInPractice: String,
        stoicResponse: String,
        takeItForward: String,
        actionQuestion: String,
        audioDurationSeconds: Int,
        contentStatus: String
    )

    @Query("UPDATE lessons SET deeper_explanation = :explanation WHERE day_number = :dayNumber")
    suspend fun updateDeeperExplanation(dayNumber: Int, explanation: String)

    @Query("UPDATE lessons SET audio_ref = :audioRef WHERE day_number = :dayNumber")
    suspend fun updateAudioRef(dayNumber: Int, audioRef: String?)

    @Query("SELECT * FROM evening_reflections ORDER BY date_epoch_day DESC, created_at_epoch_millis DESC")
    fun observeAllEveningReflections(): Flow<List<EveningReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEveningReflection(reflection: EveningReflectionEntity): Long

    @Query("DELETE FROM evening_reflections WHERE id = :id")
    suspend fun deleteEveningReflection(id: Long)

    @Query("SELECT COUNT(*) FROM evening_reflections")
    fun observeEveningReflectionsCount(): Flow<Int>
}
