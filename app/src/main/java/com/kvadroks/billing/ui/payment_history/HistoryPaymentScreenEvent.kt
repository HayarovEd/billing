package com.kvadroks.billing.ui.payment_history

import com.kvadroks.billing.ui.uikit.UiText

sealed interface HistoryPaymentScreenEvent {
    data class OnMessage(val message: UiText) :HistoryPaymentScreenEvent
    data object NavigateEvent : HistoryPaymentScreenEvent
}