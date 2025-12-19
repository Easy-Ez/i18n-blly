package com.github.easyez.i18nblly.auth


import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.diagnostic.Logger
import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.credentialStore.generateServiceName

object CredentialManager {
    private const val SERVICE_NAME = "MyI18nPlugin_OAuth"
    private const val ACCOUNT_NAME = "user_access_token" // 作为一个单用户插件，key 可以固定

    // 获取 Token
    fun getAccessToken(): String? {
        val attributes = createAttributes()
        val credentials = PasswordSafe.instance.get(attributes)
        return credentials?.password?.toString() // PasswordSafe 把 token 当作 password 存储
    }

    // 保存 Token
    fun saveAccessToken(token: String) {
        val attributes = createAttributes()
        val credentials = Credentials(ACCOUNT_NAME, token)
        PasswordSafe.instance.set(attributes, credentials)
    }

    // 清除 Token (注销)
    fun clear() {
        PasswordSafe.instance.set(createAttributes(), null)
    }

    private fun createAttributes(): CredentialAttributes {
        return CredentialAttributes(
            generateServiceName("MyCompanyI18n", SERVICE_NAME),
            ACCOUNT_NAME
        )
    }
}