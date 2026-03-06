package com.constatvalidator.ui.home

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.constatvalidator.ui.theme.*
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions.RESULT_FORMAT_JPEG
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions.SCANNER_MODE_FULL
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult

@Composable
fun HomeScreen(
    onNavigateToResult: () -> Unit,
    onNavigateToDemo: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val geminiAvailable by viewModel.geminiAvailable.collectAsStateWithLifecycle()

    // ML Kit Document Scanner
    val scannerOptions = GmsDocumentScannerOptions.Builder()
        .setGalleryImportAllowed(true)
        .setPageLimit(1)
        .setResultFormats(RESULT_FORMAT_JPEG)
        .setScannerMode(SCANNER_MODE_FULL)
        .build()
    val scanner = GmsDocumentScanning.getClient(scannerOptions)

    val scanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            // Extraire le texte OCR des pages scannées
            val ocrText = scanResult?.pages?.mapIndexed { index, page ->
                "Page ${index + 1}:\n${page.imageUri}"
            }?.joinToString("\n") ?: ""
            // Pour ML Kit Document Scanner, on utilise le texte des pages
            // En production, on utiliserait ML Kit Text Recognition sur les images
            viewModel.processOcrText(buildOcrFromScanResult(scanResult))
        }
    }

    // Réagir aux changements d'état
    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Success) {
            onNavigateToResult()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Primary, PrimaryVariant)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Titre
            Text(
                text = "ConstatValidator",
                style = MaterialTheme.typography.headlineLarge,
                color = OnPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Validez votre constat à l'amiable\n100% on-device",
                style = MaterialTheme.typography.bodyLarge,
                color = OnPrimary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(48.dp))

            // Card principale
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Indicateur Gemini Nano
                    GeminiStatusBadge(geminiAvailable)
                    Spacer(modifier = Modifier.height(24.dp))

                    when (uiState) {
                        is HomeUiState.Processing -> {
                            CircularProgressIndicator(color = Primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Analyse en cours avec Gemini Nano…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurface.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                        is HomeUiState.GeminiUnavailable -> {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                (uiState as HomeUiState.GeminiUnavailable).message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StatusError,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(onClick = { onNavigateToDemo() }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Essayer en mode démo")
                            }
                        }
                        is HomeUiState.Error -> {
                            Text(
                                (uiState as HomeUiState.Error).message,
                                color = StatusError,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            ScanButton(onClick = {
                                viewModel.resetState()
                                launchScanner(scanner, context as Activity, scanLauncher)
                            })
                        }
                        else -> {
                            // Idle
                            ScanButton(onClick = {
                                launchScanner(scanner, context as Activity, scanLauncher)
                            })
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = onNavigateToDemo,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Mode démo (sans scanner)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiStatusBadge(available: Boolean?) {
    val (text, color) = when (available) {
        true -> "Gemini Nano disponible ✓" to StatusOk
        false -> "Gemini Nano indisponible" to StatusError
        null -> "Vérification Gemini Nano…" to StatusWarning
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = when (available) {
            true -> StatusOkLight
            false -> StatusErrorLight
            null -> StatusWarningLight
        }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.CameraAlt, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Scanner mon constat", style = MaterialTheme.typography.labelLarge)
    }
}

private fun launchScanner(
    scanner: com.google.mlkit.vision.documentscanner.GmsDocumentScanner,
    activity: Activity,
    launcher: androidx.activity.result.ActivityResultLauncher<IntentSenderRequest>
) {
    scanner.getStartScanIntent(activity)
        .addOnSuccessListener { intentSender ->
            launcher.launch(IntentSenderRequest.Builder(intentSender).build())
        }
        .addOnFailureListener { /* ignore */ }
}

private fun buildOcrFromScanResult(result: GmsDocumentScanningResult?): String {
    // En production, on ferait de la text recognition ML Kit sur les images scannées.
    // Ici on retourne les URIs comme placeholder — à remplacer par Text Recognition.
    return result?.pages?.mapIndexed { i, p ->
        "Page ${i + 1}: ${p.imageUri}"
    }?.joinToString("\n") ?: "Aucun contenu scanné"
}
