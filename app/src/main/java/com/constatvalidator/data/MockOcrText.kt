package com.constatvalidator.data

/**
 * Texte OCR simulé d'un constat à l'amiable pour les tests sans scanner.
 */
object MockOcrText {
    val SAMPLE = """
CONSTAT AMIABLE D'ACCIDENT AUTOMOBILE

Date : 15/01/2025  Heure : 14h30
Lieu de l'accident : Paris 75001, Rue de Rivoli, à hauteur du n°200
Blessés : Aucun (0)

===== VÉHICULE A =====
Immatriculation : AB-123-CD
Marque : Renault Clio
Assuré : DUPONT Jean
Conducteur (si différent) : DUPONT Jean
N° permis de conduire : 12AA34567
Assureur : AXA Assurances
N° de contrat/police : POL-2024-789456
Dégâts apparents : Aile avant droite enfoncée, pare-choc avant fissuré, phare droit cassé

Circonstances véhicule A :
[X] Déboîtait
[X] En stationnement

===== VÉHICULE B =====
Immatriculation : EF-456-GH
Marque : Peugeot 308
Assuré : MARTIN Sophie
Conducteur : MARTIN Sophie
N° permis de conduire : 98BB12345
Assureur : MAIF
N° de contrat/police : (non renseigné)
Dégâts apparents : Pare-choc arrière légèrement rayé

Circonstances véhicule B :
(aucune case cochée)

===== CROQUIS =====
(croquis non dessiné)

===== SIGNATURES =====
Signature conducteur A : OUI
Signature conducteur B : NON
    """.trimIndent()
}
