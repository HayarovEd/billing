package com.kvadroks.billing.ui.blocking_screen

import com.kvadroks.billing.ui.uikit.UiText

sealed interface BlockingScreenEvent {
    data class OnMessage(val message: UiText) : BlockingScreenEvent
    data object NavigateEvent : BlockingScreenEvent
}