package com.constatvalidator.domain.usecase

import com.constatvalidator.data.model.ValidationResult
import com.constatvalidator.data.model.ValidationStatus
import com.constatvalidator.data.model.ValidationSummary
import com.constatvalidator.data.repository.ConstatRepository

class GenerateAdviceUseCase(private val repository: ConstatRepository) {
    /**
     * Enrichit les résultats de validation avec des conseils générés par Gemini Nano.
     * Seules les sections ERROR et WARNING reçoivent un conseil.
     */
    suspend operator fun invoke(summary: ValidationSummary): ValidationSummary {
        val enriched = summary.results.map { result ->
            if (result.status != ValidationStatus.OK) {
                val advice = repository.generateAdvice(result.section, result.message)
                result.copy(advice = advice)
            } else {
                result
            }
        }
        return summary.copy(results = enriched)
    }
}
