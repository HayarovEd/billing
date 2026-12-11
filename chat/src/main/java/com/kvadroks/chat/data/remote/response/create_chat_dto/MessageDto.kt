package com.kvadroks.chat.data.remote.response.create_chat_dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageDto(
    @SerialName("date")
    val date: String,
    @SerialName("id")
    val id: String,
    @SerialName("is_read")
    val isRead: Boolean,
    @SerialName("isSupport")
    val isSupport: Boolean,
    @SerialName("text")
    val text: String,
    @SerialName("files")
    val files: List<FileDto>
)
