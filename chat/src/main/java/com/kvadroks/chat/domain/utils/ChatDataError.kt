package com.kvadroks.chat.domain.utils

sealed interface ChatDataError : RootError {

    class CustomErrorChat(val message: String): ChatDataError

    data class RateLimited(val retryAfterSeconds: Long? = null) : ChatDataError

    enum class Network: ChatDataError {
        NO_INTERNET,
        UNAUTHORIZED,
        FORBIDDEN,
        SERVER_ERROR,
        BAD_REQUEST,
        NOT_FOUND,
        CONFLICT,
        TOO_MANY_REQUESTS,
        REQUEST_TIMEOUT,
        DOWNLOAD_FILE_ERROR,
        UNKNOWN
    }

    enum class WebSocketErrorChat : ChatDataError {
        NOT_CONNECT,
        FORBIDDEN,
    }

    enum class FileErrorChat : ChatDataError {
        WRITE_ERROR,
        READ_ERROR,
    }
}
