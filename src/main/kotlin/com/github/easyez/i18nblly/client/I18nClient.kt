package com.github.easyez.i18nblly.client

import com.github.easyez.i18nblly.auth.CredentialManager
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

object I18nClient {
    private val client = OkHttpClient()
    private val gson = Gson()
    private const val BASE_URL = "https://meerkat.aftership.org/meerkat/v2/employee"

    fun getLanguages(): LanguageResponse? {
        return makeRequest("$BASE_URL/languages?limit=99", LanguageResponse::class.java)
    }

    fun getProjects(): ProjectResponse? {
        return makeRequest("$BASE_URL/projects?limit=99", ProjectResponse::class.java)
    }

    fun getVariants(projectCode: String): VariantResponse? {
        return makeRequest("$BASE_URL/projects/$projectCode/variants?type=unstable", VariantResponse::class.java)
    }

    fun getResources(variantId: String, page: Int = 1, limit: Int = 100, languages: List<String>? = null): ResourceResponse? {
        var url = "$BASE_URL/variants/$variantId/resources?page=$page&limit=$limit"
        if (!languages.isNullOrEmpty()) {
            val languagesParam = languages.joinToString(",")
            url += "&languages=$languagesParam"
        }
        return makeRequest(url, ResourceResponse::class.java)
    }

    fun createResource(variantId: String, key: String, content: String, languageCode: String): Boolean {
        // TODO: Implement actual API call once curl/spec is provided
        // Example: POST /variants/{variantId}/resources
        println("API Placeholder: Creating resource $key in $variantId for $languageCode with content: $content")
        return true
    }

    private fun <T> makeRequest(url: String, responseClass: Class<T>): T? {
        val token = CredentialManager.getAccessToken() ?: return null
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        println("HTTP Request Curl: ${request.toCurl()}")

        return try {
            client.newCall(request).execute().use { response ->
                if (response.code == 401) {
                    println("Token expired (401). Clearing credentials.")
                    CredentialManager.clear() // 清除过期 Token
                    return null
                }
                if (!response.isSuccessful) {
                    println("API Request failed: ${response.code} ${response.message}")
                    return null
                }
                val body = response.body?.string() ?: return null
                gson.fromJson(body, responseClass)
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    private fun Request.toCurl(): String {
        val command = StringBuilder("curl -X $method")
        // filter Authorization header
        for (name in headers.names()) {
            if (name == "Authorization") continue
            for (value in headers.values(name)) {
                val escapedValue = value.replace("'", "'\\''")
                command.append(" -H '$name: $escapedValue'")
            }
        }
        command.append(" '$url'")
        return command.toString()
    }
}
