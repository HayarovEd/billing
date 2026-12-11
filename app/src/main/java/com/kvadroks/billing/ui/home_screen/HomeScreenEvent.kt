package com.kvadroks.billing.ui.home_screen

import com.kvadroks.billing.ui.uikit.UiText

sealed interface HomeScreenEvent {
    data class OnMessage(val message: UiText) :HomeScreenEvent
    data object NavigateEvent : HomeScreenEvent
}