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
    private var projectMap: Map<String, String> = emptyMap() // name to code
    private var variantMap: Map<String, String> = emptyMap() // name to id
    private var languageMap: Map<String, String> = emptyMap() // name to code
    private var allLanguages: List<Language> = emptyList()
    private var allProjects: List<I18nProject> = emptyList()

    @Nls(capitalization = Nls.Capitalization.Title)
    override fun getDisplayName(): String = "I18n-Blly"

    override fun createComponent(): JComponent {
        mySettingsComponent = I18nSettingsComponent()
        updateLoginStatus()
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
                        allLanguages = languages
                    }

                    val projects = projResp?.data?.projects
                    if (projects != null) {
                        allProjects = projects
                        projectMap = projects.associate { it.name to it.code }
                        mySettingsComponent?.updateProjectList(projects.map { it.name })
                        
                        val settings = I18nSettingsState.getInstance(project).state
                        var currentProjectCode = ""
                        if (settings.projectId.isNotEmpty()) {
                            val projectName = projects.find { it.code == settings.projectId }?.name
                            if (projectName != null) {
                                mySettingsComponent?.projectId = projectName
                                currentProjectCode = settings.projectId
                                loadVariants(settings.projectId)
                            }
                        }

                        if (currentProjectCode.isNotEmpty()) {
                            updateLanguageListForProject(currentProjectCode)
                        } else {
                            languageMap = allLanguages.associate { it.name to it.code }
                            mySettingsComponent?.updateLanguageList(allLanguages.map { it.name })
                            
                            val langName = allLanguages.find { it.code == settings.selectedLanguage }?.name
                            if (langName != null) {
                                mySettingsComponent?.language = langName
                            }
                        }
                    } else {
                        mySettingsComponent?.updateProjectList(emptyList())
                        mySettingsComponent?.updateLanguageList(emptyList())
                    }
                }
            }
        })

        mySettingsComponent?.setOnProjectSelected { projectName: String ->
            val projectCode = projectMap[projectName]
            if (projectCode != null) {
                loadVariants(projectCode)
                updateLanguageListForProject(projectCode)
            }
        }
    }

    private fun loadVariants(projectCode: String) {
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
                        
                        variantMap = unstableVariants.associate { it.variantName to it.variantId }
                        mySettingsComponent?.updateVariantList(unstableVariants.map { it.variantName })
                        
                        val settings = I18nSettingsState.getInstance(project).state
                        val variantName = unstableVariants.find { it.variantId == settings.variantId }?.variantName
                        if (variantName != null) {
                            mySettingsComponent?.variantId = variantName
                        }
                    } else {
                        mySettingsComponent?.updateVariantList(emptyList())
                    }
                }
            }
        })
    }

    private fun updateLanguageListForProject(projectCode: String) {
        val selectedProject = allProjects.find { it.code == projectCode }
        val supportedLanguageCodes = selectedProject?.languages ?: emptyList()

        val filteredLanguages = if (supportedLanguageCodes.isEmpty()) {
            allLanguages
        } else {
            allLanguages.filter { it.code in supportedLanguageCodes }
        }

        languageMap = filteredLanguages.associate { it.name to it.code }
        mySettingsComponent?.updateLanguageList(filteredLanguages.map { it.name })

        // 尝试恢复之前选中的语言，如果还在列表里的话
        val settings = I18nSettingsState.getInstance(project).state
        val currentLangName = filteredLanguages.find { it.code == settings.selectedLanguage }?.name
        if (currentLangName != null) {
            mySettingsComponent?.language = currentLangName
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
        val currentProjCode = projectMap[mySettingsComponent!!.projectId] ?: mySettingsComponent!!.projectId
        val currentVarId = variantMap[mySettingsComponent!!.variantId] ?: mySettingsComponent!!.variantId
        val currentLangCode = languageMap[mySettingsComponent!!.language] ?: mySettingsComponent!!.language
        
        return currentProjCode != settings.projectId ||
                currentVarId != settings.variantId ||
                currentLangCode != settings.selectedLanguage ||
                mySettingsComponent!!.similarityThreshold != settings.similarityThreshold
    }

    override fun apply() {
        val settings = I18nSettingsState.getInstance(project).state
        
        settings.projectId = projectMap[mySettingsComponent!!.projectId] ?: settings.projectId
        settings.variantId = variantMap[mySettingsComponent!!.variantId] ?: settings.variantId
        settings.selectedLanguage = languageMap[mySettingsComponent!!.language] ?: settings.selectedLanguage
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
