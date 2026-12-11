package com.kvadroks.chat.ui.chat_screen

import android.net.Uri
import com.kvadroks.chat.domain.model.MessageFile
import com.kvadroks.chat.domain.model.MimeTypes

sealed interface ChatScreenAction {
    class SendMessage(val message: String) : ChatScreenAction
    class AttachFile(val uri: Uri) : ChatScreenAction
    class RemoveFile(val uri: Uri) : ChatScreenAction
    object CloseChat : ChatScreenAction
    class UpdateCurrentMessage(val message: String) : ChatScreenAction
    class SetMessageAsRead (val messageId: String) : ChatScreenAction
    data class ViewMedia(val file: MessageFile?) : ChatScreenAction
    data class OpenFileAnotherApp(
        val fileName: String,
        val originalName: String,
        val mimeType: MimeTypes.MimeType
    ) : ChatScreenAction
    data class SaveFileLocal(
        val fileName: String,
        val originalName: String,
    ) : ChatScreenAction
    data class RetrySendMessage(val messageId: String) : ChatScreenAction
    data class DeleteTmpMessage(val messageId: String) : ChatScreenAction
    data class SelectCsatRating(val rating: Int) : ChatScreenAction
    data class UpdateCsatComment(val comment: String) : ChatScreenAction
    object SubmitCsatRating : ChatScreenAction
}
