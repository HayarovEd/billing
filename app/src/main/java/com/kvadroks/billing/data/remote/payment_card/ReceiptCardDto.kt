package com.kvadroks.billing.data.remote.payment_card


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReceiptCardDto(
    @SerialName("createDate")
    val createDate: String,
    @SerialName("fiscalUrl")
    val fiscalUrl: String,
    @SerialName("fnsUrl")
    val fnsUrl: String?,
    @SerialName("infoUrl")
    val infoUrl: String,
    @SerialName("regPayNum")
    val regPayNum: String
)