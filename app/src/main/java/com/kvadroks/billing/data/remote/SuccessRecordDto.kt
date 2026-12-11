package com.kvadroks.billing.data.remote


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SuccessRecordDto(
    @SerialName("recordNumber")
    val recordNumber: Long
)

@Serializable
data class SuccessValueDto(
    @SerialName("value")
    val recordNumber: Long
)