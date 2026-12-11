package com.kvadroks.chat.domain.repository

import com.kvadroks.chat.domain.model.WebSocketChatMessage
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.ResultWork
import kotlinx.coroutines.flow.Flow

interface WebSocketChatRepository {
    fun updateLiveChat(
        accessToken: String,
        chatId: String
    ): Flow<ResultWork<WebSocketChatMessage, ChatDataError.WebSocketErrorChat>>
}