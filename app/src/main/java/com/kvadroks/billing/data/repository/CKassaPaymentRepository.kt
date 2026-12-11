package com.kvadroks.billing.data.repository

import com.kvadroks.billing.data.handler.handleResponse
import com.kvadroks.billing.data.mapper.convertCompanyPayment
import com.kvadroks.billing.data.mapper.convertToImageData
import com.kvadroks.billing.data.mapper.convertToResultCheck
import com.kvadroks.billing.data.mapper.toCheckPaymentStatus
import com.kvadroks.billing.data.mapper.toPaymentCard
import com.kvadroks.billing.data.mapper.toPaymentSber
import com.kvadroks.billing.data.mapper.toPaymentSbp
import com.kvadroks.billing.data.remote.check_account.SuccessCheckLsResponse
import com.kvadroks.billing.data.remote.check_status_payment.CheckPaymentStatusResponse
import com.kvadroks.billing.data.remote.image_data.ImageDataResponse
import com.kvadroks.billing.data.remote.payment.base_data.CompanyPaymentResponse
import com.kvadroks.billing.data.remote.payment_card.PayCardRequest
import com.kvadroks.billing.data.remote.payment_card.PaymentCardResponse
import com.kvadroks.billing.data.remote.payment_card.PaymentToolDto
import com.kvadroks.billing.data.remote.payment_card.PropertiesCardDto
import com.kvadroks.billing.data.remote.payment_sberpay.PaymentCberToolDto
import com.kvadroks.billing.data.remote.payment_sberpay.PaymentSberRequest
import com.kvadroks.billing.data.remote.payment_sberpay.PaymentSberResponse
import com.kvadroks.billing.data.remote.payment_sberpay.PropertiesSberDto
import com.kvadroks.billing.data.remote.payment_sbp.PaymentSbpResponse
import com.kvadroks.billing.domain.model.payment.CheckPaymentStatus
import com.kvadroks.billing.domain.model.payment.CompanyPayment
import com.kvadroks.billing.domain.model.payment.ImageData
import com.kvadroks.billing.domain.model.payment.PaymentCard
import com.kvadroks.billing.domain.model.payment.PaymentSber
import com.kvadroks.billing.domain.model.payment.PaymentSbp
import com.kvadroks.billing.domain.model.payment.ResultCheck
import com.kvadroks.billing.domain.repository.PaymentRepository
import com.kvadroks.billing.domain.utils.BASE_PAYMENT_URL
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.kvadroks.billing.BuildConfig

class CKassaPaymentRepository(
    private val client: HttpClient,
) : PaymentRepository {


    override suspend fun loadPaymentData(providerNumber: String,): ResultWork<CompanyPayment, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_PAYMENT_URL}provider-info/$providerNumber") {
                        contentType(ContentType.Application.Json)
                    }
                },
            ) {
                it.call.body<CompanyPaymentResponse>().convertCompanyPayment()
            }
        }
    }

    override suspend fun loadLogoUrl(
        category: String,
        service: String,
    ): ResultWork<ImageData, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(request = {
                client.get("${BuildConfig.CKASSA_PERSONALIZATION_URL}?category=$category&service=$service")
            }) {
                it.call.body<ImageDataResponse>().convertToImageData()
            }
        }
    }

    override suspend fun checkAccount(
        providerNumber: String,
        number: String,
    ): ResultWork<ResultCheck, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(request = {
                client.post("${BASE_PAYMENT_URL}check-pers-acc/$providerNumber") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        "{\"properties\":{\"Л_СЧЕТ\":\"$number\"}}"
                    )
                }
            }) {
                it.call.body<SuccessCheckLsResponse>().convertToResultCheck()
            }
        }
    }

    override suspend fun payCard(
        providerNumber: String,
        amount: Int,
        comission: Int,
        greenZone: Boolean,
        offline: Boolean,
        payCurrency: String,
        type: String,
        ledgerAccount: String
    ): ResultWork<PaymentCard, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(request = {
                client.post("${BASE_PAYMENT_URL}do-pay/$providerNumber") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        PayCardRequest(
                            amount = amount * 100,
                            comission = comission,
                            greenZone = greenZone,
                            offline = offline,
                            payCurrency = payCurrency,
                            paymentTool = PaymentToolDto(type = type),
                            properties = PropertiesCardDto(ledgerAccount = ledgerAccount)
                        )
                    )
                }
            }) {
                it.call.body<PaymentCardResponse>().toPaymentCard()
            }
        }
    }

    override suspend fun paySber(
        providerNumber: String,
        amount: Int,
        comission: Int,
        greenZone: Boolean,
        offline: Boolean,
        payCurrency: String,
        type: String,
        ledgerAccount: String,
        phone: String,
    ): ResultWork<PaymentSber, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(request = {
                client.post("${BASE_PAYMENT_URL}do-pay/$providerNumber") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        PaymentSberRequest(
                            amount = amount * 100,
                            comission = comission,
                            greenZone = greenZone,
                            offline = offline,
                            payCurrency = payCurrency,
                            paymentTool = PaymentCberToolDto(
                                phone = phone,
                                type = type
                            ),
                            properties = PropertiesSberDto(ledgerAccount = ledgerAccount)
                        )
                    )
                }
            }) {
                it.call.body<PaymentSberResponse>().toPaymentSber()
            }
        }
    }


    override suspend fun paySbp(
        providerNumber: String,
        amount: Int,
        commission: Int,
        greenZone: Boolean,
        offline: Boolean,
        payCurrency: String,
        type: String,
        ledgerAccount: String,
    ): ResultWork<PaymentSbp, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_PAYMENT_URL}do-pay/$providerNumber") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            PayCardRequest(
                                amount = amount * 100,
                                comission = commission,
                                greenZone = greenZone,
                                offline = offline,
                                payCurrency = payCurrency,
                                paymentTool = PaymentToolDto(type = type),
                                properties = PropertiesCardDto(ledgerAccount = ledgerAccount)
                            )
                        )
                    }
                }
            ) {
                it.call.body<PaymentSbpResponse>().toPaymentSbp()
            }
        }
    }




    override suspend fun checkStatusPayment(
        regPayNum: String
    ): ResultWork<CheckPaymentStatus, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post("${BASE_PAYMENT_URL}payment-info/$regPayNum") {
                        contentType(ContentType.Application.Json)
                    }
                }
            ) {
                it.call.body<CheckPaymentStatusResponse>().toCheckPaymentStatus()
            }
        }
    }

}