package com.github.easyez.i18nblly.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
@State(
    name = "com.github.easyez.i18nblly.settings.I18nSettingsState",
    storages = [Storage("I18nBllySettings.xml")]
)
class I18nSettingsState : PersistentStateComponent<I18nSettingsState.State> {

    class State {
        var projectId: String = ""
        var projectName: String = ""
        var variantId: String = ""
        var variantName: String = ""
        var selectedLanguage: String = "zh-CN"
        var similarityThreshold: Int = 60
    }

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    companion object {
        fun getInstance(project: Project): I18nSettingsState = project.getService(I18nSettingsState::class.java)
    }
}
