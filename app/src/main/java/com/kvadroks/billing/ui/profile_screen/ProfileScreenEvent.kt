package com.kvadroks.billing.ui.profile_screen

import com.kvadroks.billing.ui.uikit.UiText

sealed interface ProfileScreenEvent {
    data class OnMessage(val message: UiText) : ProfileScreenEvent

    //data class onResultUpdatePassword(val message: UiText) : ProfileScreenEvent
    data object NavigateEvent : ProfileScreenEvent
    data class NavigateChat(
        val chatId: String,
    ) : ProfileScreenEvent
}