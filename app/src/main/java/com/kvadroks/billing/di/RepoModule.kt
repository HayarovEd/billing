package com.kvadroks.billing.di


import com.kvadroks.billing.data.repository.AccountRepositoryImpl
import com.kvadroks.billing.data.repository.CKassaPaymentRepository
import com.kvadroks.billing.data.repository.DataStoreRepositoryImpl
import com.kvadroks.billing.data.repository.JwtRepositoryImpl
import com.kvadroks.billing.data.repository.AuthRepositoryImpl
import com.kvadroks.billing.data.repository.BillingPaymentRepositoryImpl
import com.kvadroks.billing.data.repository.BlockingRepositoryImpl
import com.kvadroks.billing.data.repository.HomeRepositoryImpl
import com.kvadroks.billing.data.repository.ServiceRepositoryImpl
import com.kvadroks.billing.domain.repository.AccountRepository
import com.kvadroks.billing.domain.repository.DataStoreRepository
import com.kvadroks.billing.domain.repository.JwtRepository
import com.kvadroks.billing.domain.repository.PaymentRepository
import com.kvadroks.billing.domain.repository.AuthRepository
import com.kvadroks.billing.domain.repository.BillingPaymentRepository
import com.kvadroks.billing.domain.repository.BlockingRepository
import com.kvadroks.billing.domain.repository.HomeRepository
import com.kvadroks.billing.domain.repository.ServiceRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repoModule = module {
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    singleOf(::DataStoreRepositoryImpl) { bind<DataStoreRepository>() }
    singleOf(::CKassaPaymentRepository) { bind<PaymentRepository>() }
    singleOf(::JwtRepositoryImpl) { bind<JwtRepository>() }
    singleOf(::AccountRepositoryImpl) { bind<AccountRepository>() }
    singleOf(::HomeRepositoryImpl) {bind<HomeRepository>()}
    singleOf(::BillingPaymentRepositoryImpl) {bind<BillingPaymentRepository>()}
    singleOf(::BlockingRepositoryImpl) {bind<BlockingRepository>()}
    singleOf(::ServiceRepositoryImpl) {bind<ServiceRepository>()}
}
