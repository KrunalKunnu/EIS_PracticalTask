package com.square.repos.data.api

import com.square.repos.data.model.RepositoryDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface defining the GitHub API endpoints.
 *
 * @author Krunal Pujara
 */
interface GitHubApiService {

    @GET("orgs/{org}/repos")
    suspend fun getOrganisationRepos(
        @Path("org") org: String,
        @Query("type") type: String = "public",
        @Query("sort") sort: String = "updated",
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): List<RepositoryDto>
}
