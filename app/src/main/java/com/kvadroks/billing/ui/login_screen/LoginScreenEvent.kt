package com.kvadroks.billing.ui.login_screen

import com.kvadroks.billing.ui.uikit.UiText

sealed interface LoginScreenEvent {
    data class OnMessage(val message: UiText) : LoginScreenEvent
    data object NavigateEvent : LoginScreenEvent
    data object openConfirmDialog : LoginScreenEvent
}