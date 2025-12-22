package com.github.easyez.i18nblly.hints

import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSConditionalExpression
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiRecursiveElementWalkingVisitor

data class I18nKeyResult(
    val element: PsiElement,
    val key: String
)

interface I18nKeyExtractor {
    fun extract(element: PsiElement): List<I18nKeyResult>
}

class TCallExtractor : I18nKeyExtractor {
    override fun extract(element: PsiElement): List<I18nKeyResult> {
        val results = mutableListOf<I18nKeyResult>()
        if (element is JSCallExpression) {
            val methodName = element.methodExpression?.text
            if (methodName == "t" || methodName?.endsWith(".t") == true) {
                val args = element.arguments
                if (args.isNotEmpty()) {
                    results.addAll(processArgument(args[0]))
                }
            }
        }
        return results
    }

    private fun processArgument(arg: PsiElement): List<I18nKeyResult> {
        val results = mutableListOf<I18nKeyResult>()
        when (arg) {
            is JSLiteralExpression -> {
                if (arg.isQuotedLiteral) {
                    arg.stringValue?.let { results.add(I18nKeyResult(arg, it)) }
                }
            }
            is JSConditionalExpression -> {
                try {
                    val thenExpr = arg.javaClass.getMethod("getThen").invoke(arg) as? PsiElement
                    val elseExpr = arg.javaClass.getMethod("getElse").invoke(arg) as? PsiElement
                    if (thenExpr is JSLiteralExpression && thenExpr.isQuotedLiteral) {
                        thenExpr.stringValue?.let { results.add(I18nKeyResult(thenExpr, it)) }
                    }
                    if (elseExpr is JSLiteralExpression && elseExpr.isQuotedLiteral) {
                        elseExpr.stringValue?.let { results.add(I18nKeyResult(elseExpr, it)) }
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
        return results
    }
}

class TransComponentExtractor : I18nKeyExtractor {
    override fun extract(element: PsiElement): List<I18nKeyResult> {
        val elementClass = element.javaClass
        // 尝试通过反射识别 JSXmlAttribute，因为直接引用可能存在类加载问题
        if (elementClass.name.contains("XmlAttribute") && elementClass.name.contains("javascript")) {
            try {
                val name = elementClass.getMethod("getName").invoke(element) as? String
                if (name == "i18nKey") {
                    val valueElement = elementClass.getMethod("getValueElement").invoke(element) as? PsiElement
                    if (valueElement != null) {
                        return extractFromValueElement(valueElement)
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
        return emptyList()
    }

    private fun extractFromValueElement(valueElement: PsiElement): List<I18nKeyResult> {
        val results = mutableListOf<I18nKeyResult>()
        
        valueElement.accept(object : PsiRecursiveElementWalkingVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is JSLiteralExpression && element.isQuotedLiteral) {
                    element.stringValue?.let { results.add(I18nKeyResult(element, it)) }
                }
                super.visitElement(element)
            }
        })

        if (results.isEmpty()) {
            val text = valueElement.text.trim('\"', '\'')
            if (text.isNotEmpty() && !text.contains("{") && !text.contains("}")) {
                results.add(I18nKeyResult(valueElement, text))
            }
        }
        
        return results
    }
}
