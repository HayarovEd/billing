package com.kvadroks.billing.ui.promise_screen

import com.kvadroks.billing.ui.uikit.UiText

sealed interface PromiseScreenEvent {
    data class OnMessage(val message: UiText) :PromiseScreenEvent
    data object NavigateEvent : PromiseScreenEvent
}