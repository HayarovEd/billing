package com.kvadroks.billing.di


import com.kvadroks.billing.ui.blocking_screen.BlockingScreenViewModel
import com.kvadroks.billing.ui.home_screen.HomeScreenViewModel
import com.kvadroks.billing.ui.login_screen.LoginScreenViewModel
import com.kvadroks.billing.ui.payment_history.HistoryPaymentScreenViewModel
import com.kvadroks.billing.ui.payment_screen.PaymentScreenViewModel
import com.kvadroks.billing.ui.profile_screen.ProfileScreenViewModel
import com.kvadroks.billing.ui.promise_screen.PromiseScreenViewModel
import com.kvadroks.billing.ui.settings_screen.SettingsScreenViewModel
import com.kvadroks.billing.ui.splash_screen.SplashScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::LoginScreenViewModel)
    viewModelOf(::ProfileScreenViewModel)
    viewModelOf(::PaymentScreenViewModel)
    viewModelOf(::SplashScreenViewModel)
    viewModelOf(::HomeScreenViewModel)
    viewModelOf(::HistoryPaymentScreenViewModel)
    viewModelOf(::SettingsScreenViewModel)
    viewModelOf(::BlockingScreenViewModel)
    viewModelOf(::PromiseScreenViewModel)
}
