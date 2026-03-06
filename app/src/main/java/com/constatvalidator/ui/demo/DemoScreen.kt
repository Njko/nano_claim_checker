package com.constatvalidator.ui.demo

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.constatvalidator.data.MockOcrText
import com.constatvalidator.data.repository.MockConstatRepository
import com.constatvalidator.domain.usecase.ExtractConstatUseCase
import com.constatvalidator.domain.usecase.GenerateAdviceUseCase
import com.constatvalidator.domain.usecase.ValidateConstatUseCase
import com.constatvalidator.ui.result.ResultViewModel
import com.constatvalidator.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DemoUiState {
    object Idle : DemoUiState()
    object Processing : DemoUiState()
    object Done : DemoUiState()
    data class Error(val message: String) : DemoUiState()
}

class DemoViewModel(application: Application) : AndroidViewModel(application) {
    private val mockRepo = MockConstatRepository()
    private val extractUseCase = ExtractConstatUseCase(mockRepo)
    private val validateUseCase = ValidateConstatUseCase()
    private val adviceUseCase = GenerateAdviceUseCase(mockRepo)

    private val _uiState = MutableStateFlow<DemoUiState>(DemoUiState.Idle)
    val uiState: StateFlow<DemoUiState> = _uiState.asStateFlow()

    fun runDemo(ocrText: String) {
        viewModelScope.launch {
            _uiState.value = DemoUiState.Processing
            try {
                val constatData = extractUseCase(ocrText)
                if (constatData == null) {
                    _uiState.value = DemoUiState.Error("Extraction échouée")
                    return@launch
                }
                val summary = validateUseCase(constatData)
                val enriched = adviceUseCase(summary)
                // Partage l'état avec ResultViewModel via le companion object
                ResultViewModel.pendingSummary = enriched
                ResultViewModel.pendingConstatData = constatData
                _uiState.value = DemoUiState.Done
            } catch (e: Exception) {
                _uiState.value = DemoUiState.Error(e.message ?: "Erreur inconnue")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen(
    onNavigateToResult: () -> Unit,
    onBack: () -> Unit,
    viewModel: DemoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var ocrText by remember { mutableStateOf(MockOcrText.SAMPLE) }

    LaunchedEffect(uiState) {
        if (uiState is DemoUiState.Done) {
            onNavigateToResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mode démo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary,
                    titleContentColor = OnPrimary,
                    navigationIconContentColor = OnPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Texte OCR simulé (modifiable)",
                style = MaterialTheme.typography.titleLarge,
                color = OnBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Ce texte représente ce que ML Kit aurait extrait d'un constat scanné.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackground.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = ocrText,
                onValueChange = { ocrText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textStyle = MaterialTheme.typography.bodyMedium,
                shape = RoundedCornerShape(12.dp),
                label = { Text("Texte OCR") }
            )

            Spacer(Modifier.height(16.dp))

            when (uiState) {
                is DemoUiState.Processing -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = Primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Analyse du constat…", color = OnBackground)
                    }
                }
                is DemoUiState.Error -> {
                    Text((uiState as DemoUiState.Error).message, color = StatusError)
                    Spacer(Modifier.height(8.dp))
                    DemoRunButton(onClick = { viewModel.runDemo(ocrText) })
                }
                else -> {
                    DemoRunButton(onClick = { viewModel.runDemo(ocrText) })
                }
            }
        }
    }
}

@Composable
private fun DemoRunButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Analyser ce constat")
    }
}
