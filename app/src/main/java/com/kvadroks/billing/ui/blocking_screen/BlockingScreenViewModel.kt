package com.kvadroks.billing.ui.blocking_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.kvadroks.billing.domain.model.TypeBlockVGroup
import com.kvadroks.billing.domain.repository.AccountRepository
import com.kvadroks.billing.domain.repository.BlockingRepository
import com.kvadroks.billing.domain.repository.DataStoreRepository
import com.kvadroks.billing.domain.repository.JwtRepository
import com.kvadroks.billing.domain.utils.ResultWork
import com.kvadroks.billing.domain.utils.convertToPairDate
import com.kvadroks.billing.ui.uikit.asUiText
import com.kvadroks.billing.ui.uikit.model.NavigationRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.time.Clock

class BlockingScreenViewModel(
    private val accountRepository: AccountRepository,
    private val blockingRepository: BlockingRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val jwtRepository: JwtRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val vgId = savedStateHandle.toRoute<NavigationRoute.BlockingRoute>().vgId

    private val _state = MutableStateFlow(BlockingScreenState())
    val state = _state
        .onStart {
            loadData(
                action = {
                    loadInitialData(it)
                    loadVgroups(it)
                },
                navigate = {
                    viewModelScope.launch {
                        eventChannel.send(BlockingScreenEvent.NavigateEvent)
                    }
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = BlockingScreenState()
        )

    private val eventChannel = Channel<BlockingScreenEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onAction(action: BlockingScreenAction) {
        when (action) {
            is BlockingScreenAction.UpdateSelectedDate -> {
                _state.value.copy(
                    selectedDate = action.date,
                )
                    .updateState()
            }

            is BlockingScreenAction.GetHistoryByPeriod -> {
                _state.value.copy(
                    periodHistory = action.periodHistory,
                )
                    .updateState()
                loadData(
                    action = {
                        val period = action.periodHistory.convertToPairDate()
                        loadHistoryBlocks(
                            token = it,
                            dateFrom = period.first,
                            dateTo = period.second
                        )
                    },
                    navigate = {
                        viewModelScope.launch {
                            eventChannel.send(BlockingScreenEvent.NavigateEvent)
                        }
                    }
                )
            }

            BlockingScreenAction.InsertBlock -> {
                loadData(
                    action = {
                        insertBlock(it)
                    },
                    navigate = {
                        viewModelScope.launch {
                            eventChannel.send(BlockingScreenEvent.NavigateEvent)
                        }
                    }
                )
            }
        }
    }

    private fun loadVgroups(token: String) {
        viewModelScope.launch {
            when (val result = accountRepository.getVGroups(
                token = token,
                agrmId = null,
                vgId = vgId
            )) {
                is ResultWork.Error -> {
                    eventChannel.send(BlockingScreenEvent.OnMessage(result.error.asUiText()))
                }

                is ResultWork.Success -> {
                    _state.value.copy(
                        vGroups = result.data,
                    )
                        .updateState()
                }
            }
        }
    }

    private fun loadInitialData(token: String) {
        val period = state.value.periodHistory.convertToPairDate()
        loadHistoryBlocks(
            token = token,
            dateFrom = period.first,
            dateTo = period.second
        )
    }


    private fun loadHistoryBlocks(
        token: String,
        dateFrom: LocalDate,
        dateTo: LocalDate
    ) {
        viewModelScope.launch {
            _state.value.copy(
                isLoading = true,
            )
                .updateState()
            when (val result = blockingRepository.getBlocking(
                token = token,
                vgId = vgId,
                dateTo = dateTo.plus(1, DateTimeUnit.DAY),
                dateFrom = dateFrom.plus(1, DateTimeUnit.DAY)
            )) {
                is ResultWork.Error -> {
                    _state.value.copy(
                        isLoading = false,
                    )
                        .updateState()
                    eventChannel.send(BlockingScreenEvent.OnMessage(result.error.asUiText()))
                }

                is ResultWork.Success -> {
                    _state.value.copy(
                        isLoading = false,
                        historyBlocks = result.data,
                    )
                        .updateState()
                }
            }
        }

    }

    private fun loadData(
        action: (String) -> Unit,
        navigate: () -> Unit
    ) {
        viewModelScope.launch {
            dataStoreRepository.getBearer().collect { token ->
                if (token != null) {
                    val expired = jwtRepository.decodeJwt(token)?.expired
                    expired?.let { exp ->
                        if (exp < Clock.System.now().epochSeconds) {
                            dataStoreRepository.removeBearer()
                            navigate()
                        } else {
                            action(token)
                        }
                    }
                } else {
                    viewModelScope.launch {
                        navigate()
                    }
                }
            }
        }
    }

    private fun insertBlock(token: String) {
        _state.value.vgroup?.let { vg ->
            viewModelScope.launch {
                _state.value.copy(
                    isLoading = true,
                )
                    .updateState()
                when (val result = blockingRepository.insertBlocking(
                    token = token,
                    changeTime = _state.value.selectedDate,
                    vgId = vgId,
                    agrmId = vg.agrmId,
                    blkReq = when (vg.blocked) {
                        TypeBlockVGroup.UNBLOCKED -> 2
                        TypeBlockVGroup.USER_BLOCKED -> 0
                        else -> return@launch
                    }
                )) {
                    is ResultWork.Error -> {
                        eventChannel.send(BlockingScreenEvent.OnMessage(result.error.asUiText()))
                    }
                    is ResultWork.Success -> {
                        loadVgroups(token)
                    }
                }
                _state.value.copy(
                    isLoading = false,
                )
                    .updateState()
            }
        }

    }

    private fun BlockingScreenState.updateState() {
        _state.update {
            this
        }
    }
}