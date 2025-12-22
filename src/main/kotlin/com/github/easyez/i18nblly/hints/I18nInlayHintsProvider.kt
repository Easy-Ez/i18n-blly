package com.github.easyez.i18nblly.hints

import com.github.easyez.i18nblly.manager.TranslationManager
import com.intellij.codeInsight.hints.*
import com.intellij.lang.Language
import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.lang.javascript.psi.JSConditionalExpression
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import javax.swing.JComponent
import javax.swing.JPanel

@Suppress("UnstableApiUsage")
class I18nInlayHintsProvider : InlayHintsProvider<NoSettings> {
    override fun createConfigurable(settings: NoSettings): ImmediateConfigurable = object : ImmediateConfigurable {
        override fun createComponent(listener: ChangeListener): JComponent = JPanel()
    }

    override fun createSettings(): NoSettings = NoSettings()

    override val name: String = "I18n Blly Hints"
    override val key: SettingsKey<NoSettings> = SettingsKey("i18n.blly.hints")
    override val previewText: String? = "t('user.name')"

    override val isVisibleInSettings: Boolean = true
    
    override fun getCollectorFor(
        file: PsiFile,
        editor: Editor,
        settings: NoSettings,
        sink: InlayHintsSink
    ): InlayHintsCollector = object : FactoryInlayHintsCollector(editor) {
        override fun collect(element: PsiElement, editor: Editor, sink: InlayHintsSink): Boolean {
            if (element is JSCallExpression) {
                val methodName = element.methodExpression?.text
                
                if (methodName == "t" || methodName?.endsWith(".t") == true) {
                    val args = element.arguments
                    if (args.isNotEmpty()) {
                        processArgument(args[0], sink)
                    }
                }
            }
            return true
        }

        private fun processArgument(arg: PsiElement, sink: InlayHintsSink) {
            when (arg) {
                is JSLiteralExpression -> {
                    if (arg.isQuotedLiteral) {
                        val key = arg.stringValue
                        if (key != null) {
                            addHint(arg, key, sink)
                        }
                    }
                }
                is JSConditionalExpression -> {
                    // Handle t(cond ? 'key1' : 'key2')
                    val thenExpr = arg.javaClass.getMethod("getThen").invoke(arg) as? PsiElement
                    val elseExpr = arg.javaClass.getMethod("getElse").invoke(arg) as? PsiElement
                    if (thenExpr is JSLiteralExpression && thenExpr.isQuotedLiteral) {
                        addHint(thenExpr, thenExpr.stringValue ?: "", sink)
                    }
                    if (elseExpr is JSLiteralExpression && elseExpr.isQuotedLiteral) {
                        addHint(elseExpr, elseExpr.stringValue ?: "", sink)
                    }
                }
            }
        }

        private fun addHint(element: PsiElement, key: String, sink: InlayHintsSink) {
            val translation = TranslationManager.getInstance(element.project).getTranslation(key)
            if (translation != null) {
                val presentation = factory.roundWithBackground(factory.text(": $translation"))
                sink.addInlineElement(element.textRange.endOffset, true, presentation, false)
            }
        }
    }
}

data class NoSettings(val unused: Boolean = false)
