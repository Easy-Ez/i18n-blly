package com.github.easyez.i18nblly.actions

import com.github.easyez.i18nblly.auth.CredentialManager
import com.github.easyez.i18nblly.auth.LoginService
import com.github.easyez.i18nblly.manager.TranslationManager
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task


class SyncI18nAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Syncing Translations...") {
            override fun run(indicator: ProgressIndicator) {
                val token = CredentialManager.getAccessToken()
                if (token.isNullOrEmpty()) {
                    ApplicationManager.getApplication().invokeLater {
                        LoginService.login(project) {
                            ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Syncing Translations...") {
                                override fun run(subIndicator: ProgressIndicator) {
                                    TranslationManager.getInstance(project).sync(subIndicator)
                                }
                            })
                        }
                    }
                } else {
                    TranslationManager.getInstance(project).sync(indicator)
                }
            }
        })
    }
}