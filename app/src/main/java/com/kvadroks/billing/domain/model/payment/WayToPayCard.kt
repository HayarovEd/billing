package com.kvadroks.billing.domain.model.payment

data class WayToPayCard(
    val methodType: String,
    val type: String,
    val url: String
)
