package com.kvadroks.chat.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.huawei.hms.aaid.HmsInstanceId
import com.kvadroks.chat.domain.model.PushProvider
import com.kvadroks.chat.domain.repository.DataStoreChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.getValue

object PushInitializer : KoinComponent {

    private val dataStoreRepository: DataStoreChatRepository by inject()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val TAG = "PushInitializer"

    fun init(context: Context) {
        val provider = PushAvailabilityChecker.getAvailableProvider(context)
        savePushProvider(provider)

        when (provider) {
            PushProvider.FCM -> requestPushToken()
            PushProvider.HMS -> requestHmsToken(context)
            PushProvider.NONE -> Unit
        }
    }

    private fun requestPushToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            val token = task.result
            saveToken(token)
        }
    }

    private fun requestHmsToken(context: Context) {
        serviceScope.launch {
            try {
                val appId = com.huawei.agconnect.config.AGConnectServicesConfig
                    .fromContext(context)
                    .getString("client/app_id")

                val token = HmsInstanceId.getInstance(context).getToken(appId, "HCM")

                if (!token.isNullOrEmpty()) {
                    saveToken(token)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fetching HMS registration token failed", e)
            }
        }
    }

    private fun saveToken(token: String) {
        serviceScope.launch {
            dataStoreRepository.savePushToken(token)
            dataStoreRepository.isSentPushToken(false)
        }
    }

    private fun savePushProvider(provider: PushProvider) {
        serviceScope.launch {
            dataStoreRepository.saveTypePushProvider(provider)
        }
    }
}