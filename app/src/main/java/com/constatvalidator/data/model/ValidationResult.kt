package com.constatvalidator.data.model

enum class ValidationStatus {
    OK,
    WARNING,
    ERROR
}

data class ValidationResult(
    val section: String,
    val status: ValidationStatus,
    val message: String,
    val advice: String? = null  // Conseil généré par Gemini Nano pour les erreurs
)

data class ValidationSummary(
    val results: List<ValidationResult>,
    val totalSections: Int,
    val okSections: Int
) {
    val completionScore: String get() = "$okSections/$totalSections sections OK"
    val completionRatio: Float get() = if (totalSections == 0) 0f else okSections.toFloat() / totalSections
}
