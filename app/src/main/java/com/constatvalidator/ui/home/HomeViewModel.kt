package com.constatvalidator.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.model.ValidationSummary
import com.constatvalidator.data.repository.ConstatRepositoryImpl
import com.constatvalidator.domain.usecase.ExtractConstatUseCase
import com.constatvalidator.domain.usecase.GenerateAdviceUseCase
import com.constatvalidator.domain.usecase.ValidateConstatUseCase
import com.constatvalidator.ui.result.ResultViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Scanning : HomeUiState()
    object Processing : HomeUiState()
    data class GeminiUnavailable(val message: String) : HomeUiState()
    data class Success(val summary: ValidationSummary, val constatData: ConstatData) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConstatRepositoryImpl(application.applicationContext)
    private val extractUseCase = ExtractConstatUseCase(repository)
    private val validateUseCase = ValidateConstatUseCase()
    private val adviceUseCase = GenerateAdviceUseCase(repository)

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _geminiAvailable = MutableStateFlow<Boolean?>(null)
    val geminiAvailable: StateFlow<Boolean?> = _geminiAvailable.asStateFlow()

    init {
        checkGeminiAvailability()
    }

    private fun checkGeminiAvailability() {
        viewModelScope.launch {
            _geminiAvailable.value = repository.isGeminiNanoAvailable()
        }
    }

    fun processOcrText(ocrText: String) {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Processing

            if (_geminiAvailable.value != true) {
                _uiState.value = HomeUiState.GeminiUnavailable(
                    "Gemini Nano n'est pas disponible sur cet appareil. " +
                    "Requis : Pixel 8 ou supérieur avec Android 14+."
                )
                return@launch
            }

            val constatData = extractUseCase(ocrText)
            if (constatData == null) {
                _uiState.value = HomeUiState.Error("Impossible d'extraire les données du constat.")
                return@launch
            }

            val summary = validateUseCase(constatData)
            val enrichedSummary = adviceUseCase(summary)
            // Partage les résultats avec ResultViewModel avant la navigation
            ResultViewModel.pendingSummary = enrichedSummary
            ResultViewModel.pendingConstatData = constatData
            _uiState.value = HomeUiState.Success(enrichedSummary, constatData)
        }
    }

    fun resetState() {
        _uiState.value = HomeUiState.Idle
    }
}
