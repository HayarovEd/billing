package com.impuls.chat.data.repository

import android.util.Log
import com.impuls.chat.data.handler.handleResponse
import com.impuls.chat.data.mapper.convertToChat
import com.impuls.chat.data.mapper.convertToGroup
import com.impuls.chat.data.remote.request.ChatRateRequest
import com.impuls.chat.data.remote.request.CreateChatRequest
import com.impuls.chat.data.remote.request.LoginFromAppRequest
import com.impuls.chat.data.remote.request.MessageRequest
import com.impuls.chat.data.remote.request.PushTokenRequest
import com.impuls.chat.data.remote.response.GroupDto
import com.impuls.chat.data.remote.response.LoginFromAppDto
import com.impuls.chat.data.remote.response.create_chat_dto.ChatDto
import com.impuls.chat.domain.model.Chat
import com.impuls.chat.domain.model.DeviceData
import com.impuls.chat.domain.model.DownloadType
import com.impuls.chat.domain.model.Group
import com.impuls.chat.domain.model.Token
import com.impuls.chat.domain.repository.DataStoreChatRepository
import com.impuls.chat.domain.repository.RemoteChatRepository
import com.impuls.chat.domain.utils.BASE_CHAT_URL
import com.impuls.chat.domain.utils.ChatDataError
import com.impuls.chat.domain.utils.ResultWork
import com.impuls.chat.domain.utils.getMimeTypeExtended
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onDownload
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.cookie
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.setCookie
import io.ktor.utils.io.toByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

internal class RemoteRepositoryImpl(
    private val client: HttpClient,
    private val dataStoreRepository: DataStoreChatRepository,
) : RemoteChatRepository {

    private suspend fun getToken(providedToken: String): String {
        return providedToken.ifEmpty {
            dataStoreRepository.getStateToken()?.access ?: ""
        }
    }

    override suspend fun onLoginFromApp(
        name: String,
        username: String,
        email: String,
        password: String,
        token: String
    ): ResultWork<Token, ChatDataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}auth/login_from_app") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            LoginFromAppRequest(
                                name = name,
                                username = username,
                                email = email,
                                password = password,
                                token = token
                            )
                        )
                    }
                },
                data = {
                    val refresh = extractRefreshTokenFromResponse(it)
                    val body = it.body<LoginFromAppDto>()
                    Token(
                        access = body.token,
                        refresh = refresh ?: ""
                    )
                }
            )
        }
    }

    override suspend fun onRefresh(refresh: String): ResultWork<Token, ChatDataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}refresh") {
                        contentType(ContentType.Application.Json)
                        cookie("refreshToken", refresh)
                    }
                },
                data = {
                    val refresh = extractRefreshTokenFromResponse(it)
                    val body = it.body<LoginFromAppDto>()
                    Token(
                        access = body.token,
                        refresh = refresh ?: ""
                    )
                }
            )
        }
    }

    override suspend fun getGroupByOperId(
        accessToken: String,
        operId: Long,
    ): ResultWork<Group, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.get("${BASE_CHAT_URL}groups/oper") {
                        contentType(ContentType.Application.Json)
                        parameter("oper_id", operId)
                        bearerAuth(token)
                    }
                },
                data = {
                    it.body<GroupDto>().convertToGroup()
                }
            )
        }
    }

    override suspend fun createChat(
        accessToken: String,
        groupId: String,
        name: String,
        phone: String,
        message: String,
        email: String,
        login: String,
    ): ResultWork<Chat, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}chats") {
                        contentType(ContentType.Application.Json)
                        parameter("groupId", groupId)
                        bearerAuth(token)
                        setBody(
                            CreateChatRequest(
                                name = name,
                                login = login,
                                phone = phone,
                                message = message,
                                email = email
                            )
                        )
                    }
                },
                data = {
                    it.body<ChatDto>().convertToChat()
                }
            )
        }
    }

    override suspend fun getOpenChatsByUser(
        accessToken: String,
        login: String,
    ): ResultWork<List<Chat>, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.get("${BASE_CHAT_URL}chats/user_chats") {
                        contentType(ContentType.Application.Json)
                        parameter("login", login)
                        bearerAuth(token)
                    }
                },
                data = {
                    val rs = it.bodyAsText()
                    print(rs)
                    it.body<List<ChatDto>>().map { ct ->
                        ct.convertToChat()
                    }
                }
            )
        }
    }

    override suspend fun getChatById(
        accessToken: String,
        chatId: String
    ): ResultWork<Chat, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.get("${BASE_CHAT_URL}chats/$chatId") {
                        contentType(ContentType.Application.Json)
                        bearerAuth(token)
                    }
                },
                data = {
                    it.body<ChatDto>().convertToChat()
                }
            )
        }
    }

    override suspend fun sendMessage(
        accessToken: String,
        message: String?,
        chatId: String,
        files: List<File>?
    ): ResultWork<Unit, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.submitFormWithBinaryData(
                        url = "${BASE_CHAT_URL}chats/$chatId/message/client",
                        formData = formData {
                            // 1. Всегда отправляем часть "data", даже если текст пустой (иначе бэкенд выбросит NPE)
                            val textContent = if (!message.isNullOrBlank()) message else " "
                            append(
                                key = "data",
                                value = Json.encodeToString(MessageRequest(text = textContent)),
                                headers = Headers.build {
                                    append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                                }
                            )

                            // 2. Файлы
                            files?.forEach { file ->
                                val fileBytes = file.readBytes()
                                Log.d("RemoteRepositoryImpl", "sendMessage file: ${file.name}, size: ${fileBytes.size}")

                                val mimeType = getMimeTypeExtended(file)
                                    .substringBefore(";")

                                append(
                                    key = "files",
                                    value = fileBytes,
                                    headers = Headers.build {
                                        // Указываем ТОЛЬКО filename, так как "form-data; name=files" Ktor добавляет сам
                                        append(HttpHeaders.ContentDisposition, """filename="${file.name}"""")
                                        append(HttpHeaders.ContentType, mimeType)
                                    }
                                )
                            }
                        }
                    ) {
                        bearerAuth(token)
                    }
                },
                data = {}
            )
        }
    }

    override suspend fun closeChat(
        accessToken: String,
        chatId: String
    ): ResultWork<Unit, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}chats/$chatId/close") {
                        contentType(ContentType.Application.Json)
                        bearerAuth(token)
                    }
                },
                data = {}
            )
        }
    }

    override suspend fun rateChat(
        accessToken: String,
        chatId: String,
        rating: Int,
        comment: String?
    ): ResultWork<Chat, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}chats/$chatId/rate") {
                        contentType(ContentType.Application.Json)
                        if (token.isNotEmpty()) {
                            bearerAuth(token)
                        }
                        setBody(
                            ChatRateRequest(
                                rating = rating,
                                comment = comment
                            )
                        )
                    }
                },
                data = {
                    it.body<ChatDto>().convertToChat()
                }
            )
        }
    }

    override suspend fun markMessageAsRead(
        accessToken: String,
        messageId: String
    ): ResultWork<Unit, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}messages/$messageId/read") {
                        contentType(ContentType.Application.Json)
                        bearerAuth(token)
                    }
                },
                data = {}
            )
        }
    }

    override suspend fun downloadFile(
        accessToken: String,
        fileName: String
    ): Flow<DownloadType> {
        val token = getToken(accessToken)
        return channelFlow {
            send(DownloadType.Started)

            val bytesChannel = client.get(BASE_CHAT_URL + "files/" + fileName) {
                bearerAuth(token)
                onDownload { bytesSentTotal, contentLength ->
                    trySend(DownloadType.Progress(value = "$bytesSentTotal of $contentLength"))
                }
            }.bodyAsChannel()

            send(DownloadType.Finished(byteArray = bytesChannel.toByteArray()))
        }.catch { error ->
            error.printStackTrace()
            emit(DownloadType.Failed(error = ChatDataError.Network.DOWNLOAD_FILE_ERROR))
        }
    }

    override suspend fun registerPushToken(
        pushToken: String,
        accessToken: String,
        deviceData: DeviceData,
        platform: String,
    ): ResultWork<Unit, ChatDataError> {
        val token = getToken(accessToken)
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_CHAT_URL}fcm/register-token") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            PushTokenRequest(
                                token = pushToken,
                                deviceName = deviceData.deviceName,
                                deviceId = deviceData.deviceId,
                                platform = platform
                            )
                        )
                        bearerAuth(token)
                    }
                },
                data = {}
            )
        }
    }

    private suspend fun extractRefreshTokenFromResponse(response: HttpResponse): String? {
        val a = response.bodyAsText()
        println(a)
        return response.setCookie()
            .find { it.name.equals("refreshToken", ignoreCase = true) }
            ?.value
    }
}
