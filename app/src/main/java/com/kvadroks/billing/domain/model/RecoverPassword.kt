package com.kvadroks.billing.domain.model

data class RecoverPassword(
    val destination: String,
    val recordId: Long
)
