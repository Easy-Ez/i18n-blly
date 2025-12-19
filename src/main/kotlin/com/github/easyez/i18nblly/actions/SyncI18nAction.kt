package com.github.easyez.i18nblly.actions

import com.github.easyez.i18nblly.auth.CredentialManager
import com.github.easyez.i18nblly.auth.LoginService
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages


class SyncI18nAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // 1. 先尝试获取 Token
        val existingToken = CredentialManager.getAccessToken()

        if (existingToken != null) {
            // 有 Token，直接去下载 (假设你已经写好了 downloadJson 方法)
            // 这里为了演示简单，直接弹窗
            Messages.showInfoMessage("检测到已有 Token，准备下载...", "信息")
            // doDownload(project, existingToken)
        } else {
            // 2. 没 Token，调用我们刚写的 LoginService
            // 这是一个异步过程，所以传一个 callback
            LoginService.login(project) {
                // 登录成功后的回调
                val newToken = CredentialManager.getAccessToken()
                if (newToken != null) {
                    // doDownload(project, newToken)
                    Messages.showInfoMessage("登录成功并获取到 Token: ${newToken.take(10)}...", "Debug")
                }
            }
        }
    }
}