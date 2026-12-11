package com.kvadroks.billing.domain.utils

import com.kvadroks.billing.BuildConfig


const val APP_PREFERENCES = "auth_settings"
const val BASE_URL: String = BuildConfig.BASE_URL
const val BASE_PAYMENT_URL: String = BuildConfig.BASE_PAYMENT_URL
const val NUMBER_NPO_CODIT: String = BuildConfig.PROVIDER_NPO_CODIT
const val NUMBER_EMNET: String = BuildConfig.PROVIDER_EMNET
const val NUMBER_PTK: String = BuildConfig.PROVIDER_PTK


const val LAST_EMAIL = "last_email"
const val LAST_PASSWORD = "last_password"
const val LABEL_BEARER = "label_bearer"

const val MAX_YEAR = 9999
const val EMPTY_YEAR = "0000-00-00 00:00:00"

const val MASK = "+0(000)000-00-00"
const val MASK_NUMBER = '0'