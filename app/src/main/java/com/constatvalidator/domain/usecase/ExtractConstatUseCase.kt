package com.constatvalidator.domain.usecase

import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.repository.ConstatRepository

class ExtractConstatUseCase(private val repository: ConstatRepository) {
    suspend operator fun invoke(ocrText: String): ConstatData? {
        return repository.extractConstatData(ocrText)
    }
}
