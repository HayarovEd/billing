package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.ClientVroup
import com.kvadroks.billing.domain.model.VgroupUsbBox
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork

interface HomeRepository {
    suspend fun getShortStatistics(
        token: String,
        agrmId: Long?,
        vgId: Long?
    ): ResultWork<List<ClientVroup>, DataError>

    suspend fun getUsbBoxByVgroup(
        token: String,
        vgId: Long
    ): ResultWork<List<VgroupUsbBox>, DataError>
}