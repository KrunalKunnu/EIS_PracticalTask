package com.square.repos.data

import com.square.repos.data.api.GitHubApiService
import com.square.repos.data.model.OwnerDto
import com.square.repos.data.model.RepositoryDto
import com.square.repos.data.repository.RepositoryRepositoryImpl
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [RepositoryRepositoryImpl].
 *
 * Verifies that DTOs are correctly mapped to domain models,
 * including null handling for optional fields.
 */
class RepositoryRepositoryImplTest {

    private lateinit var apiService: GitHubApiService
    private lateinit var repository: RepositoryRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        repository = RepositoryRepositoryImpl(apiService)
    }

    @Test
    fun `getOrganisationRepos maps DTO fields to domain model correctly`() = runTest {
        val dto = makeDto(
            id = 42L,
            name = "okhttp",
            description = "Square's meticulous HTTP client",
            stars = 45000,
            forks = 9000,
            language = "Kotlin"
        )
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns listOf(dto)

        val result = repository.getOrganisationRepos("square")

        assertEquals(1, result.size)
        with(result.first()) {
            assertEquals(42L, id)
            assertEquals("okhttp", name)
            assertEquals("Square's meticulous HTTP client", description)
            assertEquals(45000, stars)
            assertEquals(9000, forks)
            assertEquals("Kotlin", language)
        }
    }

    @Test
    fun `null description is mapped to empty string`() = runTest {
        val dto = makeDto(description = null)
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns listOf(dto)

        val result = repository.getOrganisationRepos("square")

        assertEquals("", result.first().description)
    }

    @Test
    fun `null language is preserved as null in domain model`() = runTest {
        val dto = makeDto(language = null)
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns listOf(dto)

        val result = repository.getOrganisationRepos("square")

        assertNull(result.first().language)
    }

    @Test
    fun `null topics list is mapped to empty list`() = runTest {
        val dto = makeDto(topics = null)
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns listOf(dto)

        val result = repository.getOrganisationRepos("square")

        assertTrue(result.first().topics.isEmpty())
    }

    @Test
    fun `null owner avatar url is mapped to empty string`() = runTest {
        val dto = makeDto(owner = null)
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns listOf(dto)

        val result = repository.getOrganisationRepos("square")

        assertEquals("", result.first().ownerAvatarUrl)
    }

    @Test
    fun `empty API response returns empty list`() = runTest {
        coEvery { apiService.getOrganisationRepos(any(), any(), any(), any(), any()) } returns emptyList()

        val result = repository.getOrganisationRepos("square")

        assertTrue(result.isEmpty())
    }

    // --- Helpers ---

    private fun makeDto(
        id: Long = 1L,
        name: String = "repo",
        description: String? = "A repo",
        stars: Int = 100,
        forks: Int = 10,
        language: String? = "Kotlin",
        topics: List<String>? = listOf("android"),
        owner: OwnerDto? = OwnerDto("square", "https://avatars.githubusercontent.com/u/82592")
    ) = RepositoryDto(
        id = id,
        name = name,
        fullName = "square/$name",
        description = description,
        htmlUrl = "https://github.com/square/$name",
        stars = stars,
        forks = forks,
        language = language,
        openIssues = 0,
        watchers = stars,
        updatedAt = "2024-01-01T00:00:00Z",
        topics = topics,
        visibility = "public",
        isFork = false,
        isArchived = false,
        owner = owner
    )
}
