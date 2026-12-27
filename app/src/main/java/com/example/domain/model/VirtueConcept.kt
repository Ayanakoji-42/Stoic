package com.example.domain.model

enum class VirtueConcept(
    val displayName: String,
    val classicalTerm: String
) {
    WISDOM("Wisdom", "Phronesis"),
    COURAGE("Courage", "Andreia"),
    JUSTICE("Justice", "Dikaiosyne"),
    TEMPERANCE("Temperance", "Sophrosyne"),
    CLARITY("Clarity", "Katalepsis"),
    AWARENESS("Awareness", "Prosoche"),
    DUTY("Duty", "Kathekon"),
    RESILIENCE("Resilience", "Askesis"),
    ACCEPTANCE("Acceptance", "Amor Fati"),
    MORTALITY("Mortality", "Memento Mori");

    companion object {
        fun fromKey(key: String): VirtueConcept =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: WISDOM
    }
}
