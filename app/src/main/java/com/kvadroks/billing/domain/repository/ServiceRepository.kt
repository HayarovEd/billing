package com.kvadroks.billing.domain.repository


interface ServiceRepository {
    fun getVersionName(): String?
}