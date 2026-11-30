package com.impuls.chat.ui.chat_screen

import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.impuls.chat.domain.model.DownloadTypeFromUseCase
import com.impuls.chat.domain.model.MimeTypes
import com.impuls.chat.domain.model.StatusMessage
import com.impuls.chat.domain.model.TmpMessage
import com.impuls.chat.domain.model.WebSocketChatMessage
import com.impuls.chat.domain.repository.AuthUseCase
import com.impuls.chat.domain.repository.DataStoreChatRepository
import com.impuls.chat.domain.repository.DownloadAnsSaveUseCase
import com.impuls.chat.domain.repository.FileRepository
import com.impuls.chat.domain.repository.RemoteChatRepository
import com.impuls.chat.domain.repository.WebSocketChatRepository
import com.impuls.chat.domain.utils.ResultWork
import com.impuls.chat.domain.utils.Utils
import com.impuls.chat.ui.chat_screen.ChatScreenEvent.NavigateToLogin
import com.impuls.chat.ui.chat_screen.ChatScreenEvent.OnMessage
import com.impuls.chat.ui.chat_screen.ChatScreenEvent.OpenAnotherApp
import com.impuls.chat.ui.navigation.NavigationChatRoute
import com.impuls.chat.ui.uikit.asUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatScreenViewModel(
    savedStateHandle: SavedStateHandle,
    private val remoteRepository: RemoteChatRepository,
    private val authUseCase: AuthUseCase,
    private val webSocketChatRepository: WebSocketChatRepository,
    private val dataStoreRepository: DataStoreChatRepository,
    private val downloadAnsSaveUseCase: DownloadAnsSaveUseCase,
    private val fileRepository: FileRepository,
) : ViewModel() {

    private val routeData = savedStateHandle.toRoute<NavigationChatRoute.ChatRoute>()

    private val _state = MutableStateFlow(
        ChatScreenState()
    )
    val state = _state
        .onStart {
            initializeData()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ChatScreenState()
        )

    init {
        observeToken()
    }

    private var webSocketJob: Job? = null
    private val eventChannel = Channel<ChatScreenEvent>()
    val events = eventChannel.receiveAsFlow()

    private fun initializeData() {
        viewModelScope.launch {
            withAuth { token ->
                getChatById(token)
                startWebSocket(token)
            }
        }
    }

    fun onAction(action: ChatScreenAction) {
        viewModelScope.launch {
            when (action) {
                is ChatScreenAction.SendMessage -> {
                    withAuth {
                        sendMessage(
                            accessToken = it,
                            message = action.message,
                            uriFiles = _state.value.attachedFiles
                        )
                    }
                }

                ChatScreenAction.CloseChat -> {
                    closeChat()
                }

                is ChatScreenAction.UpdateCurrentMessage -> {
                    _state.update { it.copy(currentMessage = action.message) }
                }

                is ChatScreenAction.AttachFile -> {
                    _state.update { it.copy(attachedFiles = it.attachedFiles + action.uri) }
                }

                is ChatScreenAction.RemoveFile -> {
                    _state.update { it.copy(attachedFiles = it.attachedFiles - action.uri) }
                }

                is ChatScreenAction.SetMessageAsRead -> {
                    withAuth {
                        markMessageAsRead(
                            messageId = action.messageId,
                            accessToken = it
                        )
                    }
                }

                is ChatScreenAction.ViewMedia -> {
                    _state.update { it.copy(selectedFile = action.file) }
                }

                is ChatScreenAction.OpenFileAnotherApp -> {
                    withAuth {
                        openFile(
                            fileName = action.fileName,
                            originalName = action.originalName,
                            mimeType = action.mimeType,
                            accessToken = it
                        )
                    }
                }

                is ChatScreenAction.SaveFileLocal -> {
                    withAuth {
                        downloadFile(
                            url = action.fileName,
                            fileName = action.originalName,
                            accessToken = it
                        )
                    }
                }

                is ChatScreenAction.RetrySendMessage -> {
                    withAuth {
                        retrySendMessage(
                            accessToken = it,
                            messageId = action.messageId
                        )
                    }
                }

                is ChatScreenAction.DeleteTmpMessage -> {
                    deleteTmpMessage(action.messageId)
                }

                is ChatScreenAction.SelectCsatRating -> {
                    _state.update { it.copy(selectedRating = action.rating) }
                }

                is ChatScreenAction.UpdateCsatComment -> {
                    if (action.comment.length <= 2000) {
                        _state.update { it.copy(csatCommentInput = action.comment) }
                    }
                }

                ChatScreenAction.SubmitCsatRating -> {
                    withAuth { token ->
                        submitCsatRating(token)
                    }
                }
            }
        }
    }

    private fun observeToken() {
        viewModelScope.launch {
            dataStoreRepository.getToken().collectLatest { collector ->
                _state.update {
                    it.copy(
                        token = collector?.access ?: ""
                    )
                }
            }
        }
    }

    private suspend fun withAuth(
        action: suspend (String) -> Unit,
    ) {
        _state.update { it.copy(isLoading = true) }
        authUseCase.invoke(
            function = {
                action(it)
            },
            onError = {
                Log.e("ChatScreenVM", "Auth error: $it")
                eventChannel.send(OnMessage(it.asUiText()))
            },
        )
        _state.update { it.copy(isLoading = false) }
    }

    private suspend fun getChatById(accessToken: String) {
        _state.update { it.copy(isLoading = true) }
        when (val result = remoteRepository.getChatById(
            accessToken = accessToken,
            chatId = routeData.chatId
        )) {
            is ResultWork.Error -> {
                Log.e("ChatScreenVM", "getChatById error: ${result.error}")
                eventChannel.send(OnMessage(result.error.asUiText()))
            }

            is ResultWork.Success -> {
                _state.update { it.copy(chat = result.data) }
            }
        }
        _state.update { it.copy(isLoading = false) }
    }

    private suspend fun sendMessage(
        accessToken: String,
        message: String,
        uriFiles: List<Uri>
    ) {
        val newMessage = TmpMessage(
            text = message,
            urisFile = uriFiles
        )
        _state.update {
            it.copy(
                currentMessage = "",
                attachedFiles = emptyList(),
                tmpMessages = it.tmpMessages + newMessage
            )
        }

        executeSendMessage(
            accessToken = accessToken,
            tmpMessage = newMessage
        )
    }

    private suspend fun retrySendMessage(
        accessToken: String,
        messageId: String
    ) {
        val targetMessage = _state.value.tmpMessages.find { it.id == messageId } ?: return

        _state.update { state ->
            state.copy(
                tmpMessages = state.tmpMessages.map { tmp ->
                    if (tmp.id == messageId) tmp.copy(statusMessage = StatusMessage.SENDED) else tmp
                }
            )
        }

        executeSendMessage(
            accessToken = accessToken,
            tmpMessage = targetMessage
        )
    }

    private suspend fun executeSendMessage(
        accessToken: String,
        tmpMessage: TmpMessage
    ) {
        val files = tmpMessage.urisFile.mapNotNull { fileRepository.getFileFromUri(it) }

        when (val result = remoteRepository.sendMessage(
            accessToken = accessToken,
            chatId = routeData.chatId,
            message = tmpMessage.text,
            files = files.ifEmpty { null }
        )) {
            is ResultWork.Error -> {
                eventChannel.send(OnMessage(result.error.asUiText()))
                _state.update { state ->
                    state.copy(
                        tmpMessages = state.tmpMessages.map { tmp ->
                            if (tmp.id == tmpMessage.id) tmp.copy(statusMessage = StatusMessage.ERROR_SEND) else tmp
                        }
                    )
                }
            }

            is ResultWork.Success -> {
                _state.update { state ->
                    state.copy(
                        tmpMessages = state.tmpMessages.map { tmp ->
                            if (tmp.id == tmpMessage.id) tmp.copy(statusMessage = StatusMessage.DELIVERED) else tmp
                        }
                    )
                }
            }
        }
    }

    private fun deleteTmpMessage(messageId: String) {
        _state.update { state ->
            state.copy(
                tmpMessages = state.tmpMessages.filterNot { it.id == messageId }
            )
        }
    }

    private suspend fun closeChat() {
        webSocketJob?.cancel()
        eventChannel.send(NavigateToLogin)
    }

    private fun startWebSocket(accessToken: String) {
        webSocketJob?.cancel()
        webSocketJob = viewModelScope.launch {
            webSocketChatRepository.updateLiveChat(
                accessToken = accessToken,
                chatId = routeData.chatId
            ).collect { result ->
                when (result) {
                    is ResultWork.Error -> {
                        Log.e("ChatScreenVM", "WS error: ${result.error}")
                        eventChannel.send(OnMessage(result.error.asUiText()))
                    }

                    is ResultWork.Success -> {
                        val data = result.data
                        if (data is WebSocketChatMessage.UpdateChatMessage) {
                            handleChatUpdate(data)
                        }
                    }
                }
            }
        }
    }

    private fun handleChatUpdate(data: WebSocketChatMessage.UpdateChatMessage) {
        _state.update { state ->
            val mergeResult = state.chat?.let { existingChat ->
                Utils.mergeChatUpdates(existingChat, data.chat)
            } ?: (data.chat to emptyList())

            state.copy(
                tmpMessages = state.tmpMessages.filter { it.statusMessage == StatusMessage.ERROR_SEND },
                chat = mergeResult.first
            )
        }
    }

    private suspend fun submitCsatRating(accessToken: String) {
        val rating = _state.value.selectedRating
        if (rating !in 1..5) return
        val comment = _state.value.csatCommentInput.ifBlank { null }

        _state.update { it.copy(isSubmittingRating = true) }
        when (val result = remoteRepository.rateChat(
            accessToken = accessToken,
            chatId = routeData.chatId,
            rating = rating,
            comment = comment
        )) {
            is ResultWork.Error -> {
                Log.e("ChatScreenVM", "rateChat error: ${result.error}")
                eventChannel.send(OnMessage(result.error.asUiText()))
            }

            is ResultWork.Success -> {
                _state.update { it.copy(chat = result.data) }
            }
        }
        _state.update { it.copy(isSubmittingRating = false) }
    }

    private suspend fun markMessageAsRead(
        messageId: String,
        accessToken: String
    ) {
        when (val result = remoteRepository.markMessageAsRead(
            accessToken = accessToken,
            messageId = messageId
        )) {
            is ResultWork.Error -> {
                Log.e("ChatScreenVM", "markAsRead error: ${result.error}")
                eventChannel.send(OnMessage(result.error.asUiText()))
            }

            is ResultWork.Success -> {}
        }
    }

    private suspend fun openFile(
        fileName: String,
        mimeType: MimeTypes.MimeType,
        accessToken: String,
        originalName: String
    ) {
        downloadAnsSaveUseCase.invoke(
            accessToken = accessToken,
            originalName = originalName,
            fileName = fileName
        ).collect { collector ->
            when (collector) {
                is DownloadTypeFromUseCase.Failed -> {
                    eventChannel.send(OnMessage(collector.error.asUiText()))
                }

                is DownloadTypeFromUseCase.Finished -> {
                    eventChannel.send(
                        OpenAnotherApp(
                            uri = collector.uri,
                            mimeType = mimeType
                        )
                    )
                }

                is DownloadTypeFromUseCase.Progress -> {
                    _state.update {
                        it.copy(
                            progressDownload = collector.value
                        )
                    }
                }

                DownloadTypeFromUseCase.Started -> {
                    _state.update {
                        it.copy(
                            progressDownload = ""
                        )
                    }
                }
            }
        }
    }

    private suspend fun downloadFile(
        url: String,
        fileName: String,
        accessToken: String
    ) {
        when (val result = fileRepository.saveFileLocal(
            url = url,
            fileName = fileName,
            token = accessToken
        )) {
            is ResultWork.Error -> {
                eventChannel.send(OnMessage(result.error.asUiText()))
            }

            is ResultWork.Success -> {}
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketJob?.cancel()
    }
}
