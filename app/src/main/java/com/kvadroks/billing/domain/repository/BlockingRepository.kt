package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.BlockVgroup
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import kotlinx.datetime.LocalDate

interface BlockingRepository {
    suspend fun insertBlocking(
        token: String,
        vgId: Long,
        agrmId: Long,
        changeTime: LocalDate,
        blkReq: Int
    ): ResultWork<Long, DataError>

    suspend fun getBlocking(
        token: String,
        vgId: Long,
        dateFrom: LocalDate,
        dateTo: LocalDate
    ): ResultWork<List<BlockVgroup>, DataError>
}