package com.square.repos.domain.usecase

import com.square.repos.domain.model.Repository
import com.square.repos.domain.repository.RepositoryRepository
import javax.inject.Inject

/**
 * Use case that retrieves repositories for a given GitHub organization.
 * 
 * @author Krunal Pujara
 */
class GetOrganisationReposUseCase @Inject constructor(
    private val repository: RepositoryRepository
) {
    /**
     * Fetches repos for [org] and returns them in the order provided by the API.
     */
    suspend operator fun invoke(org: String = "square", page: Int = 1, perPage: Int = 100): List<Repository> {
        return repository.getOrganisationRepos(org, page, perPage)
    }
}
