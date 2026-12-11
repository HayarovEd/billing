package com.kvadroks.chat.ui.navigation

import kotlinx.serialization.Serializable

sealed class NavigationChatRoute {

    @Serializable
    data class MainRoute(
        val name: String,
        val login:String,
        val email: String,
        val operId: Long,
        val phone: String,
    ): NavigationChatRoute()
    @Serializable
    data class ChatRoute(
        val chatId: String,
    ): NavigationChatRoute()
}