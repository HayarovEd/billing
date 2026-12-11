package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.ClientAccount
import com.kvadroks.billing.domain.model.ClientInfo
import com.kvadroks.billing.domain.model.ClientNotices
import com.kvadroks.billing.domain.model.ClientVroup
import com.kvadroks.billing.domain.model.SharedPost
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import kotlinx.datetime.LocalDate

interface AccountRepository {

    suspend fun getClientAccount(token: String): ResultWork<ClientAccount, DataError>
    suspend fun setClientMobilePhone(
        token: String,
        uid: Long,
        phone: String
    ): ResultWork<Boolean, DataError>

    suspend fun validateClientMobileNumber(
        token: String,
    ): ResultWork<Long, DataError>

    suspend fun setClientEmail(
        token: String,
        uid: Long,
        email: String,
    ): ResultWork<Boolean, DataError>

    suspend fun validateClientEmail(token: String): ResultWork<Long, DataError>
    suspend fun confirmValidateClientMobileNumber(
        token: String,
        id: Long,
        code: String
    ): ResultWork<Boolean, DataError>

    suspend fun confirmValidateClientEmail(
        token: String,
        id: Long,
        code: String
    ): ResultWork<Boolean, DataError>

    suspend fun getVGroups(
        token: String,
        agrmId: Long?,
        vgId: Long? = null
    ): ResultWork<List<ClientVroup>, DataError>

    suspend fun getClientInfo(token: String): ResultWork<ClientInfo, DataError>
    suspend fun getClientNotices(token: String, userid: Long): ResultWork<ClientNotices, DataError>
    suspend fun updateClientNotices(
        token: String,
        clientNotices: ClientNotices
    ): ResultWork<Long, DataError>

    suspend fun updatePassword(
        token: String,
        oldPassword: String,
        newPassword: String
    ): ResultWork<Boolean, DataError>

    suspend fun logOut(token: String): ResultWork<Boolean, DataError>
    suspend fun getClientVgroupPassword(token: String, vgId: Long): ResultWork<String, DataError>
    suspend fun getClientSharedPosts(
        token: String,
        dateFrom: LocalDate?= null
    ): ResultWork<List<SharedPost>, DataError>
}