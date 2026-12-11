package com.kvadroks.billing.data.repository

import android.app.Application
import com.kvadroks.download_install.utils.getCurrentAppVersionName
import com.kvadroks.billing.domain.repository.ServiceRepository


class ServiceRepositoryImpl(private val application: Application) : ServiceRepository {

    override fun getVersionName(): String? {
        return application.getCurrentAppVersionName()
    }
}