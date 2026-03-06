package com.constatvalidator.ui.result

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.constatvalidator.data.model.ValidationResult
import com.constatvalidator.data.model.ValidationStatus
import com.constatvalidator.data.model.ValidationSummary
import com.constatvalidator.ui.theme.*

@Composable
fun ResultScreen(
    onRescan: () -> Unit,
    viewModel: ResultViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is ResultUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is ResultUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = StatusError)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRescan) { Text("Rescanner") }
                }
            }
        }
        is ResultUiState.Ready -> {
            ResultContent(
                summary = state.summary,
                onRescan = onRescan
            )
        }
    }
}

@Composable
private fun ResultContent(
    summary: ValidationSummary,
    onRescan: () -> Unit
) {
    var progressAnimated by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (progressAnimated) summary.completionRatio else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )
    LaunchedEffect(Unit) { progressAnimated = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Résultat de validation") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary,
                    titleContentColor = OnPrimary
                )
            )
        },
        bottomBar = {
            Surface(tonalElevation = 4.dp) {
                Button(
                    onClick = onRescan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Rescanner")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScoreCard(summary = summary, animatedProgress = animatedProgress)
            }
            items(summary.results) { result ->
                ValidationResultCard(result = result)
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ScoreCard(summary: ValidationSummary, animatedProgress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Score de complétion",
                style = MaterialTheme.typography.titleLarge,
                color = OnSurface
            )
            Spacer(Modifier.height(12.dp))
            Text(
                summary.completionScore,
                style = MaterialTheme.typography.headlineMedium,
                color = when {
                    summary.completionRatio >= 0.8f -> StatusOk
                    summary.completionRatio >= 0.5f -> StatusWarning
                    else -> StatusError
                }
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = when {
                    summary.completionRatio >= 0.8f -> StatusOk
                    summary.completionRatio >= 0.5f -> StatusWarning
                    else -> StatusError
                },
                trackColor = Background
            )
        }
    }
}

@Composable
private fun ValidationResultCard(result: ValidationResult) {
    val (bgColor, iconTint, icon) = when (result.status) {
        ValidationStatus.OK -> Triple(StatusOkLight, StatusOk, Icons.Default.CheckCircle)
        ValidationStatus.WARNING -> Triple(StatusWarningLight, StatusWarning, Icons.Default.Warning)
        ValidationStatus.ERROR -> Triple(StatusErrorLight, StatusError, Icons.Default.Cancel)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = result.status.name,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    result.section,
                    style = MaterialTheme.typography.titleLarge,
                    color = OnSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    result.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface.copy(alpha = 0.8f)
                )
                // Conseil Gemini Nano
                result.advice?.let { advice ->
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = iconTint.copy(alpha = 0.3f))
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = "Conseil",
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            advice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = iconTint
                        )
                    }
                }
            }
        }
    }
}
