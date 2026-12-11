package com.kvadroks.billing.ui.promise_screen

sealed interface PromiseScreenAction {
    class UpdateAmount(val amount: String): PromiseScreenAction
    data object SetPromisePayment: PromiseScreenAction
}