package com.constatvalidator.domain.usecase

import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.model.ValidationResult
import com.constatvalidator.data.model.ValidationStatus
import com.constatvalidator.data.model.ValidationSummary

class ValidateConstatUseCase {

    operator fun invoke(data: ConstatData): ValidationSummary {
        val results = listOf(
            validateInfosGenerales(data),
            validateVehicule(data.vehiculeA, "Véhicule A"),
            validateVehicule(data.vehiculeB, "Véhicule B"),
            validateCirconstances(data),
            validateCroquis(data),
            validateSignatures(data)
        )
        val okCount = results.count { it.status == ValidationStatus.OK }
        return ValidationSummary(results = results, totalSections = results.size, okSections = okCount)
    }

    private fun validateInfosGenerales(data: ConstatData): ValidationResult {
        val allPresent = !data.date.isNullOrBlank() &&
                !data.heure.isNullOrBlank() &&
                !data.lieu.isNullOrBlank()
        return if (allPresent) {
            ValidationResult(
                section = "Informations générales",
                status = ValidationStatus.OK,
                message = "Date, heure et lieu renseignés"
            )
        } else {
            ValidationResult(
                section = "Informations générales",
                status = ValidationStatus.ERROR,
                message = "Date, heure et lieu sont obligatoires"
            )
        }
    }

    private fun validateVehicule(vehicule: com.constatvalidator.data.model.VehiculeData?, sectionName: String): ValidationResult {
        if (vehicule == null) {
            return ValidationResult(
                section = sectionName,
                status = ValidationStatus.ERROR,
                message = "Immatriculation, assureur, conducteur et dégâts du $sectionName sont obligatoires"
            )
        }
        val allPresent = !vehicule.immatriculation.isNullOrBlank() &&
                !vehicule.assureur.isNullOrBlank() &&
                !vehicule.conducteur.isNullOrBlank() &&
                !vehicule.degats.isNullOrBlank()
        return if (allPresent) {
            ValidationResult(
                section = sectionName,
                status = ValidationStatus.OK,
                message = "Informations du $sectionName complètes"
            )
        } else {
            ValidationResult(
                section = sectionName,
                status = ValidationStatus.ERROR,
                message = "Immatriculation, assureur, conducteur et dégâts du $sectionName sont obligatoires"
            )
        }
    }

    private fun validateCirconstances(data: ConstatData): ValidationResult {
        val aOk = data.circonstancesA.isNotEmpty()
        val bOk = data.circonstancesB.isNotEmpty()
        return if (aOk && bOk) {
            ValidationResult(
                section = "Circonstances",
                status = ValidationStatus.OK,
                message = "Circonstances renseignées pour les deux véhicules"
            )
        } else {
            ValidationResult(
                section = "Circonstances",
                status = ValidationStatus.WARNING,
                message = "Au moins une circonstance doit être cochée pour chaque véhicule"
            )
        }
    }

    private fun validateCroquis(data: ConstatData): ValidationResult {
        return if (data.croquisPresent == true) {
            ValidationResult(
                section = "Croquis",
                status = ValidationStatus.OK,
                message = "Croquis présent"
            )
        } else {
            ValidationResult(
                section = "Croquis",
                status = ValidationStatus.WARNING,
                message = "Le croquis est absent — il peut faciliter le traitement du sinistre"
            )
        }
    }

    private fun validateSignatures(data: ConstatData): ValidationResult {
        val bothSigned = data.signatureA == true && data.signatureB == true
        return if (bothSigned) {
            ValidationResult(
                section = "Signatures",
                status = ValidationStatus.OK,
                message = "Les deux conducteurs ont signé"
            )
        } else {
            ValidationResult(
                section = "Signatures",
                status = ValidationStatus.ERROR,
                message = "Les deux signatures sont obligatoires pour la validité du constat"
            )
        }
    }
}
