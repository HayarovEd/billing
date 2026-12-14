package com.kvadroks.chat.ui.uikit

import com.kvadroks.chat.ui.uikit.UiText.*
import com.kvadroks.chat.R
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.ResultWork
import com.kvadroks.chat.ui.main_screen.MessageErrorEvent

internal fun ChatDataError.asUiText(): UiText {
    return when (this) {

        ChatDataError.Network.NO_INTERNET -> StringResource(
            R.string.no_internet
        )

        ChatDataError.Network.SERVER_ERROR -> StringResource(
            R.string.server_error
        )

        ChatDataError.Network.UNKNOWN -> StringResource(
            R.string.unknown_error
        )

        ChatDataError.Network.UNAUTHORIZED -> StringResource(
            R.string.error_autorization
        )

        ChatDataError.Network.FORBIDDEN -> StringResource(
            R.string.chat_access_denied
        )

        is ChatDataError.RateLimited -> StringResource(
            R.string.too_many_requests
        )

        ChatDataError.Network.BAD_REQUEST -> {
            StringResource(
                R.string.not_unique_id
            )
        }

        ChatDataError.Network.REQUEST_TIMEOUT -> {
            StringResource(
                R.string.request_timeout
            )
        }

        ChatDataError.Network.NOT_FOUND -> {
            StringResource(
                R.string.not_found
            )
        }

        ChatDataError.Network.CONFLICT -> {
            StringResource(
                R.string.already_rated
            )
        }

        ChatDataError.Network.TOO_MANY_REQUESTS -> {
            StringResource(
                R.string.too_many_requests
            )
        }

        ChatDataError.WebSocketErrorChat.NOT_CONNECT -> {
            StringResource(
                R.string.lost_connect
            )
        }

        ChatDataError.WebSocketErrorChat.FORBIDDEN -> {
            StringResource(
                R.string.chat_access_denied
            )
        }

        is ChatDataError.CustomErrorChat -> DynamicString(message)

        ChatDataError.FileErrorChat.WRITE_ERROR -> {
            StringResource(
                R.string.write_file_error
            )
        }

        ChatDataError.FileErrorChat.READ_ERROR -> {
            StringResource(
                R.string.read_file_error
            )
        }

        ChatDataError.Network.DOWNLOAD_FILE_ERROR -> {
            StringResource(
                R.string.download_file_error
            )
        }
    }
}

internal fun ResultWork.Error<*, ChatDataError>.asErrorUiText(): UiText {
    return error.asUiText()
}

internal fun MessageErrorEvent.asText(): UiText {
    return when (this) {
        MessageErrorEvent.MESSAGE_EMPTY -> {
            StringResource(
                R.string.write_message
            )
        }
        MessageErrorEvent.WRONG_EMAIL -> {
            StringResource(
                R.string.wrong_email
            )
        }
        MessageErrorEvent.PHONE_EMPTY -> {
            StringResource(
                R.string.phone_is_empty
            )
        }
        MessageErrorEvent.NAME_EMPTY -> {
            StringResource(
                R.string.name_is_empty
            )
        }
    }
}
