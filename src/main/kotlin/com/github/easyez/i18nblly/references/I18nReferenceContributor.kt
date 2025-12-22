package com.github.easyez.i18nblly.references

import com.github.easyez.i18nblly.hints.I18nKeyExtractorManager
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.json.psi.JsonFile
import com.intellij.json.psi.JsonObject
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.*
import com.intellij.util.ProcessingContext

class I18nReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            com.intellij.patterns.PlatformPatterns.psiElement(PsiElement::class.java),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(
                    element: PsiElement,
                    context: ProcessingContext
                ): Array<PsiReference> {
                    if (!isPossibleI18nElement(element)) return PsiReference.EMPTY_ARRAY

                    val results = I18nKeyExtractorManager.extract(element)
                    if (results.isEmpty()) return PsiReference.EMPTY_ARRAY
                    
                    return results.map { 
                        I18nReference(it.element, it.rangeInElement, it.key) 
                    }.toTypedArray()
                }
            }
        )
    }

    private fun isPossibleI18nElement(element: PsiElement): Boolean {
        if (element is JSLiteralExpression) return true
        val className = element.javaClass.name
        return className.contains("XmlAttributeValue") && className.contains("javascript")
    }
}

class I18nReference(element: PsiElement, textRange: TextRange, private val key: String) :
    PsiReferenceBase<PsiElement>(element, textRange) {

    override fun resolve(): PsiElement? {
        val project = element.project
        val settings = I18nSettingsState.getInstance(project).state
        val lang = settings.selectedLanguage
        if (lang.isEmpty()) return null

        val cachePath = "${project.basePath}/.idea/i18n-cache/$lang.json"
        val virtualFile = LocalFileSystem.getInstance().findFileByPath(cachePath) ?: return null
        val psiFile = PsiManager.getInstance(project).findFile(virtualFile) as? JsonFile ?: return null

        // 在 JSON 文件中精准寻找 key
        val topLevelValue = psiFile.topLevelValue as? JsonObject ?: return psiFile
        val property = topLevelValue.findProperty(key)
        return property ?: psiFile
    }
}
