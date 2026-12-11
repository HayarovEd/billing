package com.kvadroks.chat.data.repository

import com.kvadroks.chat.data.mapper.convertToChat
import com.kvadroks.chat.data.remote.response.create_chat_dto.ChatDto
import com.kvadroks.chat.data.remote.websocket.UpdateChatDto
import com.kvadroks.chat.domain.model.WebSocketChatMessage
import com.kvadroks.chat.domain.repository.DataStoreChatRepository
import com.kvadroks.chat.domain.repository.RemoteChatRepository
import com.kvadroks.chat.domain.repository.WebSocketChatRepository
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.PATH_CHAT
import com.kvadroks.chat.domain.utils.ResultWork
import com.kvadroks.chat.domain.utils.UPDATED
import com.kvadroks.chat.domain.utils.WEB_SOCKET_URL
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.header
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

internal class WebSocketChatRepositoryImpl(
    private val client: HttpClient,
    private val dataStoreRepository: DataStoreChatRepository,
    private val remoteChatRepository: RemoteChatRepository,
) : WebSocketChatRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        explicitNulls = false
    }

    override fun updateLiveChat(
        accessToken: String,
        chatId: String
    ): Flow<ResultWork<WebSocketChatMessage, ChatDataError.WebSocketErrorChat>> {
        return flow {
            var attempt = 0
            var refreshedAfterAuthError = false

            while (currentCoroutineContext().isActive) {
                val currentToken = dataStoreRepository.getStateToken()?.access
                    ?.takeIf { it.isNotBlank() }
                    ?: accessToken

                if (currentToken.isBlank()) {
                    delay(calculateBackoffDelayMs(attempt).milliseconds)
                    attempt++
                    continue
                }

                var shouldReconnectImmediately = false

                try {
                    val session = client.webSocketSession {
                        url("$WEB_SOCKET_URL/chats/$chatId/messages")
                        header(HttpHeaders.Authorization, "Bearer $currentToken")
                    }

                    // Успешный handshake — сбрасываем backoff и флаг повторного refresh
                    attempt = 0
                    refreshedAfterAuthError = false

                    try {
                        session.incoming
                            .receiveAsFlow()
                            .filterIsInstance<Frame.Text>()
                            .collect { collector ->
                                val baseMessage = collector.readText()
                                if (baseMessage.contains(PATH_CHAT) && baseMessage.contains(UPDATED)) {
                                    val result = json.decodeFromString<UpdateChatDto<ChatDto>>(baseMessage)
                                    emit(
                                        ResultWork.Success(
                                            WebSocketChatMessage.UpdateChatMessage(
                                                result.remoteData.convertToChat()
                                            )
                                        )
                                    )
                                }
                            }

                        val closeReason = session.closeReason.await()
                        if (closeReason?.code == CloseReason.Codes.VIOLATED_POLICY.code) {
                            if (!refreshedAfterAuthError && tryRefreshToken()) {
                                refreshedAfterAuthError = true
                                shouldReconnectImmediately = true
                            }
                        }
                    } finally {
                        session.close()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!currentCoroutineContext().isActive) throw e

                    if (isForbiddenError(e)) {
                        emit(ResultWork.Error(ChatDataError.WebSocketErrorChat.FORBIDDEN))
                        return@flow
                    }

                    if (isUnauthorizedError(e)) {
                        if (!refreshedAfterAuthError && tryRefreshToken()) {
                            refreshedAfterAuthError = true
                            shouldReconnectImmediately = true
                        }
                    }
                }

                if (shouldReconnectImmediately) {
                    continue
                }

                delay(calculateBackoffDelayMs(attempt).milliseconds)
                attempt++
            }
        }
    }

    private suspend fun tryRefreshToken(): Boolean {
        val refreshToken = dataStoreRepository.getStateToken()?.refresh
            ?.takeIf { it.isNotBlank() }
            ?: return false

        return when (val result = remoteChatRepository.onRefresh(refreshToken)) {
            is ResultWork.Success -> {
                dataStoreRepository.saveTokens(result.data)
                true
            }
            is ResultWork.Error -> false
        }
    }

    companion object {
        internal const val INITIAL_RECONNECT_DELAY_MS = 1_000L
        internal const val MAX_RECONNECT_DELAY_MS = 30_000L

        internal fun calculateBackoffDelayMs(attempt: Int): Long {
            val safeAttempt = attempt.coerceIn(0, 10)
            return min(INITIAL_RECONNECT_DELAY_MS shl safeAttempt, MAX_RECONNECT_DELAY_MS)
        }

        internal fun isUnauthorizedError(e: Throwable): Boolean {
            if (e is ResponseException && e.response.status == HttpStatusCode.Unauthorized) {
                return true
            }
            val msg = e.message.orEmpty()
            return msg.contains("401") || msg.contains("Unauthorized", ignoreCase = true)
        }

        internal fun isForbiddenError(e: Throwable): Boolean {
            if (e is ResponseException && e.response.status == HttpStatusCode.Forbidden) {
                return true
            }
            val msg = e.message.orEmpty()
            return msg.contains("403") || msg.contains("Forbidden", ignoreCase = true)
        }
    }
}
