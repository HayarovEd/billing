package com.kvadroks.chat.domain.repository

interface NotificationRepository {
    fun showNotification(
        title: String,
        message: String,
        chatId: String? = null,
        data: Map<String, String>? = null
    )
}
