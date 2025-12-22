package com.github.easyez.i18nblly.hints

import com.github.easyez.i18nblly.manager.TranslationManager
import com.intellij.codeInsight.hints.*
import com.intellij.lang.Language
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import javax.swing.JComponent
import javax.swing.JPanel

@Suppress("UnstableApiUsage")
class I18nInlayHintsProvider : InlayHintsProvider<NoSettings> {
    private val extractors = listOf(
        TCallExtractor(),
        TransComponentExtractor()
    )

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
            extractors.forEach { extractor ->
                extractor.extract(element).forEach { result ->
                    addHint(result.element, result.key, sink)
                }
            }
            return true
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
