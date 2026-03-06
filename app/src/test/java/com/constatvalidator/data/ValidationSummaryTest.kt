package com.constatvalidator.data

import com.constatvalidator.data.model.ValidationResult
import com.constatvalidator.data.model.ValidationStatus
import com.constatvalidator.data.model.ValidationSummary
import org.junit.Assert.*
import org.junit.Test

class ValidationSummaryTest {

    @Test
    fun `completionScore formats correctly`() {
        val summary = ValidationSummary(
            results = emptyList(),
            totalSections = 6,
            okSections = 4
        )
        assertEquals("4/6 sections OK", summary.completionScore)
    }

    @Test
    fun `completionRatio is correct`() {
        val summary = ValidationSummary(
            results = emptyList(),
            totalSections = 6,
            okSections = 3
        )
        assertEquals(0.5f, summary.completionRatio, 0.001f)
    }

    @Test
    fun `completionRatio is 0 for 0 total sections`() {
        val summary = ValidationSummary(
            results = emptyList(),
            totalSections = 0,
            okSections = 0
        )
        assertEquals(0f, summary.completionRatio, 0.001f)
    }

    @Test
    fun `completionRatio is 1 for all ok`() {
        val summary = ValidationSummary(
            results = emptyList(),
            totalSections = 6,
            okSections = 6
        )
        assertEquals(1.0f, summary.completionRatio, 0.001f)
    }

    @Test
    fun `ValidationResult has correct default advice`() {
        val result = ValidationResult(
            section = "Signatures",
            status = ValidationStatus.ERROR,
            message = "Les deux signatures sont obligatoires"
        )
        assertNull(result.advice)
    }

    @Test
    fun `ValidationResult with advice is correctly set`() {
        val result = ValidationResult(
            section = "Signatures",
            status = ValidationStatus.ERROR,
            message = "Les deux signatures sont obligatoires",
            advice = "Contactez l'autre conducteur pour obtenir sa signature."
        )
        assertNotNull(result.advice)
        assertEquals("Contactez l'autre conducteur pour obtenir sa signature.", result.advice)
    }
}
