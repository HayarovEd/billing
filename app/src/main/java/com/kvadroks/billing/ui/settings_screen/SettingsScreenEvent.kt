package com.kvadroks.billing.ui.settings_screen

import com.kvadroks.download_install.utils.UiResultText
import com.kvadroks.billing.ui.uikit.UiText

sealed interface SettingsScreenEvent {
    data class OnMessage(val message: UiText) :SettingsScreenEvent
    data class OnUpdateMessage(val message: UiResultText) :SettingsScreenEvent
    data object NavigateEvent : SettingsScreenEvent
}