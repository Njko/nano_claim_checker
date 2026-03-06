package com.constatvalidator.data.repository

import android.content.Context
import android.util.Log
import com.constatvalidator.data.model.ConstatData
import com.google.ai.edge.aicore.GenerativeModel
import com.google.ai.edge.aicore.generationConfig
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConstatRepositoryImpl(private val context: Context) : ConstatRepository {

    private val gson = Gson()
    private val tag = "ConstatRepository"

    private var generativeModel: GenerativeModel? = null
    private var geminiAvailable: Boolean? = null  // null = not checked yet

    private fun getOrCreateModel(): GenerativeModel? {
        if (generativeModel != null) return generativeModel
        return try {
            val config = generationConfig {
                context = this@ConstatRepositoryImpl.context.applicationContext
                temperature = 0.1f
                topK = 1
                maxOutputTokens = 1024
            }
            GenerativeModel(
                modelName = "gemini-nano",
                generationConfig = config
            ).also { generativeModel = it }
        } catch (e: Exception) {
            Log.w(tag, "Gemini Nano not available: ${e.message}")
            null
        }
    }

    override suspend fun isGeminiNanoAvailable(): Boolean = withContext(Dispatchers.IO) {
        if (geminiAvailable != null) return@withContext geminiAvailable!!
        try {
            val model = getOrCreateModel()
            if (model == null) {
                geminiAvailable = false
                return@withContext false
            }
            // Ping minimal pour vérifier la disponibilité
            val response = model.generateContent("ping")
            geminiAvailable = response.text?.isNotBlank() == true
        } catch (e: Exception) {
            Log.w(tag, "Gemini Nano availability check failed: ${e.message}")
            geminiAvailable = false
        }
        geminiAvailable!!
    }

    override suspend fun extractConstatData(ocrText: String): ConstatData? = withContext(Dispatchers.IO) {
        val model = getOrCreateModel() ?: run {
            Log.w(tag, "Cannot extract: Gemini Nano not available")
            return@withContext null
        }

        val prompt = buildExtractionPrompt(ocrText)
        return@withContext try {
            val response = model.generateContent(prompt)
            val rawText = response.text ?: return@withContext null
            parseJsonResponse(rawText)
        } catch (e: Exception) {
            Log.e(tag, "Extraction failed: ${e.message}", e)
            null
        }
    }

    override suspend fun generateAdvice(section: String, errorMessage: String): String? = withContext(Dispatchers.IO) {
        val model = getOrCreateModel() ?: return@withContext null

        val prompt = """Tu es un expert en assurance automobile française.
En une phrase courte et actionnable (max 20 mots), donne un conseil pratique pour résoudre ce problème dans un constat à l'amiable :
Section : $section
Problème : $errorMessage
Réponds uniquement avec la phrase de conseil, sans ponctuation finale superflue."""

        return@withContext try {
            val response = model.generateContent(prompt)
            response.text?.trim()?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            Log.e(tag, "Advice generation failed: ${e.message}")
            null
        }
    }

    private fun buildExtractionPrompt(ocrText: String): String = """
Tu es un expert en analyse de constats à l'amiable automobiles français.
Analyse le texte OCR suivant et extrais les informations dans un JSON STRICT sans commentaires.

TEXTE OCR :
$ocrText

Réponds UNIQUEMENT avec un objet JSON valide respectant exactement ce schéma :
{
  "date": "string ou null",
  "heure": "string ou null",
  "lieu": "string ou null",
  "nb_blesses": nombre entier ou null,
  "vehicule_a": {
    "immatriculation": "string ou null",
    "assureur": "string ou null",
    "numero_police": "string ou null",
    "conducteur": "string ou null",
    "numero_permis": "string ou null",
    "degats": "string ou null"
  },
  "vehicule_b": {
    "immatriculation": "string ou null",
    "assureur": "string ou null",
    "numero_police": "string ou null",
    "conducteur": "string ou null",
    "numero_permis": "string ou null",
    "degats": "string ou null"
  },
  "circonstances_a": ["liste de strings"],
  "circonstances_b": ["liste de strings"],
  "croquis_present": true/false/null,
  "signature_a": true/false/null,
  "signature_b": true/false/null
}

Ne génère aucun texte avant ou après le JSON.
""".trimIndent()

    private fun parseJsonResponse(rawText: String): ConstatData? {
        // Extrait le bloc JSON (entre { et })
        val jsonStart = rawText.indexOf('{')
        val jsonEnd = rawText.lastIndexOf('}')
        if (jsonStart == -1 || jsonEnd == -1 || jsonStart >= jsonEnd) {
            Log.e(tag, "No valid JSON found in response")
            return null
        }
        val jsonString = rawText.substring(jsonStart, jsonEnd + 1)
        return try {
            gson.fromJson(jsonString, ConstatData::class.java)
        } catch (e: JsonSyntaxException) {
            Log.e(tag, "JSON parse error: ${e.message}")
            null
        }
    }
}
