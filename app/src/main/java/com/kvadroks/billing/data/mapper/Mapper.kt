package com.kvadroks.billing.data.mapper

import com.kvadroks.billing.data.remote.BlockingDto
import com.kvadroks.billing.data.remote.ClientInfoDto
import com.kvadroks.billing.data.remote.ClientShortStatDto
import com.kvadroks.billing.data.remote.DebitDto
import com.kvadroks.billing.data.remote.PPSettingsDto
import com.kvadroks.billing.data.remote.PromisePaymentDto
import com.kvadroks.billing.data.remote.RecoverPasswordDto
import com.kvadroks.billing.data.remote.SharedPostDto
import com.kvadroks.billing.data.remote.client_account.ClientAccountResponse
import com.kvadroks.billing.data.remote.client_vgroup.ClientVgroupFullResponse
import com.kvadroks.billing.data.remote.connected_usb_box.VgroupUsbBoxDto
import com.kvadroks.billing.data.remote.image_data.ImageDataResponse
import com.kvadroks.billing.data.remote.notices.ClientNoticesDto
import com.kvadroks.billing.data.remote.payment_history.PaymentHistoryDto
import com.kvadroks.billing.domain.model.Account
import com.kvadroks.billing.domain.model.Agreement
import com.kvadroks.billing.domain.model.BlockVgroup
import com.kvadroks.billing.domain.model.ClientAccount
import com.kvadroks.billing.domain.model.ClientInfo
import com.kvadroks.billing.domain.model.ClientNotices
import com.kvadroks.billing.domain.model.ClientVroup
import com.kvadroks.billing.domain.model.HistoryDebit
import com.kvadroks.billing.domain.model.HistoryPayment
import com.kvadroks.billing.domain.model.ModifierData
import com.kvadroks.billing.domain.model.Notice
import com.kvadroks.billing.domain.model.PPSettings
import com.kvadroks.billing.domain.model.PromisePayment
import com.kvadroks.billing.domain.model.RecoverPassword
import com.kvadroks.billing.domain.model.SharedPost
import com.kvadroks.billing.domain.model.ShortStat
import com.kvadroks.billing.domain.model.VgroupUsbBox
import com.kvadroks.billing.domain.model.payment.ImageData
import com.kvadroks.billing.domain.utils.EMPTY_YEAR
import com.kvadroks.billing.domain.utils.fromBillingToLocalDateTime
import com.kvadroks.billing.domain.utils.convertBillDeliveryType
import com.kvadroks.billing.domain.utils.convertPaymentMethodTYpe
import com.kvadroks.billing.domain.utils.convertToBoolean
import com.kvadroks.billing.domain.utils.convertToHistoryStatusPayment
import com.kvadroks.billing.domain.utils.convertToStatusPromisePayment
import com.kvadroks.billing.domain.utils.convertToTypeBlockVGroup
import com.kvadroks.billing.domain.utils.convertUserType
import com.kvadroks.billing.domain.utils.roundTo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant


fun ClientAccountResponse.toClientAccount(): ClientAccount {
    return ClientAccount(
        billDeliveryName = billDeliveryName,
        account = Account(
            uid = account.uid,
            doctype = account.doctype,
            billDelivery = convertBillDeliveryType(account.billdelivery),
            category = account.category,
            type = convertUserType(account.type),
            oksm = account.oksm,
            wrongActive = account.wrongactive,
            archive = convertToBoolean(account.archive),
            ownerShip = account.ownership,
            mobileIsConfirmed = account.mobileisconfirmed,
            emailIsConfirmed = account.emailisconfirmed,
            offerIsAccepted = account.offerisaccepted,
            soleProprietor = account.soleproprietor,
            login = account.login,
            password = account.pass,
            description = account.descr,
            name = account.name,
            phone = account.phone,
            fax = account.fax,
            email = account.email,
            mobile = account.mobile,
            bankName = account.bankname,
            branchBankName = account.branchbankname,
            treasuryName = account.treasuryname,
            treasuryAccount = account.treasuryaccount,
            bik = account.bik,
            setti = account.settl,
            corr = account.corr,
            kpp = account.kpp,
            inn = account.inn,
            ogrn = account.ogrn,
            okpo = account.okpo,
            okved = account.okved,
            abonentName = account.abonentname,
            abonentSurname = account.abonentsurname,
            abonentPatronymic = account.abonentpatronymic
        ),
        agreements = agreements.map {
            Agreement(
                agrmId = it.agrmid,
                uid = it.uid,
                operId = it.operid,
                curId = it.curid,
                bNotify = it.bnotify,
                vGroups = it.vgroups,
                penaltyMethod = it.penaltymethod,
                monthBlockDay = it.monthblockday,
                balance = it.balance,
                credit = it.credit,
                promiseCredit = it.promisecredit,
                installments = it.installments,
                balanceStatus = it.balancestatus,
                friendAgrmId = it.friendagrmid,
                paymentMethod = convertPaymentMethodTYpe(it.paymentmethod),
                blockDays = it.blockdays,
                blockMonths = it.blockmonths,
                orderPayDay = it.orderpayday,
                blockOrders = it.blockorders,
                blockAmount = it.blockamount,
                ownerId = it.ownerid,
                isDefault = it.isdefault,
                number = it.number,
                date = it.date,
                closeDon = it.closedon,
                bCheck = it.bcheck,
                symbol = it.symbol,
                username = it.username,
                initialBalance = it.initialbalance,
                code = it.code
            )
        }
    )
}

fun ImageDataResponse.convertToImageData(): ImageData {
    return ImageData(
        color = result.color,
        image = result.image
    )
}

fun RecoverPasswordDto.convertToRecoverPassword(): RecoverPassword {
    return RecoverPassword(
        recordId = recordId,
        destination = destination
    )
}

fun ClientVgroupFullResponse.toClientVGroup(): ClientVroup {
    return ClientVroup(
        agrmId = vGroup.agrmId,
        vgId = vGroup.vgId,
        blocked = convertToTypeBlockVGroup(vGroup.blocked),
        tarifId = vGroup.tarifId,
        tarifDescr = vGroup.tarifDescr,
        login = vGroup.login,
        serviceVolume = vGroup.serviceVolume,
        serviceRent = vGroup.serviceRent,
        agentDescr = vGroup.agentDescr.replace("Netflow", ""),
        speed = vGroup.curShape / 1000,
        currentModifier = ModifierData(
            type = vGroup.currentModifier.type,
            value = vGroup.currentModifier.value
        ),
        addresses = addresses.map { it.address }
    )
}

fun ClientShortStatDto.toShortStat(): ShortStat {
    return ShortStat(
        agrmId = agrmId ?: 0L,
        vgId = vgId ?: 0L,
        amount = amount ?: 0.0,
        agentDescr = agentDescr ?: "",
        currSymbol = currSymbol ?: ""
    )
}

fun PaymentHistoryDto.toHistoryPayment(): HistoryPayment {
    return HistoryPayment(
        timestamp = Instant.fromEpochSeconds(timestamp)
            .toLocalDateTime(TimeZone.currentSystemDefault()),
        amount = amountCurr,
        uid = uid,
        status = convertToHistoryStatusPayment(payDto.status),
        currency = currSymb,
        message = mgr
    )
}


fun DebitDto.toHistoryDebit(): HistoryDebit {
    return HistoryDebit(
        amount = amount.roundTo(2),
        yearMonth = LocalDate.parse(yearMonth),
    )
}


fun VgroupUsbBoxDto.toVgroupUsbBox(): VgroupUsbBox {
    return VgroupUsbBox(
        activated = fromBillingToLocalDateTime(service.activated),
        state = service.state,
        rate = service.rate,
        price = catAbove,
        vgLogin = vgLogin,
        tarDescr = tarDescr,
        symbol = symbol
    )
}

fun ClientInfoDto.toClientInfo(): ClientInfo {
    return ClientInfo(
        email = email,
        emailIsConfirmed = emailIsConfirmed,
        kontPerson = kontPerson,
        mobile = mobile,
        mobileIsConfirmed = mobileIsConfirmed,
        offerIsAccepted = offerIsAccepted,
        passIsTemporary = passIsTemporary,
        password = password,
        phone = phone,
        triggerContactDataReminder = triggerContactDataReminder
    )
}

fun ClientNoticesDto.toClientNotices(): ClientNotices {
    return ClientNotices(
        uid = uid,
        notices = notices.map {
            Notice(
                descr = it.descr,
                email = it.email,
                messenger = it.messenger,
                name = it.name,
                sms = it.sms,
                type = it.type,
                value = it.value
            )
        }
    )
}

fun BlockingDto.toBlocking(): BlockVgroup {
    return BlockVgroup(
        uid = uid,
        agrmId = agrmId,
        agrmNum = agrmNum,
        blkReq = convertToTypeBlockVGroup(blkReq),
        changeTime = if (changeTime == EMPTY_YEAR) null else fromBillingToLocalDateTime(
            changeTime
        ),
        comment = comment,
        freewill = freewill,
        groupId = groupId,
        id = id,
        login = login,
        mgrDescr = mgrDescr,
        mgrName = mgrName,
        recordId = recordId,
        timeTo = fromBillingToLocalDateTime(timeTo),
        unBlockedManagerDescr = unBlockedManagerDescr,
        unBlockedManagerLogin = unBlockedManagerLogin,
        unBlockedManagerName = unBlockedManagerName,
        username = username,
        vgId = vgId,
    )
}

fun PPSettingsDto.toPPSettings(): PPSettings {
    return PPSettings(
        promiseAvailable = promiseAvailable,
        promiseBlockDays = promiseBlockDays,
        promiseFee = promiseFee,
        promiseLimit = promiseLimit,
        promiseMax = promiseMax,
        promiseMin = promiseMin,
        promiseOnDays = promiseOnDays,
        promiseRent = promiseRent,
        promiseTill = promiseTill
    )
}

fun PromisePaymentDto.toPromisePayment(): PromisePayment {
    return PromisePayment(
        agrmId = agrmId,
        agrmNum = agrmNum,
        amount = amount,
        cancelFio = cancelFio,
        cancelPerson = cancelPerson,
        currId = currId,
        debt = debt,
        fee = fee,
        modFio = modFio,
        modPerson = modPerson,
        payId = payId,
        promiseDate = fromBillingToLocalDateTime(promiseDate),
        promiseTill = fromBillingToLocalDateTime(promiseTill),
        recordId = recordId,
        status = convertToStatusPromisePayment(status),
        symbol = symbol,
        username = username
    )
}

fun SharedPostDto.toSharedPost(): SharedPost {
    return SharedPost(
        groupId = groupId,
        pid = pid,
        postCatId = postCatId,
        postTime = fromBillingToLocalDateTime(postTime),
        status = status,
        subject = subject,
        text = text,
        uid = uid
    )
}


