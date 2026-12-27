package com.example.domain.model

enum class Discipline(
    val displayName: String,
    val shortName: String,
    val description: String,
    val dayRangeLabel: String
) {
    PERCEPTION(
        displayName = "Discipline of Perception",
        shortName = "Perception",
        description = "Seeing clearly, governing emotions, cultivating awareness, and examining judgments.",
        dayRangeLabel = "Days 1–121"
    ),
    ACTION(
        displayName = "Discipline of Action",
        shortName = "Action",
        description = "Right conduct, practical problem solving, duty, and grounded pragmatism.",
        dayRangeLabel = "Days 122–244"
    ),
    WILL(
        displayName = "Discipline of Will",
        shortName = "Will",
        description = "Fortitude, virtue, acceptance of what lies outside our control, and perspective on mortality.",
        dayRangeLabel = "Days 245–366"
    );

    companion object {
        fun fromKey(key: String): Discipline =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: PERCEPTION
    }
}
