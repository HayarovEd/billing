package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.UserData

interface JwtRepository {
    fun decodeJwt(token: String): UserData?
}