package com.kvadroks.billing.domain.repository

import com.kvadroks.billing.domain.model.HistoryDebit
import com.kvadroks.billing.domain.model.HistoryPayment
import com.kvadroks.billing.domain.model.PPSettings
import com.kvadroks.billing.domain.model.PromisePayment
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import kotlinx.datetime.LocalDate

interface BillingPaymentRepository {
    suspend fun getHistoryOfPayment(
        token: String,
        agrmId: Long,
        dateFrom: LocalDate,
        dateTo: LocalDate
    ): ResultWork<List<HistoryPayment>, DataError>

    suspend fun getHistoryOfDebet(
        token: String,
        agrmId: Long,
        vgId: Long,
        tarifId: Long,
        dateFrom: LocalDate,
        dateTo: LocalDate
    ): ResultWork<List<HistoryDebit>, DataError>

    suspend fun getPPSettings(token: String, agrmId: Long): ResultWork<PPSettings, DataError>
    suspend fun getRecommendedPayment(
        token: String,
        agrmId: Long,
        mode: Long = 0
    ): ResultWork<Double, DataError>

    suspend fun setPromisePayment(
        token: String,
        agrmId: Long,
        amount: Double
    ): ResultWork<Boolean, DataError>

    suspend fun getPromisePayments(token: String): ResultWork<List<PromisePayment>, DataError>
}