package com.kvadroks.billing.data.remote.image_data


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageDataResponse(
    @SerialName("result")
    val result: ResultImage,
    @SerialName("status")
    val status: Int
)