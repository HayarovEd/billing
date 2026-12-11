package com.kvadroks.chat.data.remote.request


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateChatRequest(
    @SerialName("email")
    val email: String,
    @SerialName("message")
    val message: String,
    @SerialName("name")
    val name: String,
    @SerialName("login")
    val login: String,
    @SerialName("phone")
    val phone: String
)