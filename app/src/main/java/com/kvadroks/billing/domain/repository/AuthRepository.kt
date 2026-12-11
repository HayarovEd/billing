package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.RecoverPassword
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import com.kvadroks.billing.domain.model.ResultLogin

interface AuthRepository {
    suspend fun login(username: String, password: String): ResultWork<ResultLogin, DataError>

    suspend fun recoverPassword(
        login: String,
        transport: Int
    ): ResultWork<RecoverPassword, DataError>

    suspend fun updatePasswordByCode(
        login: String,
        password: String,
        code: String
    ): ResultWork<Boolean, DataError>
}