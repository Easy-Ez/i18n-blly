package com.github.easyez.i18nblly.manager

import com.github.easyez.i18nblly.client.I18nClient
import com.github.easyez.i18nblly.client.ResourceResult
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.google.gson.GsonBuilder
import com.intellij.openapi.components.Service
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.io.FileUtil
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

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

        val allTranslations = ConcurrentHashMap<String, ConcurrentHashMap<String, String>>()
        
        // 1. 获取第一页以确定总页数
        indicator?.text = "Syncing Translations: Fetching page 1..."
        val firstResponse = I18nClient.getResources(variantId, page = 1, limit = 100, languages = listOf(selectedLanguage)) ?: return
        val data = firstResponse.data
        val total = data.pagination.total
        val limit = data.pagination.limit
        val totalPages = if (total > 0) (total + limit - 1) / limit else 1
        
        indicator?.fraction = 1.0 / totalPages
        processResults(data.results, allTranslations)

        if (totalPages > 1) {
            // 根据 CPU 核心数自动设置并行数量，最小 2，最大 8
            val cores = Runtime.getRuntime().availableProcessors()
            val threadCount = cores.coerceIn(2, 8)
            val executor = Executors.newFixedThreadPool(threadCount)
            val finishedPages = AtomicInteger(1)

            try {
                val futures = (2..totalPages).map { page ->
                    CompletableFuture.runAsync({
                        indicator?.checkCanceled()
                        
                        val response = I18nClient.getResources(variantId, page = page, limit = 100, languages = listOf(selectedLanguage))
                        response?.data?.results?.let { processResults(it, allTranslations) }
                        
                        val done = finishedPages.incrementAndGet()
                        indicator?.text = "Syncing Translations: $done/$totalPages pages finished"
                        indicator?.fraction = done.toDouble() / totalPages
                    }, executor)
                }
                CompletableFuture.allOf(*futures.toTypedArray()).join()
            } finally {
                executor.shutdown()
            }
        }

        indicator?.text = "Syncing Translations: Saving to cache..."
        saveToCache(allTranslations)
        // 优化：内存中仅保留当前选择的语言，减少内存占用
        memoryCache = allTranslations
    }

    private fun processResults(results: List<ResourceResult>, allTranslations: ConcurrentHashMap<String, ConcurrentHashMap<String, String>>) {
        results.forEach { result ->
            val code = result.resource.code
            result.translations.forEach { trans ->
                allTranslations.computeIfAbsent(trans.languageCode) { ConcurrentHashMap() }[code] = trans.content
            }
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
