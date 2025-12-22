package com.github.easyez.i18nblly.references

import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.json.psi.JsonFile
import com.intellij.json.psi.JsonObject
import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.*
import com.intellij.util.ProcessingContext

class I18nReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            com.intellij.patterns.PlatformPatterns.psiElement(JSLiteralExpression::class.java),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(
                    element: PsiElement,
                    context: ProcessingContext
                ): Array<PsiReference> {
                    val literal = element as JSLiteralExpression
                    if (!literal.isQuotedLiteral) return PsiReference.EMPTY_ARRAY

                    // 检查是否在 t() 调用中
                    val parent = element.parent?.parent // JSLiteralExpression -> JSArgumentList -> JSCallExpression
                    if (parent is JSCallExpression) {
                        val methodName = parent.methodExpression?.text
                        if (methodName == "t" || methodName?.endsWith(".t") == true) {
                            val key = literal.stringValue ?: return PsiReference.EMPTY_ARRAY
                            return arrayOf(I18nReference(element, TextRange(1, element.textLength - 1), key))
                        }
                    }
                    return PsiReference.EMPTY_ARRAY
                }
            }
        )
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
