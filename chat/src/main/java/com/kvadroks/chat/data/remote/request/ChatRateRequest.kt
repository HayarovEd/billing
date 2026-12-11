package com.kvadroks.chat.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRateRequest(
    @SerialName("rating")
    val rating: Int,
    @SerialName("comment")
    val comment: String? = null
)
