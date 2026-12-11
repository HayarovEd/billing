package com.kvadroks.chat.ui.main_screen

import com.kvadroks.chat.domain.model.Chat
import com.kvadroks.chat.domain.model.Group

data class MainScreenState(
    val name: String = "",
    val login: String = "",
    val email: String = "",
    val operId: Long? = null,
    val group: Group? = null,
   //val isLoading: Boolean = false,
    val phone: String = "",
    val message: String = "",
    val chat: Chat? = null,
    val userChats: List<Chat> = emptyList(),
    val status: MainStatus = MainStatus.IDLE
)

enum class MainStatus {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR
}