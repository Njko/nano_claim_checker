package com.constatvalidator.data.repository

import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.model.VehiculeData

/**
 * Implémentation mock de ConstatRepository pour les tests et la démo.
 * Retourne des données prédéfinies sans aucun appel à Gemini Nano.
 */
class MockConstatRepository : ConstatRepository {

    override suspend fun isGeminiNanoAvailable(): Boolean = true

    override suspend fun extractConstatData(ocrText: String): ConstatData {
        // Simule un délai réseau / traitement
        kotlinx.coroutines.delay(800)
        return MOCK_CONSTAT
    }

    override suspend fun generateAdvice(section: String, errorMessage: String): String {
        kotlinx.coroutines.delay(300)
        return MOCK_ADVICE[section] ?: "Vérifiez cette section et complétez les informations manquantes."
    }

    companion object {
        val MOCK_CONSTAT = ConstatData(
            date = "15/01/2025",
            heure = "14h30",
            lieu = "Paris 75001, Rue de Rivoli",
            nbBlesses = 0,
            vehiculeA = VehiculeData(
                immatriculation = "AB-123-CD",
                assureur = "AXA Assurances",
                numeroPolice = "POL-2024-789456",
                conducteur = "DUPONT Jean",
                numeroPermis = "12AA34567",
                degats = "Aile avant droite enfoncée, pare-choc fissuré"
            ),
            vehiculeB = VehiculeData(
                immatriculation = "EF-456-GH",
                assureur = "MAIF",
                numeroPolice = null,
                conducteur = "MARTIN Sophie",
                numeroPermis = "98BB12345",
                degats = "Pare-choc arrière rayé"
            ),
            circonstancesA = listOf("En stationnement", "Déboîtait"),
            circonstancesB = listOf(),
            croquisPresent = false,
            signatureA = true,
            signatureB = false
        )

        val MOCK_ADVICE = mapOf(
            "Véhicule B" to "Demandez à l'autre conducteur de compléter son numéro de police d'assurance avant de quitter les lieux.",
            "Circonstances" to "Cochez au moins une case dans la colonne de chaque conducteur pour décrire les circonstances de l'accident.",
            "Croquis" to "Dessinez un schéma simple de la position des véhicules — même approximatif, il renforce votre dossier.",
            "Signatures" to "Sans la signature du conducteur B, votre constat peut être contesté par son assureur."
        )
    }
}
