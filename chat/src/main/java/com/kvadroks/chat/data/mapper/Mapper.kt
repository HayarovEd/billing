package com.kvadroks.chat.data.mapper

import com.kvadroks.chat.data.remote.response.GroupDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.ChatCategoryDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.ChatDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.ConnectionDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.FileDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.MessageDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.RoleDto
import com.kvadroks.chat.data.remote.response.create_chat_dto.UserDto
import com.kvadroks.chat.domain.model.Chat
import com.kvadroks.chat.domain.model.ChatCategory
import com.kvadroks.chat.domain.model.Connection
import com.kvadroks.chat.domain.model.Group
import com.kvadroks.chat.domain.model.Message
import com.kvadroks.chat.domain.model.MessageFile
import com.kvadroks.chat.domain.model.MimeTypes.convertToMimeType
import com.kvadroks.chat.domain.model.Role
import com.kvadroks.chat.domain.model.StatusMessage
import com.kvadroks.chat.domain.model.User
import com.kvadroks.chat.domain.utils.Utils

fun GroupDto.convertToGroup(): Group {
    return Group(
        id = id,
        name = name,
        operId = operId
    )
}

fun RoleDto.convertToRole(): Role {
    return Role(
        id = this.id,
        name = this.name
    )
}

fun UserDto.convertToUser(): User {
    return User(
        id = this.id,
        name = this.name,
        email = this.email,
        isDisabled = this.isDisabled,
        role = this.role.convertToRole()
    )
}

fun MessageDto.convertToMessage(): Message {
    return Message(
        date = Utils.convertToLocalDateTime(this.date),
        id = this.id,
        isSupport = this.isSupport,
        text = this.text,
        statusMessage = if (this.isRead) StatusMessage.READED else StatusMessage.DELIVERED,
        files = this.files.map { it.convertToFile() }
    )
}

fun ConnectionDto.convertToConnection(): Connection {
    return Connection(
        end = if (this.end != null) Utils.convertToLocalDateTime(this.end) else null,
        id = this.id,
        messages = this.messages?.map { it.convertToMessage() } ?: emptyList(),
        start = Utils.convertToLocalDateTime(
            this.start
        ),
        user = this.user?.convertToUser()
    )
}

fun ChatCategoryDto.convertToChatCategory(): ChatCategory {
    return ChatCategory(
        id = this.id,
        name = this.name,
        isActive = this.isActive,
        sortOrder = this.sortOrder
    )
}

fun ChatDto.convertToChat(): Chat {
    return Chat(
        connections = this.connections.map { it.convertToConnection() },
        createdDate = Utils.convertToLocalDateTime(this.createdDate),
        email = this.email,
        id = this.id,
        isOpen = this.isOpen,
        isWork = this.isWork,
        name = this.name,
        login = this.login,
        phone = this.phone,
        group = Group(
            id = this.group.id,
            name = this.group.name,
            operId = this.group.operId
        ),
        isActive = this.isActive,
        unreadMessagesCount = this.unreadMessagesCount,
        category = this.category?.convertToChatCategory(),
        closedAt = this.closedAt?.let { Utils.convertToLocalDateTime(it) },
        csatRating = this.csatRating,
        csatComment = this.csatComment,
        csatRatedAt = this.csatRatedAt?.let { Utils.convertToLocalDateTime(it) }
    )
}

fun FileDto.convertToFile(): MessageFile {
    return MessageFile(
        fileSize = fileSize,
        fileUrl = imageUrl,
        originalName = originalName,
        mimeType = convertToMimeType(mimeType)
    )
}
