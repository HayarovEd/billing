package com.kvadroks.chat.di


import com.kvadroks.chat.data.repository.DataStoreRepositoryImpl
import com.kvadroks.chat.data.repository.FileRepositoryImpl
import com.kvadroks.chat.data.repository.NotificationRepositoryImpl
import com.kvadroks.chat.data.repository.RemoteRepositoryImpl
import com.kvadroks.chat.data.repository.ServiceChatRepositoryImpl
import com.kvadroks.chat.data.repository.WebSocketChatRepositoryImpl
import com.kvadroks.chat.domain.repository.AuthUseCase
import com.kvadroks.chat.domain.repository.DataStoreChatRepository
import com.kvadroks.chat.domain.repository.DownloadAnsSaveUseCase
import com.kvadroks.chat.domain.repository.FileRepository
import com.kvadroks.chat.domain.repository.NotificationRepository
import com.kvadroks.chat.domain.repository.RemoteChatRepository
import com.kvadroks.chat.domain.repository.ServiceChatRepository
import com.kvadroks.chat.domain.repository.WebSocketChatRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repoChatModule = module {
    singleOf(::RemoteRepositoryImpl) { bind<RemoteChatRepository>() }
    singleOf(::DataStoreRepositoryImpl) { bind<DataStoreChatRepository>() }
    singleOf(::WebSocketChatRepositoryImpl) { bind<WebSocketChatRepository>() }
    singleOf(::NotificationRepositoryImpl) { bind<NotificationRepository>() }
    singleOf(::FileRepositoryImpl) { bind<FileRepository>() }

    factoryOf (::AuthUseCase) { bind<AuthUseCase>() }
    factoryOf (::DownloadAnsSaveUseCase) { bind<DownloadAnsSaveUseCase>() }
    singleOf(::ServiceChatRepositoryImpl) {bind<ServiceChatRepository>()}
}
