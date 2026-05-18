package com.square.repos.data.repository

import com.square.repos.data.api.GitHubApiService
import com.square.repos.data.model.RepositoryDto
import com.square.repos.domain.model.Repository
import com.square.repos.domain.repository.RepositoryRepository
import javax.inject.Inject

/**
 * Implementation of [RepositoryRepository].
 * Handles fetching repositories from the GitHub API and mapping them to our domain models.
 *
 * @author Krunal Pujara
 */
class RepositoryRepositoryImpl @Inject constructor(
    private val apiService: GitHubApiService
) : RepositoryRepository {

    override suspend fun getOrganisationRepos(org: String, page: Int, perPage: Int): List<Repository> {
        return apiService.getOrganisationRepos(org = org, page = page, perPage = perPage).map { it.toDomain() }
    }

    // ---- Mapper DTO → Domain ----

    private fun RepositoryDto.toDomain() = Repository(
        id = id,
        name = name,
        fullName = fullName,
        description = description.orEmpty(),
        htmlUrl = htmlUrl,
        stars = stars,
        forks = forks,
        language = language,
        openIssues = openIssues,
        updatedAt = updatedAt,
        topics = topics.orEmpty(),
        isFork = isFork,
        isArchived = isArchived,
        ownerAvatarUrl = owner?.avatarUrl.orEmpty(),
        visibility = visibility.orEmpty()
    )
}
