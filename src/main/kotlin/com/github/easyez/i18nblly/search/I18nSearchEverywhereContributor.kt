package com.github.easyez.i18nblly.search

import com.github.easyez.i18nblly.hints.I18nKeyExtractorManager
import com.github.easyez.i18nblly.manager.TranslationManager
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.ide.actions.searcheverywhere.SearchEverywhereContributor
import com.intellij.ide.actions.searcheverywhere.SearchEverywhereContributorFactory
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiSearchHelper
import com.intellij.psi.search.UsageSearchContext
import com.intellij.ui.ColoredListCellRenderer
import com.intellij.ui.SimpleTextAttributes
import com.intellij.util.Processor
import javax.swing.JList
import javax.swing.ListCellRenderer

class I18nSearchEverywhereContributorFactory : SearchEverywhereContributorFactory<Any> {
    override fun createContributor(initEvent: AnActionEvent): SearchEverywhereContributor<Any> {
        return I18nSearchEverywhereContributor(initEvent.project!!)
    }
}

class I18nSearchEverywhereContributor(private val project: Project) : SearchEverywhereContributor<Any>, DumbAware {
    private val LOG = Logger.getInstance(I18nSearchEverywhereContributor::class.java)

    override fun getSearchProviderId(): String = "i18n.blly.search"

    override fun getGroupName(): String = "I18n"

    override fun getFullGroupName(): String = "I18n"

    override fun getSortWeight(): Int = 50

    override fun showInFindResults(): Boolean = true

    override fun isShownInSeparateTab(): Boolean = true

    override fun fetchElements(pattern: String, progressIndicator: ProgressIndicator, consumer: Processor<in Any>) {
        if (pattern.isEmpty()) return

        val settings = I18nSettingsState.getInstance(project).state
        val threshold = settings.similarityThreshold.toDouble() / 100.0
        val translations = TranslationManager.getInstance(project).getAllTranslations()

        if (translations.isEmpty()) {
            LOG.warn("[I18nSearch] No translations found in memory. Please run 'Sync Translations' action first.")
            return
        }

        // 第一层：文案匹配
        LOG.info("[I18nSearch] fetchElements: pattern='$pattern', threshold=$threshold")
        val matchedKeys = translations.entries.asSequence()
            .map { entry ->
                // 先看是否包含
                if (entry.value.contains(pattern, ignoreCase = true)) {
                    MatchedKey(entry.key, entry.value, 1.0)
                } else {
                    // 再看余弦相似度
                    val sim = I18nSimilarityUtils.calculateCosineSimilarity(pattern, entry.value)
                    if (sim >= threshold) {
                        LOG.debug("[I18nSearch] Match: Pattern: '$pattern', Key: '${entry.key}', Similarity: $sim")
                    }
                    MatchedKey(entry.key, entry.value, sim)
                }
            }
            .filter { it.similarity >= threshold }
            .sortedByDescending { it.similarity }
            .toList()

        for (item in matchedKeys) {
            progressIndicator.checkCanceled()
            val key = item.key
            val content = item.content


            // 如果正在索引，则跳过源码溯源，因为 PsiSearchHelper 需要索引
            if (DumbService.isDumb(project)) continue

            // 第二层：源码溯源
            ReadAction.run<Exception> {
                PsiSearchHelper.getInstance(project).processElementsWithWord(
                    { element, offset ->
                        progressIndicator.checkCanceled()
                        val results = I18nKeyExtractorManager.extract(element)
                        val match = results.find { it.key == key }
                        if (match != null) {
                            val psiFile = element.containingFile
                            val fileName = psiFile.name
                            val document = PsiDocumentManager.getInstance(project).getDocument(psiFile)
                            val lineNumber =
                                if (document != null) document.getLineNumber(element.textRange.startOffset) + 1 else 0

                            consumer.process(
                                I18nCodeResult(
                                    element,
                                    key,
                                    content,
                                    match.rangeInElement,
                                    fileName,
                                    lineNumber
                                )
                            )
                        }
                        true
                    },
                    GlobalSearchScope.projectScope(project),
                    key,
                    UsageSearchContext.IN_STRINGS,
                    true
                )
            }
        }
    }

    override fun getElementsRenderer(): ListCellRenderer<in Any> {
        return object : ColoredListCellRenderer<Any>() {
            override fun customizeCellRenderer(
                list: JList<out Any>,
                value: Any,
                index: Int,
                selected: Boolean,
                hasFocus: Boolean
            ) {
                when (value) {
                    is I18nCodeResult -> {
                        append("${value.fileName}:${value.lineNumber}", SimpleTextAttributes.REGULAR_BOLD_ATTRIBUTES)
                        append("  (Key: ${value.key})", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                        //  原始文案内容可能特别长,我们只展示前 50 个字符, 剩余...
                        append("  ${value.content.take(50)}...", SimpleTextAttributes.REGULAR_ATTRIBUTES)
                    }
                }
            }
        }
    }

    override fun processSelectedItem(selected: Any, modifiers: Int, searchText: String): Boolean {
        when (selected) {
            is I18nCodeResult -> {
                // 直接跳转到代码行
                val nav = selected.element as? com.intellij.pom.Navigatable
                nav?.navigate(true)
            }
        }
        return true
    }
}

data class MatchedKey(val key: String, val content: String, val similarity: Double)

data class I18nCodeResult(
    val element: PsiElement,
    val key: String,
    val content: String,
    val rangeInElement: TextRange,
    val fileName: String,
    val lineNumber: Int
)
