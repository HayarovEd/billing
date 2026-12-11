package com.kvadroks.billing.data.mapper

import com.kvadroks.billing.data.remote.check_account.SuccessCheckLsResponse
import com.kvadroks.billing.data.remote.check_status_payment.CheckPaymentStatusResponse
import com.kvadroks.billing.data.remote.payment.base_data.CompanyPaymentResponse
import com.kvadroks.billing.data.remote.payment_card.PaymentCardResponse
import com.kvadroks.billing.data.remote.payment_sberpay.PaymentSberResponse
import com.kvadroks.billing.data.remote.payment_sbp.PaymentSbpResponse
import com.kvadroks.billing.domain.model.payment.CheckPaymentStatus
import com.kvadroks.billing.domain.model.payment.Comission
import com.kvadroks.billing.domain.model.payment.CompanyPayment
import com.kvadroks.billing.domain.model.payment.Mask
import com.kvadroks.billing.domain.model.payment.PaymentCard
import com.kvadroks.billing.domain.model.payment.PaymentSber
import com.kvadroks.billing.domain.model.payment.PaymentSbp
import com.kvadroks.billing.domain.model.payment.ReceiptCard
import com.kvadroks.billing.domain.model.payment.ResultCard
import com.kvadroks.billing.domain.model.payment.ResultCheck
import com.kvadroks.billing.domain.model.payment.Term
import com.kvadroks.billing.domain.model.payment.WayToPayCard
import com.kvadroks.billing.domain.model.payment.WayToPaySber
import com.kvadroks.billing.domain.model.payment.WayToPaySbp
import com.kvadroks.billing.domain.utils.convertToStatusPayment
import com.kvadroks.billing.domain.utils.toLocalDateTime

fun CompanyPaymentResponse.convertCompanyPayment(): CompanyPayment {
    return CompanyPayment(
        amountMode = amountMode,
        commissions = commissions.map {
            Comission(
                comissionType = it.comissionType,
                maxAmount = it.maxAmount,
                maxPayAmount = it.maxPayAmount,
                minAmount = it.minAmount,
                minPayAmount = it.minPayAmount,
                payCurrency = it.payCurrency,
                payType = it.payType,
                termDto = Term(
                    recipient = it.termDto.recipient
                ),
                value = it.value
            )
        },
        currency = currency,
        dynCom = dynCom,
        masks = masks.map {
            Mask(
                editable = it.editable,
                maskType = it.maskType,
                maxLength = it.maxLength,
                minLength = it.minLength,
                name = it.name,
                note = it.note,
                propertyType = it.propertyType,
                sortNumber = it.sortNumber,
                viewName = it.viewName,
                visible = it.visible
            )
        },
        multiCurrency = multiCurrency,
        name = name,
        offline = offline,
        pfAds = pfAds,
        readOnlyAmount = readOnlyAmount,
        receivingCurrency = receivingCurrency,
        serviceCode = serviceCode,
        serviceName = serviceName,
        serviceType = serviceType,
        tags = tags
    )
}

fun SuccessCheckLsResponse.convertToResultCheck(): ResultCheck {
    return ResultCheck(
        code = result.code,
        message = result.message,
        details = result.details
    )
}

fun PaymentCardResponse.toPaymentCard(): PaymentCard {
    return PaymentCard(
        failUrl = failUrl,
        receipt = ReceiptCard(
            createDate = receipt.createDate,
            fiscalUrl = receipt.fiscalUrl,
            fnsUrl = receipt.fnsUrl,
            infoUrl = receipt.infoUrl,
            regPayNum = receipt.regPayNum
        ),
        result = ResultCard(
            code = result.code,
            details = result.details,
            message = result.message
        ),
        successUrl = successUrl,
        wayToPay = WayToPayCard(
            methodType = wayToPay.methodType,
            type = wayToPay.type,
            url = wayToPay.url
        )
    )
}

fun PaymentSberResponse.toPaymentSber(): PaymentSber {
    return PaymentSber(
        failUrl = failUrl,
        receipt = ReceiptCard(
            createDate = receipt.createDate,
            fiscalUrl = receipt.fiscalUrl,
            fnsUrl = receipt.fnsUrl,
            infoUrl = receipt.infoUrl,
            regPayNum = receipt.regPayNum
        ),
        result = ResultCard(
            code = result.code,
            details = result.details,
            message = result.message
        ),
        successUrl = successUrl,
        wayToPay = WayToPaySber(
            type = wayToPay.type,
        )
    )
}

fun PaymentSbpResponse.toPaymentSbp(): PaymentSbp {
    return PaymentSbp(
        failUrl = failUrl,
        receipt = ReceiptCard(
            createDate = receipt.createDate,
            fiscalUrl = receipt.fiscalUrl,
            fnsUrl = receipt.fnsUrl,
            infoUrl = receipt.infoUrl,
            regPayNum = receipt.regPayNum
        ),
        result = ResultCard(
            code = result.code,
            details = result.details,
            message = result.message
        ),
        successUrl = successUrl,
        wayToPay = WayToPaySbp(
            type = wayToPay.type,
            url = wayToPay.url
        )
    )
}


fun CheckPaymentStatusResponse.toCheckPaymentStatus(): CheckPaymentStatus {
    return CheckPaymentStatus(
        amount = amount,
        createDate = createDate.toLocalDateTime(),
        providerName = providerName,
        regPayNum = regPayNum,
        state = convertToStatusPayment(state),
        recipient = term.recipient
    )
}