package com.constatvalidator.data

import com.constatvalidator.data.repository.MockConstatRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MockConstatRepositoryTest {

    private lateinit var repo: MockConstatRepository

    @Before
    fun setUp() {
        repo = MockConstatRepository()
    }

    @Test
    fun `isGeminiNanoAvailable returns true for mock`() = runTest {
        assertTrue(repo.isGeminiNanoAvailable())
    }

    @Test
    fun `extractConstatData returns non-null mock constat`() = runTest {
        val result = repo.extractConstatData("any text")
        assertNotNull(result)
    }

    @Test
    fun `mock constat has correct vehicule A immatriculation`() = runTest {
        val result = repo.extractConstatData("any text")
        assertEquals("AB-123-CD", result?.vehiculeA?.immatriculation)
    }

    @Test
    fun `mock constat has correct date`() = runTest {
        val result = repo.extractConstatData("any text")
        assertEquals("15/01/2025", result?.date)
    }

    @Test
    fun `mock constat circonstancesA not empty`() = runTest {
        val result = repo.extractConstatData("any text")
        assertNotNull(result)
        assertTrue(result!!.circonstancesA.isNotEmpty())
    }

    @Test
    fun `mock constat circonstancesB is empty (demo case)`() = runTest {
        val result = repo.extractConstatData("any text")
        assertNotNull(result)
        assertTrue(result!!.circonstancesB.isEmpty())
    }

    @Test
    fun `generateAdvice returns non-null for known section`() = runTest {
        val advice = repo.generateAdvice("Signatures", "Les deux signatures sont obligatoires")
        assertNotNull(advice)
        assertTrue(advice!!.isNotBlank())
    }

    @Test
    fun `generateAdvice returns fallback for unknown section`() = runTest {
        val advice = repo.generateAdvice("Unknown Section", "Some error")
        assertNotNull(advice)
        assertTrue(advice!!.isNotBlank())
    }
}
