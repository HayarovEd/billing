package com.kvadroks.chat.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebSocketChatRepositoryImplTest {

    @Test
    fun `calculateBackoffDelayMs grows exponentially and caps at 30 seconds`() {
        assertEquals(1_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(0))
        assertEquals(2_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(1))
        assertEquals(4_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(2))
        assertEquals(8_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(3))
        assertEquals(16_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(4))
        assertEquals(30_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(5))
        assertEquals(30_000L, WebSocketChatRepositoryImpl.calculateBackoffDelayMs(10))
    }

    @Test
    fun `isUnauthorizedError detects 401 and Unauthorized messages`() {
        assertTrue(WebSocketChatRepositoryImpl.isUnauthorizedError(IllegalStateException("Expected 101, got 401")))
        assertTrue(WebSocketChatRepositoryImpl.isUnauthorizedError(RuntimeException("HTTP Unauthorized")))
        assertFalse(WebSocketChatRepositoryImpl.isUnauthorizedError(RuntimeException("HTTP 403 Forbidden")))
    }

    @Test
    fun `isForbiddenError detects 403 and Forbidden messages`() {
        assertTrue(WebSocketChatRepositoryImpl.isForbiddenError(IllegalStateException("Expected 101, got 403")))
        assertTrue(WebSocketChatRepositoryImpl.isForbiddenError(RuntimeException("HTTP Forbidden")))
        assertFalse(WebSocketChatRepositoryImpl.isForbiddenError(RuntimeException("HTTP 401 Unauthorized")))
    }
}
