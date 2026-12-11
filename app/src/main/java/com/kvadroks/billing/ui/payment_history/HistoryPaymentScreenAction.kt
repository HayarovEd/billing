package com.kvadroks.billing.ui.payment_history

import com.kvadroks.billing.domain.model.PeriodHistory

sealed interface HistoryPaymentScreenAction {
    class GetHistoryByPeriod(val periodHistory: PeriodHistory): HistoryPaymentScreenAction
    class SwitchTypeScreen(val typeScreen: TypeScreen): HistoryPaymentScreenAction
}