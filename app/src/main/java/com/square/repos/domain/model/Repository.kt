package com.square.repos.domain.model

/**
 * Core business model representing a GitHub repository.
 * Contains only the fields required by the UI layer.
 *
 * @author Krunal Pujara
 */
data class Repository(
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String,
    val htmlUrl: String,
    val stars: Int,
    val forks: Int,
    val language: String?,
    val openIssues: Int,
    val updatedAt: String?,
    val topics: List<String>,
    val isFork: Boolean,
    val isArchived: Boolean,
    val ownerAvatarUrl: String,
    val visibility: String
)
