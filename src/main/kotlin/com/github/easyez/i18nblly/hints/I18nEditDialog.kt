package com.github.easyez.i18nblly.hints

import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.BottomGap
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent

class I18nEditDialog(
    private val project: Project,
    private val key: String,
    private val initialContent: String
) : DialogWrapper(project) {

    private val contentTextArea = JBTextArea(initialContent).apply {
        lineWrap = true
        wrapStyleWord = true
        rows = 4
        columns = 50
    }
    private val settings = I18nSettingsState.getInstance(project).state

    init {
        title = "Edit Translation"
        setOKButtonText("Save")
        init()
    }

    override fun createCenterPanel(): JComponent {
        return panel {
            row("Key:") {
                label(key).bold().applyToComponent {
                    (this as? com.intellij.ui.components.JBLabel)?.setCopyable(true)
                }
            }
            row("Language:") {
                label(settings.selectedLanguage)
            }
            
            separator()
            
            row("Content:") {
            }.bottomGap(BottomGap.SMALL)
            
            row {
                scrollCell(contentTextArea)
                    .align(Align.FILL)
            }.resizableRow()
            
            collapsibleGroup("Context Details") {
                row("Project ID:") { label(settings.projectId.ifEmpty { "Not set" }) }
                row("Variant ID:") { label(settings.variantId.ifEmpty { "Not set" }) }
            }.apply { expanded = true }
        }
    }

    fun getContent(): String = contentTextArea.text

    fun getContext() = mapOf(
        "projectId" to settings.projectId,
        "variantId" to settings.variantId,
        "language" to settings.selectedLanguage
    )
}
