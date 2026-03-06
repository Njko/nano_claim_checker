package com.constatvalidator.data.repository

import com.constatvalidator.data.model.ConstatData

/**
 * Dépôt pour l'extraction et la génération de contenu via Gemini Nano.
 * Toutes les opérations sont 100% on-device, aucun appel réseau.
 */
interface ConstatRepository {
    /**
     * Vérifie si Gemini Nano est disponible sur cet appareil.
     */
    suspend fun isGeminiNanoAvailable(): Boolean

    /**
     * Extrait les données structurées d'un constat à partir du texte OCR.
     * @param ocrText Le texte brut extrait par ML Kit
     * @return ConstatData parsé, ou null si l'extraction échoue
     */
    suspend fun extractConstatData(ocrText: String): ConstatData?

    /**
     * Génère un conseil contextuel pour une erreur de validation.
     * @param section Nom de la section (ex: "Véhicule A")
     * @param errorMessage Message d'erreur de validation
     * @return Conseil personnalisé ou null si Gemini Nano indisponible
     */
    suspend fun generateAdvice(section: String, errorMessage: String): String?
}
