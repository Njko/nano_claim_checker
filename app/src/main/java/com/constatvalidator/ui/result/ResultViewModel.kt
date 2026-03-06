package com.constatvalidator.ui.result

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.model.ValidationSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class ResultUiState {
    object Loading : ResultUiState()
    data class Ready(val summary: ValidationSummary, val constatData: ConstatData?) : ResultUiState()
    data class Error(val message: String) : ResultUiState()
}

/**
 * ViewModel partagé entre HomeScreen et ResultScreen via le même scope.
 * En production, on utiliserait SavedStateHandle ou un ViewModel partagé.
 * Pour simplifier, ResultViewModel accède au même état que HomeViewModel via un companion.
 */
class ResultViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    fun setResult(summary: ValidationSummary, constatData: ConstatData?) {
        _uiState.value = ResultUiState.Ready(summary, constatData)
    }

    fun setError(message: String) {
        _uiState.value = ResultUiState.Error(message)
    }

    companion object {
        // État partagé entre HomeViewModel et ResultViewModel
        var pendingSummary: ValidationSummary? = null
        var pendingConstatData: ConstatData? = null
    }

    init {
        val summary = pendingSummary
        val constat = pendingConstatData
        if (summary != null) {
            _uiState.value = ResultUiState.Ready(summary, constat)
        }
    }
}
