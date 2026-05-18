package com.square.repos.presentation

import app.cash.turbine.test
import com.square.repos.domain.model.Repository
import com.square.repos.domain.usecase.GetOrganisationReposUseCase
import com.square.repos.presentation.viewmodel.RepositoriesUiState
import com.square.repos.presentation.viewmodel.RepositoriesViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [RepositoriesViewModel].
 *
 * Uses Turbine to assert on StateFlow emissions in a concise, readable way.
 * Uses a [StandardTestDispatcher] to control coroutine execution deterministically.
 *
 * Tests cover:
 *  - Loading → Success transition
 *  - Loading → Error transition
 *  - Loading → Empty (no repos) transition
 *  - Search filtering (by name, description, language)
 *  - Search with no matches → Empty state
 *  - Retry after error
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RepositoriesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var useCase: GetOrganisationReposUseCase
    private lateinit var viewModel: RepositoriesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        useCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { useCase(any(), any(), any()) } returns emptyList()
        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            // First emission is Loading (before coroutine runs)
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState transitions from Loading to Success when repos loaded`() = runTest {
        val repos = listOf(makeRepo(1), makeRepo(2))
        coEvery { useCase(any(), any(), any()) } returns repos

        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            val success = awaitItem() as RepositoriesUiState.Success
            assertEquals(2, success.repositories.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState is Error when use case throws`() = runTest {
        coEvery { useCase(any(), any(), any()) } throws RuntimeException("No internet")

        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            val error = awaitItem() as RepositoriesUiState.Error
            assertEquals("No internet", error.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState is Empty when use case returns empty list`() = runTest {
        coEvery { useCase(any(), any(), any()) } returns emptyList()

        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue(awaitItem() is RepositoriesUiState.Empty)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onQueryChanged filters repos by name`() = runTest {
        val repos = listOf(
            makeRepo(1, name = "okhttp"),
            makeRepo(2, name = "retrofit"),
            makeRepo(3, name = "leakcanary")
        )
        coEvery { useCase(any(), any(), any()) } returns repos
        viewModel = RepositoriesViewModel(useCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem() // consume current Success state
            viewModel.onQueryChanged("retrofit")
            val filtered = awaitItem() as RepositoriesUiState.Success
            assertEquals(1, filtered.repositories.size)
            assertEquals("retrofit", filtered.repositories.first().name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onQueryChanged filters repos by language`() = runTest {
        val repos = listOf(
            makeRepo(1, name = "okhttp", language = "Java"),
            makeRepo(2, name = "wire", language = "Kotlin"),
        )
        coEvery { useCase(any(), any(), any()) } returns repos
        viewModel = RepositoriesViewModel(useCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onQueryChanged("kotlin")
            val filtered = awaitItem() as RepositoriesUiState.Success
            assertEquals(1, filtered.repositories.size)
            assertEquals("wire", filtered.repositories.first().name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onQueryChanged with no matching repos returns Empty state`() = runTest {
        coEvery { useCase(any(), any(), any()) } returns listOf(makeRepo(1, name = "okhttp"))
        viewModel = RepositoriesViewModel(useCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onQueryChanged("xyznotfound")
            assertTrue(awaitItem() is RepositoriesUiState.Empty)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadRepositories retries after error`() = runTest {
        val repos = listOf(makeRepo(1))
        coEvery { useCase(any(), any(), any()) }
            .throwsMany(listOf(RuntimeException("Fail")))
            .andThen(repos)

        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue(awaitItem() is RepositoriesUiState.Error)

            viewModel.loadRepositories()
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue(awaitItem() is RepositoriesUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadMore fetches next page and appends to the list`() = runTest {
        val page1Repos = (1..100).map { makeRepo(it.toLong()) }
        val page2Repos = listOf(makeRepo(101))
        
        // Mock page 1
        coEvery { useCase(any(), 1, any()) } returns page1Repos
        // Mock page 2
        coEvery { useCase(any(), 2, any()) } returns page2Repos

        viewModel = RepositoriesViewModel(useCase)

        viewModel.uiState.test {
            // Initial load
            assertTrue(awaitItem() is RepositoriesUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            val state1 = awaitItem() as RepositoriesUiState.Success
            assertEquals(100, state1.repositories.size)

            // Trigger loadMore
            viewModel.loadMore()
            testDispatcher.scheduler.advanceUntilIdle()
            
            // The state should now have 101 items
            val state2 = awaitItem() as RepositoriesUiState.Success
            assertEquals(101, state2.repositories.size)
            assertEquals(101L, state2.repositories[100].id)
            
            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Helpers ---

    private fun makeRepo(
        id: Long,
        name: String = "repo-$id",
        language: String? = "Kotlin"
    ) = Repository(
        id = id,
        name = name,
        fullName = "square/$name",
        description = "Description for $name",
        htmlUrl = "https://github.com/square/$name",
        stars = 100,
        forks = 10,
        language = language,
        openIssues = 0,
        updatedAt = null,
        topics = emptyList(),
        isFork = false,
        isArchived = false,
        ownerAvatarUrl = "",
        visibility = "public"
    )
}
