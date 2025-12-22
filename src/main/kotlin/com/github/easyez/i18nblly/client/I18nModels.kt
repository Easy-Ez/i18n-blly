package com.github.easyez.i18nblly.client

import com.google.gson.annotations.SerializedName

// Common Response Meta
data class Meta(
    val code: Int,
    val type: String,
    val message: String
)

data class Pagination(
    val total: Int,
    val page: Int,
    val limit: Int,
    @SerializedName("has_next_page") val hasNextPage: Boolean
)

// Languages
data class LanguageResponse(
    val meta: Meta,
    val data: LanguageData
)

data class LanguageData(
    val languages: List<Language>,
    val pagination: Pagination
)

data class Language(
    @SerializedName("language_id") val languageId: String,
    val name: String,
    val code: String
)

// Projects
data class ProjectResponse(
    val meta: Meta,
    val data: ProjectData
)

data class ProjectData(
    val projects: List<I18nProject>,
    val pagination: Pagination
)

data class I18nProject(
    @SerializedName("project_id") val projectId: String,
    val name: String,
    val code: String,
    val languages: List<String>
)

// Variants
data class VariantResponse(
    val meta: Meta,
    val data: VariantData
)

data class VariantData(
    val variants: List<I18nVariant>,
    val releases: List<I18nRelease>? = null
)

data class I18nVariant(
    @SerializedName("variant_id") val variantId: String,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("project_code") val projectCode: String
)

data class I18nRelease(
    @SerializedName("release_id") val releaseId: String,
    @SerializedName("variant_id") val variantId: String
)

// Resources
data class ResourceResponse(
    val meta: Meta,
    val data: ResourceData
)

data class ResourceData(
    @SerializedName("variant_id") val variantId: String,
    val results: List<ResourceResult>,
    val pagination: Pagination
)

data class ResourceResult(
    val resource: ResourceInfo,
    val translations: List<TranslationInfo>
)

data class ResourceInfo(
    @SerializedName("resource_id") val resourceId: String,
    val code: String
)

data class TranslationInfo(
    @SerializedName("language_code") val languageCode: String,
    val content: String
)
