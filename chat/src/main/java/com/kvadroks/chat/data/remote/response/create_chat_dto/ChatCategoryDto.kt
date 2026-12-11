package com.kvadroks.chat.data.remote.response.create_chat_dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCategoryDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("sort_order")
    val sortOrder: Int
)
