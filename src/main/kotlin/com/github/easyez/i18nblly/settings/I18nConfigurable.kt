package com.github.easyez.i18nblly.settings

import com.github.easyez.i18nblly.auth.CredentialManager
import com.github.easyez.i18nblly.auth.LoginService
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import org.jetbrains.annotations.Nls
import javax.swing.JComponent

class I18nConfigurable(private val project: Project) : Configurable {

    private var mySettingsComponent: I18nSettingsComponent? = null

    @Nls(capitalization = Nls.Capitalization.Title)
    override fun getDisplayName(): String = "I18n-Blly"

    override fun createComponent(): JComponent {
        mySettingsComponent = I18nSettingsComponent()
        updateLoginStatus()
        loadOptions() // 加载下拉框选项
        mySettingsComponent!!.setOnLoginAction {
            LoginService.login(project) {
                updateLoginStatus()
                loadOptions()
            }
        }
        return mySettingsComponent!!.panel
    }

    private fun loadOptions() {
        if (CredentialManager.getAccessToken() != null) {
            // 模拟 API 调用加载数据
            // 实际开发中，这里应该调用 I18nClient 获取项目和变体列表
            mySettingsComponent?.updateProjectList(listOf("project-a", "project-b", "project-c"))
            mySettingsComponent?.updateVariantList(listOf("master", "staging", "dev"))
        }
    }

    private fun updateLoginStatus() {
        val token = CredentialManager.getAccessToken()
        if (token != null) {
            mySettingsComponent?.setLoginStatus("已登录 (Token: ${token.take(8)}...)")
        } else {
            mySettingsComponent?.setLoginStatus("未登录")
        }
    }

    override fun isModified(): Boolean {
        val settings = I18nSettingsState.getInstance(project).state
        return mySettingsComponent!!.projectId != settings.projectId ||
                mySettingsComponent!!.variantId != settings.variantId ||
                mySettingsComponent!!.language != settings.selectedLanguage
    }

    override fun apply() {
        val settings = I18nSettingsState.getInstance(project).state
        settings.projectId = mySettingsComponent!!.projectId
        settings.variantId = mySettingsComponent!!.variantId
        settings.selectedLanguage = mySettingsComponent!!.language
    }

    override fun reset() {
        val settings = I18nSettingsState.getInstance(project).state
        mySettingsComponent!!.projectId = settings.projectId
        mySettingsComponent!!.variantId = settings.variantId
        mySettingsComponent!!.language = settings.selectedLanguage
    }

    override fun disposeUIResources() {
        mySettingsComponent = null
    }
}
