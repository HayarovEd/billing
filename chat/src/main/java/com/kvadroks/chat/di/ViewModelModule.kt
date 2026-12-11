package com.kvadroks.chat.di


import com.kvadroks.chat.ui.chat_screen.ChatScreenViewModel
import com.kvadroks.chat.ui.main_screen.MainScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelChatModule = module {
    viewModelOf(::MainScreenViewModel)
    viewModelOf(::ChatScreenViewModel)
}
