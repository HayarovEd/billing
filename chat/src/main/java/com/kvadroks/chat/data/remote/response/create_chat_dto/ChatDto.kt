package com.kvadroks.chat.data.remote.response.create_chat_dto

import com.kvadroks.chat.data.remote.response.GroupDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatDto(
    @SerialName("connections")
    val connections: List<ConnectionDto>,
    @SerialName("created_date")
    val createdDate: String,
    @SerialName("email")
    val email: String,
    @SerialName("id")
    val id: String,
    @SerialName("is_open")
    val isOpen: Boolean,
    @SerialName("is_work")
    val isWork: Boolean,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("unread_messages_count")
    val unreadMessagesCount: Int,
    @SerialName("name")
    val name: String,
    @SerialName("login")
    val login: String,
    @SerialName("phone")
    val phone: String,
    @SerialName("group")
    val group: GroupDto,
    @SerialName("category")
    val category: ChatCategoryDto? = null,
    @SerialName("closed_at")
    val closedAt: String? = null,
    @SerialName("csat_rating")
    val csatRating: Int? = null,
    @SerialName("csat_comment")
    val csatComment: String? = null,
    @SerialName("csat_rated_at")
    val csatRatedAt: String? = null
)
