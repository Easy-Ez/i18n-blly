package com.github.easyez.i18nblly.manager

import com.github.easyez.i18nblly.client.I18nClient
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.google.gson.GsonBuilder
import com.intellij.openapi.components.Service
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.io.FileUtil
import java.io.File

@Service(Service.Level.PROJECT)
class TranslationManager(private val project: Project) {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val cacheDir = File(project.basePath, ".idea/i18n-cache")
    private var memoryCache: Map<String, Map<String, String>> = emptyMap()

    init {
        loadFromCache()
    }

    fun sync(indicator: ProgressIndicator? = null) {
        val settings = I18nSettingsState.getInstance(project).state
        val variantId = settings.variantId
        val selectedLanguage = settings.selectedLanguage
        if (variantId.isEmpty() || selectedLanguage.isEmpty()) return

        indicator?.text = "Syncing Translations..."
        indicator?.isIndeterminate = false

        val allTranslations = mutableMapOf<String, MutableMap<String, String>>()
        var currentPage = 1
        var syncSuccess = false

        while (true) {
            indicator?.checkCanceled()
            indicator?.text2 = "Fetching page $currentPage..."
            
            val response = I18nClient.getResources(variantId, page = currentPage, limit = 100, languages = listOf(selectedLanguage)) ?: break
            syncSuccess = true
            val data = response.data
            
            val total = data.pagination.total
            val limit = data.pagination.limit
            val totalPages = if (total > 0) (total + limit - 1) / limit else 1
            indicator?.fraction = currentPage.toDouble() / totalPages

            data.results.forEach { result ->
                val code = result.resource.code
                result.translations.forEach { trans ->
                    allTranslations.getOrPut(trans.languageCode) { mutableMapOf() }[code] = trans.content
                }
            }

            if (!data.pagination.hasNextPage) break
            currentPage++
        }

        if (syncSuccess) {
            indicator?.text2 = "Saving to cache..."
            saveToCache(allTranslations)
            // 优化：内存中仅保留当前选择的语言，减少内存占用
            memoryCache = allTranslations
        }
    }

    private fun saveToCache(data: Map<String, Map<String, String>>) {
        if (!cacheDir.exists()) cacheDir.mkdirs()
        data.forEach { (lang, translations) ->
            val file = File(cacheDir, "$lang.json")
            FileUtil.writeToFile(file, gson.toJson(translations))
        }
    }

    private fun loadFromCache() {
        if (!cacheDir.exists()) return
        val selectedLanguage = I18nSettingsState.getInstance(project).state.selectedLanguage
        if (selectedLanguage.isEmpty()) {
            // 如果没选语言，尝试加载现有的所有缓存（或者不加载）
            // 这里为了稳妥，如果没有指定语言，我们就不加载内存缓存，等 sync 时拉取
            return
        }

        val file = File(cacheDir, "$selectedLanguage.json")
        if (!file.exists()) return

        try {
            val content = FileUtil.loadFile(file)
            val map: Map<String, String> = gson.fromJson(content, Map::class.java) as Map<String, String>
            memoryCache = mapOf(selectedLanguage to map)
        } catch (e: Exception) {
            // Log error
        }
    }

    fun getTranslation(key: String, lang: String? = null): String? {
        val targetLang = lang ?: I18nSettingsState.getInstance(project).state.selectedLanguage
        return memoryCache[targetLang]?.get(key)
    }

    fun getAllTranslations(lang: String? = null): Map<String, String> {
        val targetLang = lang ?: I18nSettingsState.getInstance(project).state.selectedLanguage
        return memoryCache[targetLang] ?: emptyMap()
    }

    fun updateTranslation(key: String, content: String, lang: String? = null) {
        val settings = I18nSettingsState.getInstance(project).state
        val targetLang = lang ?: settings.selectedLanguage
        if (targetLang.isEmpty()) return

        // 1. 更新内存缓存
        val currentTranslations = memoryCache[targetLang]?.toMutableMap() ?: mutableMapOf()
        currentTranslations[key] = content
        val newMemoryCache = memoryCache.toMutableMap()
        newMemoryCache[targetLang] = currentTranslations
        memoryCache = newMemoryCache

        // 2. 更新磁盘缓存
        val file = File(cacheDir, "$targetLang.json")
        try {
            if (!cacheDir.exists()) cacheDir.mkdirs()
            FileUtil.writeToFile(file, gson.toJson(currentTranslations))
        } catch (e: Exception) {
            // Log error
        }

        // 3. 远端同步预留
        // TODO: I18nClient.updateResource(settings.variantId, key, content, targetLang)
    }

    companion object {
        fun getInstance(project: Project): TranslationManager = project.getService(TranslationManager::class.java)
    }
}
