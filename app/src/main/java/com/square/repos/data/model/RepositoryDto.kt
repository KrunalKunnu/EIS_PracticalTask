package com.square.repos.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object (DTO) representing the raw JSON response from the GitHub API.
 *
 * @author Krunal Pujara
 */
data class RepositoryDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("html_url") val htmlUrl: String,
    @SerializedName("stargazers_count") val stars: Int,
    @SerializedName("forks_count") val forks: Int,
    @SerializedName("language") val language: String?,
    @SerializedName("open_issues_count") val openIssues: Int,
    @SerializedName("watchers_count") val watchers: Int,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("topics") val topics: List<String>?,
    @SerializedName("visibility") val visibility: String?,
    @SerializedName("fork") val isFork: Boolean,
    @SerializedName("archived") val isArchived: Boolean,
    @SerializedName("owner") val owner: OwnerDto?
)

data class OwnerDto(
    @SerializedName("login") val login: String,
    @SerializedName("avatar_url") val avatarUrl: String
)
