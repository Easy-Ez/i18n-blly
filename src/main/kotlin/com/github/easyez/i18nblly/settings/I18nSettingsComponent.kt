package com.github.easyez.i18nblly.settings

import com.github.easyez.i18nblly.client.I18nProject
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.ComboboxSpeedSearch
import com.intellij.ui.JBIntSpinner
import com.intellij.ui.SimpleListCellRenderer
import com.intellij.ui.components.JBLabel
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.panel
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.text.NumberFormatter

data class I18nOption(val label: String, val value: String)
data class I18nProjectOption(val label: String, val value: String, val project: I18nProject? = null)

class I18nSettingsComponent {
    val mainPanel: JPanel
    private val projectCombo = ComboBox<I18nProjectOption>()
    private val variantCombo = ComboBox<I18nOption>()
    private val languageCombo = ComboBox<I18nOption>()
    private val loginStatusLabel = JBLabel("未登录")
    private val loginButton = JButton("登录")
    private val logoutButton = JButton("退出登录")
    private val thresholdSpinner = JBIntSpinner(60, 0, 100)

    private var allLanguageOptions: List<I18nOption> = emptyList()

    init {
        // 设置 ComboBox 为不可编辑模式，仅允许下拉选择
        // 注意：非编辑模式下，IDEA 的 SpeedSearch 依然有效（选中下拉框后直接输入即可跳转）
        projectCombo.isEditable = false
        projectCombo.renderer = SimpleListCellRenderer.create("") { it?.label }
        ComboboxSpeedSearch.installSpeedSearch(projectCombo) { it.label }

        variantCombo.isEditable = false
        variantCombo.renderer = SimpleListCellRenderer.create("") { it?.label }
        ComboboxSpeedSearch.installSpeedSearch(variantCombo) { it.label }

        languageCombo.isEditable = false
        languageCombo.renderer = SimpleListCellRenderer.create("") { it?.label }
        ComboboxSpeedSearch.installSpeedSearch(languageCombo) { it.label }



        // 限制 thresholdSpinner 仅允许输入数字，并设置列宽
        (thresholdSpinner.editor as? JSpinner.NumberEditor)?.textField?.let {
            val formatter = it.formatter as? NumberFormatter
            formatter?.allowsInvalid = false // 禁止输入无效字符（非数字或超出范围）
            it.columns = 3
        }

        mainPanel = panel {
            row("登录状态:") {
                cell(loginStatusLabel)
                cell(loginButton)
                cell(logoutButton)
            }

            separator()

            row("选择项目 (Project):") {
                cell(projectCombo).align(Align.FILL)
            }
            row("选择变体 (Variant):") {
                cell(variantCombo).align(Align.FILL)
            }
            row("默认显示语言:") {
                cell(languageCombo).align(Align.FILL)
            }
            row("搜索匹配阈值 (%):") {
                cell(thresholdSpinner)
                    .comment("设置搜索文案时的模糊匹配精度。值越高越精准。")
            }
        }
    }

    var projectId: String
        get() = projectCombo.item?.value ?: ""
        set(value) {
            for (i in 0 until projectCombo.itemCount) {
                val item = projectCombo.getItemAt(i)
                if (item?.value == value) {
                    projectCombo.selectedItem = item
                    return
                }
            }
        }

    var projectName: String
        get() = projectCombo.item?.label ?: ""
        set(value) { /* handled by projectId */ }

    var variantId: String
        get() = variantCombo.item?.value ?: ""
        set(value) {
            for (i in 0 until variantCombo.itemCount) {
                val item = variantCombo.getItemAt(i)
                if (item?.value == value) {
                    variantCombo.selectedItem = item
                    return
                }
            }
        }

    var variantName: String
        get() = variantCombo.item?.label ?: ""
        set(value) { /* handled by variantId */ }

    var language: String
        get() = languageCombo.item?.value ?: ""
        set(value) {
            for (i in 0 until languageCombo.itemCount) {
                val item = languageCombo.getItemAt(i)
                if (item?.value == value) {
                    languageCombo.selectedItem = item
                    return
                }
            }
        }

    var similarityThreshold: Int
        get() = thresholdSpinner.number
        set(value) { thresholdSpinner.number = value }

    val selectedProjectOption: I18nProjectOption?
        get() = projectCombo.item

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

    fun updateProjectList(projects: List<I18nProjectOption>) {
        projectCombo.removeAllItems()
        projects.forEach { projectCombo.addItem(it) }
        projectCombo.isEnabled = true
    }

    fun setProjectsLoading(loading: Boolean) {
        if (loading) {
            projectCombo.removeAllItems()
            projectCombo.addItem(I18nProjectOption("Loading projects...", "", null))
            projectCombo.isEnabled = false
        }
    }

    fun updateVariantList(variants: List<I18nOption>) {
        variantCombo.removeAllItems()
        variants.forEach { variantCombo.addItem(it) }
        variantCombo.isEnabled = true
    }

    fun setVariantsLoading(loading: Boolean) {
        if (loading) {
            variantCombo.removeAllItems()
            variantCombo.addItem(I18nOption("Loading variants...", ""))
            variantCombo.isEnabled = false
        }
    }

    fun updateLanguageList(languages: List<I18nOption>) {
        languageCombo.removeAllItems()
        languages.forEach { languageCombo.addItem(it) }
        languageCombo.isEnabled = true
    }

    fun setAllLanguages(languages: List<I18nOption>) {
        this.allLanguageOptions = languages
    }

    fun filterLanguages(supportedCodes: List<String>) {
        val filtered = if (supportedCodes.isEmpty()) {
            allLanguageOptions
        } else {
            allLanguageOptions.filter { it.value in supportedCodes }
        }
        updateLanguageList(filtered)
    }

    fun setLanguagesLoading(loading: Boolean) {
        if (loading) {
            languageCombo.removeAllItems()
            languageCombo.addItem(I18nOption("Loading languages...", ""))
            languageCombo.isEnabled = false
        }
    }

    fun setOnProjectSelected(action: (I18nProjectOption) -> Unit) {
        projectCombo.addActionListener {
            val selected = projectCombo.item
            if (selected != null && selected.value.isNotEmpty()) {
                action(selected)
            }
        }
    }
}
