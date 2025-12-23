package com.github.easyez.i18nblly.dialogs

import com.github.easyez.i18nblly.manager.TranslationManager
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.BottomGap
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent

class ExtractI18nDialog(
    private val project: Project,
    private val initialValue: String
) : DialogWrapper(project) {

    private val keyField = JBTextField()
    private val valueTextArea = JBTextArea(initialValue).apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
        rows = 3
        columns = 50
    }
    private val settings = I18nSettingsState.getInstance(project).state
    private val translationManager = TranslationManager.getInstance(project)

    init {
        title = "Extract to I18n"
        setOKButtonText("Extract")
        init()
    }

    override fun createCenterPanel(): JComponent {
        return panel {
            row("Key (Required):") {
                cell(keyField)
                    .align(Align.FILL)
                    .focused()
                    .comment("e.g. common.save_button")
            }
            
            row("Value:") {
            }.bottomGap(BottomGap.SMALL)

            row {
                scrollCell(valueTextArea)
                    .align(Align.FILL)
            }.resizableRow()

            separator()

            collapsibleGroup("Context Details") {
                row("Project:") { label(settings.projectName.ifEmpty { "Not set" }) }
                row("Variant:") { label(settings.variantName.ifEmpty { "Not set" }) }
                row("Language:") { label(settings.selectedLanguage) }
            }.apply { expanded = true }
        }
    }

    override fun doValidate(): ValidationInfo? {
        val key = getKey()
        if (key.isBlank()) {
            return ValidationInfo("Key cannot be empty", keyField)
        }
        if (translationManager.getTranslation(key) != null) {
            return ValidationInfo("Key already exists", keyField)
        }
        return null
    }

    fun getKey(): String = keyField.text.trim()
}
