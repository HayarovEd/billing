package com.impuls.chat.domain.model

data class ChatCategory(
    val id: String,
    val name: String,
    val isActive: Boolean,
    val sortOrder: Int
)
