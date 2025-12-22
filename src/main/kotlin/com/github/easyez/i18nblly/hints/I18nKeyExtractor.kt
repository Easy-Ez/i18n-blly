package com.github.easyez.i18nblly.hints

import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSConditionalExpression
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiRecursiveElementWalkingVisitor

data class I18nKeyResult(
    val element: PsiElement,
    val key: String,
    val rangeInElement: TextRange
)

interface I18nKeyExtractor {
    fun extract(element: PsiElement): List<I18nKeyResult>
}

object I18nKeyExtractorManager {
    private val extractors = listOf(
        TCallExtractor(),
        TransComponentExtractor()
    )

    fun extract(element: PsiElement): List<I18nKeyResult> {
        return extractors.flatMap { it.extract(element) }
    }
}

class TCallExtractor : I18nKeyExtractor {
    override fun extract(element: PsiElement): List<I18nKeyResult> {
        if (element is JSLiteralExpression && element.isQuotedLiteral) {
            // 检查父级或更高一级是否是 t() 调用
            // 1. t('key') -> JSLiteralExpression -> JSArgumentList -> JSCallExpression
            val parent2 = element.parent?.parent
            if (parent2 is JSCallExpression && isTCall(parent2)) {
                return createResult(element)
            }

            // 2. t(cond ? 'key1' : 'key2') -> JSLiteralExpression -> JSConditionalExpression -> JSArgumentList -> JSCallExpression
            val parent3 = element.parent?.parent?.parent
            if (parent3 is JSCallExpression && isTCall(parent3)) {
                return createResult(element)
            }
        }
        return emptyList()
    }

    private fun isTCall(element: JSCallExpression): Boolean {
        val methodName = element.methodExpression?.text
        return methodName == "t" || methodName?.endsWith(".t") == true
    }

    private fun createResult(element: JSLiteralExpression): List<I18nKeyResult> {
        val key = element.stringValue ?: return emptyList()
        return listOf(I18nKeyResult(element, key, TextRange(1, element.textLength - 1)))
    }
}

class TransComponentExtractor : I18nKeyExtractor {
    override fun extract(element: PsiElement): List<I18nKeyResult> {
        // 场景 1: i18nKey="key" -> element 是 JSXmlAttributeValue (反射识别)
        // 场景 2: i18nKey={'key'} -> element 是 JSLiteralExpression

        if (element is JSLiteralExpression && element.isQuotedLiteral) {
            if (isInsideTransI18nKey(element)) {
                val key = element.stringValue ?: return emptyList()
                return listOf(I18nKeyResult(element, key, TextRange(1, element.textLength - 1)))
            }
        }

        if (isJSXmlAttributeValue(element)) {
            if (isInsideTransI18nKey(element)) {
                val text = element.text.trim('\"', '\'')
                if (text.isNotEmpty() && !text.contains("{") && !text.contains("}")) {
                    val originalText = element.text
                    val start = if (originalText.startsWith("\"") || originalText.startsWith("'")) 1 else 0
                    val end = if (originalText.endsWith("\"") || originalText.endsWith("'")) originalText.length - 1 else originalText.length
                    return listOf(I18nKeyResult(element, text, TextRange(start, end)))
                }
            }
        }

        return emptyList()
    }

    private fun isInsideTransI18nKey(element: PsiElement): Boolean {
        var curr: PsiElement? = element
        // 向上寻找直到找到 i18nKey 属性
        while (curr != null && curr !is com.intellij.psi.PsiFile) {
            if (isTransI18nKeyAttribute(curr)) return true
            curr = curr.parent
        }
        return false
    }

    private fun isTransI18nKeyAttribute(element: PsiElement): Boolean {
        val name = try {
            val elementClass = element.javaClass
            if (elementClass.name.contains("XmlAttribute") && elementClass.name.contains("javascript")) {
                elementClass.getMethod("getName").invoke(element) as? String
            } else null
        } catch (e: Exception) {
            null
        }
        return name == "i18nKey"
    }

    private fun isJSXmlAttributeValue(element: PsiElement): Boolean {
        val className = element.javaClass.name
        return className.contains("XmlAttributeValue") && className.contains("javascript")
    }
}
