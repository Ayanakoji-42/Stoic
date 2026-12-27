package com.example.data.seed

import com.example.data.local.entity.LessonEntity
import com.example.domain.model.ContentStatus

object LessonIndexSeed {

    fun buildAll366(): List<LessonEntity> {
        val specs = SeedPart1.entries + SeedPart2.entries + SeedPart3.entries
        return specs.map { spec ->
            val preview = StageOnePreviewContent.byDay[spec.dayNumber]
            val dateKey = "%02d-%02d".format(spec.monthNumber, spec.dayOfMonth)

            if (preview != null) {
                LessonEntity(
                    dayNumber = spec.dayNumber,
                    monthNumber = spec.monthNumber,
                    dayOfMonth = spec.dayOfMonth,
                    monthName = spec.monthName,
                    monthTheme = spec.monthTheme,
                    dateKey = dateKey,
                    discipline = spec.discipline.name,
                    title = spec.title,
                    concept = spec.concept.name,
                    principleStatement = preview.principleStatement,
                    sourceReference = spec.sourceReference,
                    essence = preview.essence,
                    lifeInPractice = preview.lifeInPractice,
                    stoicResponse = preview.stoicResponse,
                    takeItForward = preview.takeItForward,
                    actionQuestion = preview.actionQuestion,
                    deeperExplanation = preview.deeperExplanation,
                    audioRef = null, // Media3 narration audio tracks are deferred to Stage 2
                    audioDurationSeconds = preview.audioDurationSeconds,
                    contentStatus = ContentStatus.STAGE_ONE_PREVIEW.name
                )
            } else {
                LessonEntity(
                    dayNumber = spec.dayNumber,
                    monthNumber = spec.monthNumber,
                    dayOfMonth = spec.dayOfMonth,
                    monthName = spec.monthName,
                    monthTheme = spec.monthTheme,
                    dateKey = dateKey,
                    discipline = spec.discipline.name,
                    title = spec.title,
                    concept = spec.concept.name,
                    principleStatement = "Original Stage 2 reflection pending for Day ${spec.dayNumber}: ${spec.title}.",
                    sourceReference = spec.sourceReference,
                    essence = "This lesson slot is indexed under ${spec.discipline.displayName} (${spec.monthName} — ${spec.monthTheme}). Original prose will be authored in Stage 2 without reproducing copyrighted text.",
                    lifeInPractice = "Reflect on how \"${spec.title}\" relates to one concrete decision you face today.",
                    stoicResponse = "Pause before reacting and let calm reason guide your next step.",
                    takeItForward = "Keep this principle in view until the full original lesson is authored in Stage 2.",
                    actionQuestion = "Where can you apply the theme of \"${spec.title}\" in one small action today?",
                    deeperExplanation = null,
                    audioRef = null,
                    audioDurationSeconds = 0,
                    contentStatus = ContentStatus.INDEX_ONLY.name
                )
            }
        }
    }
}
