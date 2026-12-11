package com.kvadroks.chat.domain.repository

import com.kvadroks.chat.domain.model.DeviceData

interface ServiceChatRepository {
    fun getDeviceData(): DeviceData
}