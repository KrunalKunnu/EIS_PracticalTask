package com.square.repos.domain

import com.square.repos.domain.model.Repository
import com.square.repos.domain.repository.RepositoryRepository
import com.square.repos.domain.usecase.GetOrganisationReposUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [GetOrganisationReposUseCase].
 *
 * Tests verify:
 *  - The use case delegates to the repository correctly
 *  - Exceptions are propagated to the caller
 */
class GetOrganisationReposUseCaseTest {

    private lateinit var repository: RepositoryRepository
    private lateinit var useCase: GetOrganisationReposUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetOrganisationReposUseCase(repository)
    }

    @Test
    fun `invoke returns repos in the exact order provided by the repository`() = runTest {
        // Given
        val repos = listOf(
            makeRepo(id = 1, stars = 100, isArchived = false),
            makeRepo(id = 2, stars = 5000, isArchived = false),
            makeRepo(id = 3, stars = 200, isArchived = true)
        )
        coEvery { repository.getOrganisationRepos("square", 1, 100) } returns repos

        // When
        val result = useCase()

        // Then — order should remain unchanged
        assertEquals(3, result.size)
        assertEquals(1, result[0].id)
        assertEquals(2, result[1].id)
        assertEquals(3, result[2].id)
    }

    @Test
    fun `invoke calls repository with default org name`() = runTest {
        coEvery { repository.getOrganisationRepos("square", 1, 100) } returns emptyList()

        useCase()

        coVerify(exactly = 1) { repository.getOrganisationRepos("square", 1, 100) }
    }

    @Test
    fun `invoke calls repository with custom org name`() = runTest {
        coEvery { repository.getOrganisationRepos("google", 1, 100) } returns emptyList()

        useCase(org = "google")

        coVerify(exactly = 1) { repository.getOrganisationRepos("google", 1, 100) }
    }

    @Test
    fun `invoke returns empty list when repository returns empty`() = runTest {
        coEvery { repository.getOrganisationRepos(any(), any(), any()) } returns emptyList()

        val result = useCase()

        assertTrue(result.isEmpty())
    }

    @Test(expected = RuntimeException::class)
    fun `invoke propagates exception from repository`() = runTest {
        coEvery { repository.getOrganisationRepos(any(), any(), any()) } throws RuntimeException("Network error")

        useCase()
    }

    // --- Helpers ---

    private fun makeRepo(
        id: Long,
        stars: Int,
        isArchived: Boolean
    ) = Repository(
        id = id,
        name = "repo-$id",
        fullName = "square/repo-$id",
        description = "Description $id",
        htmlUrl = "https://github.com/square/repo-$id",
        stars = stars,
        forks = 0,
        language = "Kotlin",
        openIssues = 0,
        updatedAt = null,
        topics = emptyList(),
        isFork = false,
        isArchived = isArchived,
        ownerAvatarUrl = "",
        visibility = "public"
    )
}
