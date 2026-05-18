package com.square.repos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.square.repos.domain.model.Repository
import com.square.repos.domain.usecase.GetOrganisationReposUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel managing the state for the Repositories screen.
 * Handles fetching data, pagination, and local search filtering.
 *
 * @author Krunal Pujara
 */
@HiltViewModel
class RepositoriesViewModel @Inject constructor(
    private val getOrganisationReposUseCase: GetOrganisationReposUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<RepositoriesUiState>(RepositoriesUiState.Loading)
    val uiState: StateFlow<RepositoriesUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Raw list cached so filtering doesn't require re-fetching. */
    private var allRepositories: List<Repository> = emptyList()

    private var currentPage = 1
    private var isLastPage = false
    private var isFetchingMore = false
    private val perPage = 100

    init {
        loadRepositories()
    }

    fun loadRepositories(isRefresh: Boolean = false) {
        if (isRefresh) {
            currentPage = 1
            isLastPage = false
            allRepositories = emptyList()
        }
        viewModelScope.launch {
            if (isRefresh || allRepositories.isEmpty()) {
                _uiState.value = RepositoriesUiState.Loading
            }
            runCatching {
                getOrganisationReposUseCase(page = currentPage, perPage = perPage)
            }.onSuccess { repos ->
                if (repos.size < perPage) {
                    isLastPage = true
                }
                allRepositories = if (isRefresh) repos else allRepositories + repos
                
                _uiState.value = if (allRepositories.isEmpty()) {
                    RepositoriesUiState.Empty
                } else {
                    RepositoriesUiState.Success(filterRepos(_searchQuery.value, allRepositories))
                }
            }.onFailure { error ->
                if (allRepositories.isEmpty()) {
                    _uiState.value = RepositoriesUiState.Error(
                        message = error.message ?: "An unexpected error occurred."
                    )
                }
            }
        }
    }

    fun loadMore() {
        if (isLastPage || isFetchingMore || _uiState.value is RepositoriesUiState.Loading) return
        isFetchingMore = true
        currentPage++
        
        viewModelScope.launch {
            runCatching {
                getOrganisationReposUseCase(page = currentPage, perPage = perPage)
            }.onSuccess { repos ->
                if (repos.size < perPage) {
                    isLastPage = true
                }
                allRepositories = allRepositories + repos
                
                _uiState.value = RepositoriesUiState.Success(filterRepos(_searchQuery.value, allRepositories))
                isFetchingMore = false
            }.onFailure { error ->
                currentPage-- // revert page so we can try again
                isFetchingMore = false
            }
        }
    }

    fun onQueryChanged(query: String) {
        _searchQuery.update { query }
        if (allRepositories.isNotEmpty()) {
            val filtered = filterRepos(query, allRepositories)
            _uiState.value = if (filtered.isEmpty()) {
                RepositoriesUiState.Empty
            } else {
                RepositoriesUiState.Success(filtered)
            }
        }
    }

    private fun filterRepos(query: String, repos: List<Repository>): List<Repository> {
        if (query.isBlank()) return repos
        val lowerQuery = query.lowercase()
        return repos.filter { repo ->
            repo.name.lowercase().contains(lowerQuery) ||
                repo.description.lowercase().contains(lowerQuery) ||
                repo.language?.lowercase()?.contains(lowerQuery) == true ||
                repo.topics.any { it.lowercase().contains(lowerQuery) }
        }
    }
}

/**
 * Sealed interface representing every possible UI state for the repositories screen.
 * Using a sealed interface (vs class) allows implementing it with data objects/classes.
 */
sealed interface RepositoriesUiState {
    data object Loading : RepositoriesUiState
    data object Empty : RepositoriesUiState
    data class Success(val repositories: List<Repository>) : RepositoriesUiState
    data class Error(val message: String) : RepositoriesUiState
}
