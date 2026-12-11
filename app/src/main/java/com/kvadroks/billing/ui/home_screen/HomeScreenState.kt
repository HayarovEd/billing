package com.kvadroks.billing.ui.home_screen

import com.kvadroks.billing.domain.model.ClientVroup

data class HomeScreenState(
    val agrmId: Long,
    val vGroups: List<ClientVroup> = emptyList(),
    val isLoading: Boolean = false,
    val selectedVGroupId: Long? = null,
)