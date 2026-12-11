package com.kvadroks.chat.ui.chat_screen

import android.net.Uri
import com.kvadroks.chat.ui.uikit.UiText
import com.kvadroks.chat.domain.model.MimeTypes

sealed interface ChatScreenEvent {
    data class OnMessage(val message: UiText) :ChatScreenEvent
    data object NavigateToLogin : ChatScreenEvent
    data class OpenAnotherApp(
        val uri: Uri,
        val mimeType: MimeTypes.MimeType
    ) : ChatScreenEvent
}