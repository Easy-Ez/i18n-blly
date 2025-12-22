package com.github.easyez.i18nblly.settings

import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.ComboboxSpeedSearch
import com.intellij.ui.JBIntSpinner
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.UIUtil
import java.awt.FlowLayout
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.text.NumberFormatter

class I18nSettingsComponent {
    val panel: JPanel
    private val projectCombo = ComboBox<String>()
    private val variantCombo = ComboBox<String>()
    private val languageCombo = ComboBox<String>(arrayOf("zh-CN", "en-US", "zh-TW"))
    private val loginStatusLabel = JBLabel("未登录")
    private val loginButton = JButton("登录")
    private val logoutButton = JButton("退出登录")
    private val thresholdSpinner = JBIntSpinner(60, 0, 100)

    init {
        // 登录状态行：将 Label 和控件都放入同一个 Panel，这样就不会被 FormBuilder 的第一列撑开宽度
        val loginRowPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0))
        val statusLabel = JBLabel("登录状态: ")
        
        val controlsPanel = JPanel(FlowLayout(FlowLayout.LEFT, 5, 0))
        controlsPanel.add(loginStatusLabel)
        controlsPanel.add(loginButton)
        controlsPanel.add(logoutButton)
        
        loginRowPanel.add(statusLabel)
        loginRowPanel.add(controlsPanel)

        // 设置 ComboBox 为不可编辑模式，仅允许下拉选择
        // 注意：非编辑模式下，IDEA 的 SpeedSearch 依然有效（选中下拉框后直接输入即可跳转）
        projectCombo.isEditable = false
        ComboboxSpeedSearch.installSpeedSearch(projectCombo) { it }
        
        variantCombo.isEditable = false
        ComboboxSpeedSearch.installSpeedSearch(variantCombo) { it }
        
        languageCombo.isEditable = false
        ComboboxSpeedSearch.installSpeedSearch(languageCombo) { it }

        // 限制 thresholdSpinner 仅允许输入数字，并设置列宽
        (thresholdSpinner.editor as? JSpinner.NumberEditor)?.textField?.let {
            val formatter = it.formatter as? NumberFormatter
            formatter?.allowsInvalid = false // 禁止输入无效字符（非数字或超出范围）
            it.columns = 3
        }

        panel = FormBuilder.createFormBuilder()
            .addComponent(loginRowPanel) // 使用 addComponent 而不是 addLabeledComponent，从而跳过第一列的对齐
            .addSeparator()
            .addLabeledComponent(JBLabel("选择项目 (Project): "), projectCombo)
            .addLabeledComponent(JBLabel("选择变体 (Variant): "), variantCombo)
            .addLabeledComponent(JBLabel("默认显示语言: "), languageCombo)
            .addLabeledComponent(JBLabel("搜索匹配阈值 (%): "), thresholdSpinner)
            .addTooltip("设置搜索文案时的模糊匹配精度。值越高越精准。")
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

    var similarityThreshold: Int
        get() = thresholdSpinner.number
        set(value) { thresholdSpinner.number = value }

    fun setLoginStatus(isLoggedIn: Boolean) {
        if (isLoggedIn) {
            loginStatusLabel.text = "已登录"
            loginButton.isEnabled = false
            logoutButton.isEnabled = true
        } else {
            loginStatusLabel.text = "未登录"
            loginButton.isEnabled = true
            logoutButton.isEnabled = false
        }
    }

    fun setOnLoginAction(action: () -> Unit) {
        loginButton.addActionListener { action() }
    }

    fun setOnLogoutAction(action: () -> Unit) {
        logoutButton.addActionListener { action() }
    }

    fun updateProjectList(projects: List<String>) {
        projectCombo.removeAllItems()
        projects.forEach { projectCombo.addItem(it) }
        projectCombo.isEnabled = true
    }

    fun setProjectsLoading(loading: Boolean) {
        if (loading) {
            projectCombo.removeAllItems()
            projectCombo.addItem("Loading projects...")
            projectCombo.isEnabled = false
        }
    }

    fun updateVariantList(variants: List<String>) {
        variantCombo.removeAllItems()
        variants.forEach { variantCombo.addItem(it) }
        variantCombo.isEnabled = true
    }

    fun setVariantsLoading(loading: Boolean) {
        if (loading) {
            variantCombo.removeAllItems()
            variantCombo.addItem("Loading variants...")
            variantCombo.isEnabled = false
        }
    }

    fun updateLanguageList(languages: List<String>) {
        languageCombo.removeAllItems()
        languages.forEach { languageCombo.addItem(it) }
        languageCombo.isEnabled = true
    }

    fun setLanguagesLoading(loading: Boolean) {
        if (loading) {
            languageCombo.removeAllItems()
            languageCombo.addItem("Loading languages...")
            languageCombo.isEnabled = false
        }
    }

    fun setOnProjectSelected(action: (String) -> Unit) {
        projectCombo.addActionListener {
            val selected = projectCombo.item
            if (selected != null) {
                action(selected)
            }
        }
    }
}
