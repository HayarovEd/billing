package com.kvadroks.chat.data.repository

import com.kvadroks.chat.domain.model.PushProvider
import com.kvadroks.chat.domain.model.Token
import com.kvadroks.chat.domain.model.UserBillingData
import com.kvadroks.chat.domain.repository.DataStoreChatRepository
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.ResultWork
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteRepositoryImplTest {

    private class FakeDataStoreRepository(
        var token: Token? = null
    ) : DataStoreChatRepository {
        var removeTokenCalled = false

        override suspend fun saveTokens(token: Token) {
            this.token = token
        }

        override suspend fun getStateToken(): Token? = token

        override suspend fun removeToken() {
            removeTokenCalled = true
            token = null
        }

        override suspend fun savePushToken(token: String) {}
        override suspend fun getPushToken(): String? = null
        override suspend fun saveTypePushProvider(type: PushProvider) {}
        override suspend fun getTypePushProvider(): PushProvider = PushProvider.NONE
        override suspend fun isSentPushToken(isSent: Boolean) {}
        override suspend fun getSentPushToken(): Boolean = false
        override suspend fun getToken(): Flow<Token?> = flowOf(token)
        override suspend fun saveUserBillingData(
            name: String,
            login: String,
            password: String,
            email: String,
            billingToken: String
        ) {}
        override suspend fun getUserBillingData(): UserBillingData? = null
    }

    private fun createClient(engine: MockEngine): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    private val minimalChatJson = """
        {
          "id": "chat-1",
          "name": "Клиент",
          "login": "+79991234567",
          "phone": "+79991234567",
          "email": "client@example.com",
          "created_date": "2026-12-14T10:00:00Z",
          "is_open": true,
          "is_work": false,
          "is_active": true,
          "unread_messages_count": 0,
          "connections": [],
          "group": {
            "id": "1",
            "name": "Поддержка",
            "oper_id": 10
          }
        }
    """.trimIndent()

    @Test
    fun `authorized requests include Bearer token from storage`() = runTest {
        var capturedAuth: String? = null
        val engine = MockEngine { request ->
            capturedAuth = request.headers[HttpHeaders.Authorization]
            respond(
                content = minimalChatJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val dataStore = FakeDataStoreRepository(Token(access = "jwt-123", refresh = "ref-123"))
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        val result = repo.getChatById(chatId = "chat-1")

        assertTrue("Expected Success but got $result", result is ResultWork.Success)
        assertEquals("Bearer jwt-123", capturedAuth)
    }

    @Test
    fun `guest flow createChat without JWT then unregisteredLogin then getChatById with JWT`() = runTest {
        val authHeaders = mutableListOf<String?>()
        val paths = mutableListOf<String>()
        val engine = MockEngine { request ->
            paths.add(request.url.encodedPath)
            authHeaders.add(request.headers[HttpHeaders.Authorization])
            when {
                request.url.encodedPath.endsWith("/chats") -> respond(
                    content = minimalChatJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                request.url.encodedPath.endsWith("/auth/unregistered-login") -> respond(
                    content = """{"token":"guest-jwt"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType to listOf(ContentType.Application.Json.toString()),
                        HttpHeaders.SetCookie to listOf("refreshToken=guest-refresh; Path=/")
                    )
                )
                else -> respond(
                    content = minimalChatJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val dataStore = FakeDataStoreRepository(token = null)
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        val createResult = repo.createChat(
            groupId = "1",
            name = "Клиент",
            phone = "+79991234567",
            message = "Привет",
            email = "client@example.com",
            login = "+79991234567"
        )
        assertTrue(createResult is ResultWork.Success)
        assertNull(authHeaders[0])

        val loginResult = repo.unregisteredLogin("Клиент", "+79991234567", "client@example.com")
        assertTrue(loginResult is ResultWork.Success)
        dataStore.saveTokens((loginResult as ResultWork.Success).data)

        val detailsResult = repo.getChatById(chatId = "chat-1")
        assertTrue(detailsResult is ResultWork.Success)
        assertEquals("Bearer guest-jwt", authHeaders[2])
    }

    @Test
    fun `getOpenChatsByUser omits login for client and includes it for staff`() = runTest {
        val queries = mutableListOf<String?>()
        val engine = MockEngine { request ->
            queries.add(request.url.parameters["login"])
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val dataStore = FakeDataStoreRepository(Token(access = "jwt", refresh = "ref"))
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        repo.getOpenChatsByUser()
        repo.getOpenChatsByUser(login = "staff-target")

        assertNull(queries[0])
        assertEquals("staff-target", queries[1])
    }

    @Test
    fun `401 triggers single refresh and retries request`() = runTest {
        var callCount = 0
        val engine = MockEngine { request ->
            callCount++
            when {
                request.url.encodedPath.endsWith("/auth/refresh") -> respond(
                    content = """{"token":"new-jwt"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType to listOf(ContentType.Application.Json.toString()),
                        HttpHeaders.SetCookie to listOf("refreshToken=new-ref; Path=/")
                    )
                )
                callCount == 1 -> respond(
                    content = "",
                    status = HttpStatusCode.Unauthorized
                )
                else -> respond(
                    content = minimalChatJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val dataStore = FakeDataStoreRepository(Token(access = "old-jwt", refresh = "old-ref"))
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        val result = repo.getChatById(chatId = "chat-1")

        assertTrue("Expected Success but got $result", result is ResultWork.Success)
        assertEquals("new-jwt", dataStore.token?.access)
        assertFalse(dataStore.removeTokenCalled)
    }

    @Test
    fun `403 returns FORBIDDEN and 429 returns RateLimited with Retry-After`() = runTest {
        var step = 0
        val engine = MockEngine { _ ->
            step++
            if (step == 1) {
                respond(content = "", status = HttpStatusCode.Forbidden)
            } else {
                respond(
                    content = "",
                    status = HttpStatusCode.TooManyRequests,
                    headers = headersOf(HttpHeaders.RetryAfter, "45")
                )
            }
        }
        val dataStore = FakeDataStoreRepository(Token(access = "jwt", refresh = "ref"))
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        val forbidden = repo.closeChat(chatId = "chat-1")
        assertTrue(forbidden is ResultWork.Error && forbidden.error == ChatDataError.Network.FORBIDDEN)

        val rateLimited = repo.closeChat(chatId = "chat-1")
        assertTrue(rateLimited is ResultWork.Error && rateLimited.error == ChatDataError.RateLimited(45L))
    }

    @Test
    fun `rateChat handles 400 and 409`() = runTest {
        var step = 0
        val engine = MockEngine { _ ->
            step++
            if (step == 1) {
                respond(content = "", status = HttpStatusCode.BadRequest)
            } else {
                respond(content = "", status = HttpStatusCode.Conflict)
            }
        }
        val dataStore = FakeDataStoreRepository(Token(access = "jwt", refresh = "ref"))
        val repo = RemoteRepositoryImpl(createClient(engine), dataStore)

        val badRequest = repo.rateChat(chatId = "chat-1", rating = 5, comment = "ok")
        assertTrue(badRequest is ResultWork.Error && badRequest.error == ChatDataError.Network.BAD_REQUEST)

        val conflict = repo.rateChat(chatId = "chat-1", rating = 5, comment = "ok")
        assertTrue(conflict is ResultWork.Error && conflict.error == ChatDataError.Network.CONFLICT)
    }
}
