package com.constatvalidator.data.model

import com.google.gson.annotations.SerializedName

data class ConstatData(
    @SerializedName("date") val date: String? = null,
    @SerializedName("heure") val heure: String? = null,
    @SerializedName("lieu") val lieu: String? = null,
    @SerializedName("nb_blesses") val nbBlesses: Int? = null,
    @SerializedName("vehicule_a") val vehiculeA: VehiculeData? = null,
    @SerializedName("vehicule_b") val vehiculeB: VehiculeData? = null,
    @SerializedName("circonstances_a") val circonstancesA: List<String> = emptyList(),
    @SerializedName("circonstances_b") val circonstancesB: List<String> = emptyList(),
    @SerializedName("croquis_present") val croquisPresent: Boolean? = null,
    @SerializedName("signature_a") val signatureA: Boolean? = null,
    @SerializedName("signature_b") val signatureB: Boolean? = null
)

data class VehiculeData(
    @SerializedName("immatriculation") val immatriculation: String? = null,
    @SerializedName("assureur") val assureur: String? = null,
    @SerializedName("numero_police") val numeroPolice: String? = null,
    @SerializedName("conducteur") val conducteur: String? = null,
    @SerializedName("numero_permis") val numeroPermis: String? = null,
    @SerializedName("degats") val degats: String? = null
)
