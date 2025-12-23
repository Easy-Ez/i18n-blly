package com.github.easyez.i18nblly.settings

import com.github.easyez.i18nblly.auth.CredentialManager
import com.github.easyez.i18nblly.auth.LoginService
import com.github.easyez.i18nblly.client.I18nClient
import com.github.easyez.i18nblly.client.I18nProject
import com.github.easyez.i18nblly.client.Language
import com.github.easyez.i18nblly.manager.TranslationManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import org.jetbrains.annotations.Nls
import java.util.concurrent.CompletableFuture
import javax.swing.JComponent

class I18nConfigurable(private val project: Project) : Configurable {
    private var mySettingsComponent: I18nSettingsComponent? = null
    private var isRestoringState = false

    @Nls(capitalization = Nls.Capitalization.Title)
    override fun getDisplayName(): String = "I18n-Blly"

    override fun createComponent(): JComponent {
        mySettingsComponent = I18nSettingsComponent()
        updateLoginStatus()
        
        mySettingsComponent!!.setOnProjectSelected { option ->
            if (isRestoringState) return@setOnProjectSelected
            loadVariants(option.value)
            updateLanguageListForProject()
        }

        loadOptions() 
        mySettingsComponent!!.setOnLoginAction {
            LoginService.login(project) {
                updateLoginStatus()
                loadOptions()
            }
        }
        mySettingsComponent!!.setOnLogoutAction {
            ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Logging out...") {
                override fun run(indicator: ProgressIndicator) {
                    CredentialManager.saveAccessToken("")
                    ApplicationManager.getApplication().invokeLater {
                        updateLoginStatus()
                        // 清空列表
                        mySettingsComponent?.updateProjectList(emptyList())
                        mySettingsComponent?.updateVariantList(emptyList())
                        mySettingsComponent?.updateLanguageList(emptyList())
                    }
                }
            })
        }
        return mySettingsComponent!!.mainPanel
    }

    private fun loadOptions() {
        isRestoringState = true
        ApplicationManager.getApplication().invokeLater {
            mySettingsComponent?.setLanguagesLoading(true)
            mySettingsComponent?.setProjectsLoading(true)
        }

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Loading I18n Options...") {
            override fun run(indicator: ProgressIndicator) {
                // Check token in background thread
                if (CredentialManager.getAccessToken().isNullOrEmpty()) {
                    ApplicationManager.getApplication().invokeLater {
                        mySettingsComponent?.setLoginStatus(false)
                        mySettingsComponent?.setLanguagesLoading(false)
                        mySettingsComponent?.setProjectsLoading(false)
                        isRestoringState = false
                    }
                    return
                }

                // 使用 CompletableFuture 并行发起请求
                val langFuture = CompletableFuture.supplyAsync { I18nClient.getLanguages() }
                val projFuture = CompletableFuture.supplyAsync { I18nClient.getProjects() }

                // 等待两者完成
                CompletableFuture.allOf(langFuture, projFuture).join()

                val langResp = langFuture.get()
                val projResp = projFuture.get()
                
                val currentToken = CredentialManager.getAccessToken()
                val isLoggedIn = !currentToken.isNullOrEmpty()

                ApplicationManager.getApplication().invokeLater {
                    mySettingsComponent?.setLoginStatus(isLoggedIn)

                    val languages = langResp?.data?.languages
                    if (languages != null) {
                        mySettingsComponent?.setAllLanguages(languages.map { I18nOption(it.name, it.code) })
                    }

                    val projects = projResp?.data?.projects
                    if (projects != null) {
                        mySettingsComponent?.updateProjectList(projects.map { I18nProjectOption(it.name, it.code, it) })
                        
                        val settings = I18nSettingsState.getInstance(project).state
                        if (settings.projectId.isNotEmpty()) {
                            mySettingsComponent?.projectId = settings.projectId
                            loadVariants(settings.projectId)
                            updateLanguageListForProject()
                        } else {
                            mySettingsComponent?.filterLanguages(emptyList())
                            if (settings.selectedLanguage.isNotEmpty()) {
                                mySettingsComponent?.language = settings.selectedLanguage
                            }
                        }
                    } else {
                        mySettingsComponent?.updateProjectList(emptyList())
                        mySettingsComponent?.updateLanguageList(emptyList())
                    }
                    isRestoringState = false
                }
            }
        })
    }

    private fun loadVariants(projectCode: String) {
        val wasRestoring = isRestoringState
        isRestoringState = true
        ApplicationManager.getApplication().invokeLater {
            mySettingsComponent?.setVariantsLoading(true)
        }

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Loading Variants...") {
            override fun run(indicator: ProgressIndicator) {
                val varResp = I18nClient.getVariants(projectCode)
                val currentToken = CredentialManager.getAccessToken()
                val isLoggedIn = !currentToken.isNullOrEmpty()
                
                ApplicationManager.getApplication().invokeLater {
                    mySettingsComponent?.setLoginStatus(isLoggedIn)
                    val data = varResp?.data
                    if (data != null) {
                        val variants = data.variants
                        val releasedVariantIds = data.releases?.map { it.variantId }?.toSet() ?: emptySet()
                        
                        // 过滤掉已经在 releases 列表中的 variantId
                        val unstableVariants = variants.filter { it.variantId !in releasedVariantIds }
                        
                        mySettingsComponent?.updateVariantList(unstableVariants.map { I18nOption(it.variantName, it.variantId) })
                        
                        val settings = I18nSettingsState.getInstance(project).state
                        if (unstableVariants.any { it.variantId == settings.variantId }) {
                            mySettingsComponent?.variantId = settings.variantId
                        }
                    } else {
                        mySettingsComponent?.updateVariantList(emptyList())
                    }
                    isRestoringState = wasRestoring
                }
            }
        })
    }

    private fun updateLanguageListForProject() {
        val selectedProject = mySettingsComponent?.selectedProjectOption?.project
        val supportedLanguageCodes = selectedProject?.languages ?: emptyList()

        mySettingsComponent?.filterLanguages(supportedLanguageCodes)

        // 尝试恢复之前选中的语言，如果还在列表里的话
        val settings = I18nSettingsState.getInstance(project).state
        if (settings.selectedLanguage.isNotEmpty()) {
            mySettingsComponent?.language = settings.selectedLanguage
        }
    }

    private fun updateLoginStatus() {
        // PasswordSafe 获取 token 在新版本 IDEA 中被认为是耗时操作，需异步处理
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Checking login status...") {
            override fun run(indicator: ProgressIndicator) {
                val token = CredentialManager.getAccessToken()
                ApplicationManager.getApplication().invokeLater {
                    mySettingsComponent?.setLoginStatus(!token.isNullOrEmpty())
                }
            }
        })
    }

    override fun isModified(): Boolean {
        val settings = I18nSettingsState.getInstance(project).state
        
        return mySettingsComponent!!.projectId != settings.projectId ||
                mySettingsComponent!!.variantId != settings.variantId ||
                mySettingsComponent!!.language != settings.selectedLanguage ||
                mySettingsComponent!!.similarityThreshold != settings.similarityThreshold
    }

    override fun apply() {
        val settings = I18nSettingsState.getInstance(project).state
        
        settings.projectId = mySettingsComponent!!.projectId
        settings.projectName = mySettingsComponent!!.projectName
        settings.variantId = mySettingsComponent!!.variantId
        settings.variantName = mySettingsComponent!!.variantName
        settings.selectedLanguage = mySettingsComponent!!.language
        settings.similarityThreshold = mySettingsComponent!!.similarityThreshold
        
        // 保存配置后触发同步
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Syncing Translations...") {
            override fun run(indicator: ProgressIndicator) {
                TranslationManager.getInstance(project).sync(indicator)
            }
        })
    }

    override fun reset() {
        val settings = I18nSettingsState.getInstance(project).state
        mySettingsComponent?.similarityThreshold = settings.similarityThreshold
        // 这里 reset 比较复杂，因为需要异步加载完列表才能选中
        // 简便起见，我们在 loadOptions 中已经处理了初始选中
    }

    override fun disposeUIResources() {
        mySettingsComponent = null
    }
}
