package com.constatvalidator.domain

import com.constatvalidator.data.model.ConstatData
import com.constatvalidator.data.model.ValidationStatus
import com.constatvalidator.data.model.VehiculeData
import com.constatvalidator.domain.usecase.ValidateConstatUseCase
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ValidateConstatUseCaseTest {

    private lateinit var useCase: ValidateConstatUseCase

    private val completeVehiculeA = VehiculeData(
        immatriculation = "AB-123-CD",
        assureur = "AXA",
        numeroPolice = "POL-001",
        conducteur = "DUPONT Jean",
        numeroPermis = "12AA34567",
        degats = "Aile avant enfoncée"
    )

    private val completeVehiculeB = VehiculeData(
        immatriculation = "EF-456-GH",
        assureur = "MAIF",
        numeroPolice = "POL-002",
        conducteur = "MARTIN Sophie",
        numeroPermis = "98BB12345",
        degats = "Pare-choc arrière rayé"
    )

    private val perfectConstat = ConstatData(
        date = "15/01/2025",
        heure = "14h30",
        lieu = "Paris 75001",
        nbBlesses = 0,
        vehiculeA = completeVehiculeA,
        vehiculeB = completeVehiculeB,
        circonstancesA = listOf("Déboîtait"),
        circonstancesB = listOf("En stationnement"),
        croquisPresent = true,
        signatureA = true,
        signatureB = true
    )

    @Before
    fun setUp() {
        useCase = ValidateConstatUseCase()
    }

    // ===== Tests : constat parfait =====

    @Test
    fun `perfect constat gives 6 OK results`() {
        val summary = useCase(perfectConstat)
        assertEquals(6, summary.totalSections)
        assertEquals(6, summary.okSections)
        assertTrue(summary.results.all { it.status == ValidationStatus.OK })
    }

    @Test
    fun `completion ratio is 1f for perfect constat`() {
        val summary = useCase(perfectConstat)
        assertEquals(1.0f, summary.completionRatio, 0.001f)
    }

    @Test
    fun `completion score format is correct`() {
        val summary = useCase(perfectConstat)
        assertEquals("6/6 sections OK", summary.completionScore)
    }

    // ===== Tests : Informations générales =====

    @Test
    fun `missing date gives ERROR on general info`() {
        val data = perfectConstat.copy(date = null)
        val summary = useCase(data)
        val infos = summary.results.first { it.section == "Informations générales" }
        assertEquals(ValidationStatus.ERROR, infos.status)
    }

    @Test
    fun `missing heure gives ERROR on general info`() {
        val data = perfectConstat.copy(heure = "")
        val summary = useCase(data)
        val infos = summary.results.first { it.section == "Informations générales" }
        assertEquals(ValidationStatus.ERROR, infos.status)
    }

    @Test
    fun `missing lieu gives ERROR on general info`() {
        val data = perfectConstat.copy(lieu = null)
        val summary = useCase(data)
        val infos = summary.results.first { it.section == "Informations générales" }
        assertEquals(ValidationStatus.ERROR, infos.status)
    }

    @Test
    fun `all general info present gives OK`() {
        val summary = useCase(perfectConstat)
        val infos = summary.results.first { it.section == "Informations générales" }
        assertEquals(ValidationStatus.OK, infos.status)
    }

    // ===== Tests : Véhicule A =====

    @Test
    fun `null vehiculeA gives ERROR`() {
        val data = perfectConstat.copy(vehiculeA = null)
        val summary = useCase(data)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.ERROR, vehicA.status)
    }

    @Test
    fun `vehiculeA missing immatriculation gives ERROR`() {
        val data = perfectConstat.copy(vehiculeA = completeVehiculeA.copy(immatriculation = null))
        val summary = useCase(data)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.ERROR, vehicA.status)
    }

    @Test
    fun `vehiculeA missing assureur gives ERROR`() {
        val data = perfectConstat.copy(vehiculeA = completeVehiculeA.copy(assureur = ""))
        val summary = useCase(data)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.ERROR, vehicA.status)
    }

    @Test
    fun `vehiculeA missing conducteur gives ERROR`() {
        val data = perfectConstat.copy(vehiculeA = completeVehiculeA.copy(conducteur = null))
        val summary = useCase(data)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.ERROR, vehicA.status)
    }

    @Test
    fun `vehiculeA missing degats gives ERROR`() {
        val data = perfectConstat.copy(vehiculeA = completeVehiculeA.copy(degats = ""))
        val summary = useCase(data)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.ERROR, vehicA.status)
    }

    @Test
    fun `vehiculeA complete gives OK`() {
        val summary = useCase(perfectConstat)
        val vehicA = summary.results.first { it.section == "Véhicule A" }
        assertEquals(ValidationStatus.OK, vehicA.status)
    }

    // ===== Tests : Véhicule B =====

    @Test
    fun `null vehiculeB gives ERROR`() {
        val data = perfectConstat.copy(vehiculeB = null)
        val summary = useCase(data)
        val vehicB = summary.results.first { it.section == "Véhicule B" }
        assertEquals(ValidationStatus.ERROR, vehicB.status)
    }

    @Test
    fun `vehiculeB missing immatriculation gives ERROR`() {
        val data = perfectConstat.copy(vehiculeB = completeVehiculeB.copy(immatriculation = null))
        val summary = useCase(data)
        val vehicB = summary.results.first { it.section == "Véhicule B" }
        assertEquals(ValidationStatus.ERROR, vehicB.status)
    }

    // ===== Tests : Circonstances =====

    @Test
    fun `empty circonstancesA gives WARNING`() {
        val data = perfectConstat.copy(circonstancesA = emptyList())
        val summary = useCase(data)
        val circ = summary.results.first { it.section == "Circonstances" }
        assertEquals(ValidationStatus.WARNING, circ.status)
    }

    @Test
    fun `empty circonstancesB gives WARNING`() {
        val data = perfectConstat.copy(circonstancesB = emptyList())
        val summary = useCase(data)
        val circ = summary.results.first { it.section == "Circonstances" }
        assertEquals(ValidationStatus.WARNING, circ.status)
    }

    @Test
    fun `both circonstances filled gives OK`() {
        val summary = useCase(perfectConstat)
        val circ = summary.results.first { it.section == "Circonstances" }
        assertEquals(ValidationStatus.OK, circ.status)
    }

    // ===== Tests : Croquis =====

    @Test
    fun `croquis absent gives WARNING`() {
        val data = perfectConstat.copy(croquisPresent = false)
        val summary = useCase(data)
        val croquis = summary.results.first { it.section == "Croquis" }
        assertEquals(ValidationStatus.WARNING, croquis.status)
    }

    @Test
    fun `croquis null gives WARNING`() {
        val data = perfectConstat.copy(croquisPresent = null)
        val summary = useCase(data)
        val croquis = summary.results.first { it.section == "Croquis" }
        assertEquals(ValidationStatus.WARNING, croquis.status)
    }

    @Test
    fun `croquis present gives OK`() {
        val summary = useCase(perfectConstat)
        val croquis = summary.results.first { it.section == "Croquis" }
        assertEquals(ValidationStatus.OK, croquis.status)
    }

    // ===== Tests : Signatures =====

    @Test
    fun `missing signatureA gives ERROR`() {
        val data = perfectConstat.copy(signatureA = false)
        val summary = useCase(data)
        val sig = summary.results.first { it.section == "Signatures" }
        assertEquals(ValidationStatus.ERROR, sig.status)
    }

    @Test
    fun `missing signatureB gives ERROR`() {
        val data = perfectConstat.copy(signatureB = null)
        val summary = useCase(data)
        val sig = summary.results.first { it.section == "Signatures" }
        assertEquals(ValidationStatus.ERROR, sig.status)
    }

    @Test
    fun `both signatures present gives OK`() {
        val summary = useCase(perfectConstat)
        val sig = summary.results.first { it.section == "Signatures" }
        assertEquals(ValidationStatus.OK, sig.status)
    }

    // ===== Tests : Scénario mock data =====

    @Test
    fun `mock constat from demo has expected validation issues`() {
        // Le mock constat a : circonstancesB vide, croquis absent, signatureB manquante, vehiculeB sans police
        val mockConstat = ConstatData(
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
                degats = "Aile avant droite enfoncée"
            ),
            vehiculeB = VehiculeData(
                immatriculation = "EF-456-GH",
                assureur = "MAIF",
                numeroPolice = null,  // manquant mais pas bloquant
                conducteur = "MARTIN Sophie",
                numeroPermis = "98BB12345",
                degats = "Pare-choc arrière rayé"
            ),
            circonstancesA = listOf("En stationnement", "Déboîtait"),
            circonstancesB = emptyList(),  // → WARNING
            croquisPresent = false,         // → WARNING
            signatureA = true,
            signatureB = false              // → ERROR
        )

        val summary = useCase(mockConstat)

        // On attend : 3 OK (infos, vehicA, vehicB), 2 WARNING (circonstances, croquis), 1 ERROR (signatures)
        assertEquals(6, summary.totalSections)
        assertEquals(3, summary.okSections)

        val circResult = summary.results.first { it.section == "Circonstances" }
        assertEquals(ValidationStatus.WARNING, circResult.status)

        val croquisResult = summary.results.first { it.section == "Croquis" }
        assertEquals(ValidationStatus.WARNING, croquisResult.status)

        val sigResult = summary.results.first { it.section == "Signatures" }
        assertEquals(ValidationStatus.ERROR, sigResult.status)
    }

    // ===== Tests : ValidationSummary =====

    @Test
    fun `completionRatio is 0 for empty constat`() {
        val emptyConstat = ConstatData()
        val summary = useCase(emptyConstat)
        // Avec un constat vide : infos ERROR, vehicA ERROR, vehicB ERROR, circonstances WARNING, croquis WARNING, sig ERROR
        // 0 OK
        assertEquals(0, summary.okSections)
        assertEquals(0f, summary.completionRatio, 0.001f)
    }

    @Test
    fun `section names are exactly as expected`() {
        val summary = useCase(perfectConstat)
        val sections = summary.results.map { it.section }
        assertTrue(sections.contains("Informations générales"))
        assertTrue(sections.contains("Véhicule A"))
        assertTrue(sections.contains("Véhicule B"))
        assertTrue(sections.contains("Circonstances"))
        assertTrue(sections.contains("Croquis"))
        assertTrue(sections.contains("Signatures"))
    }
}
