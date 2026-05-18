package com.square.repos.domain.repository

import com.square.repos.domain.model.Repository

/**
 * Interface defining data operations for repositories.
 *
 * @author Krunal Pujara
 */
interface RepositoryRepository {

    /**
     * Returns a list of repositories for the given GitHub organisation.
     * Throws an exception on network/parsing errors; callers should handle accordingly.
     */
    suspend fun getOrganisationRepos(org: String, page: Int = 1, perPage: Int = 100): List<Repository>
}
