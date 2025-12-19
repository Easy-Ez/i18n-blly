package com.github.easyez.i18nblly.settings

import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import javax.swing.JButton
import javax.swing.JPanel

class I18nSettingsComponent {
    val panel: JPanel
    private val projectCombo = ComboBox<String>()
    private val variantCombo = ComboBox<String>()
    private val languageCombo = ComboBox<String>(arrayOf("zh-CN", "en-US", "zh-TW"))
    private val loginStatusLabel = JBLabel("未登录")
    private val loginButton = JButton("登录")

    init {
        // 设置 ComboBox 可编辑，以便在没有 API 加载数据时也能手动输入或显示
        projectCombo.isEditable = true
        variantCombo.isEditable = true
        languageCombo.isEditable = true

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel("登录状态: "), loginStatusLabel)
            .addComponent(loginButton)
            .addSeparator()
            .addLabeledComponent(JBLabel("选择项目 (Project): "), projectCombo)
            .addLabeledComponent(JBLabel("选择变体 (Variant): "), variantCombo)
            .addLabeledComponent(JBLabel("默认显示语言: "), languageCombo)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    var projectId: String
        get() = projectCombo.item ?: ""
        set(value) { projectCombo.item = value }

    var variantId: String
        get() = variantCombo.item ?: ""
        set(value) { variantCombo.item = value }

    var language: String
        get() = languageCombo.item ?: ""
        set(value) { languageCombo.item = value }

    fun setLoginStatus(status: String) {
        loginStatusLabel.text = status
    }

    fun setOnLoginAction(action: () -> Unit) {
        loginButton.addActionListener { action() }
    }

    fun updateProjectList(projects: List<String>) {
        projectCombo.removeAllItems()
        projects.forEach { projectCombo.addItem(it) }
    }

    fun updateVariantList(variants: List<String>) {
        variantCombo.removeAllItems()
        variants.forEach { variantCombo.addItem(it) }
    }
}
