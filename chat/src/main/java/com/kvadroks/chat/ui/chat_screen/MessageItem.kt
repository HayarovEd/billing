package com.kvadroks.chat.ui.chat_screen

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kvadroks.chat.R
import com.kvadroks.chat.domain.model.BaseMessage
import com.kvadroks.chat.domain.model.Message
import com.kvadroks.chat.domain.model.MessageFile
import com.kvadroks.chat.domain.model.MimeTypes
import com.kvadroks.chat.domain.model.StatusMessage
import com.kvadroks.chat.domain.model.TmpMessage
import com.kvadroks.chat.ui.uikit.UiIconButton
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

@Composable
fun MessageItem(
    message: BaseMessage,
    token: String,
    onAction: (ChatScreenAction) -> Unit
) {
    var showRetryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(message.id, message.statusMessage) {
        if (message.isSupport && message.statusMessage != StatusMessage.READED) {
            onAction(ChatScreenAction.SetMessageAsRead(message.id))
        }
    }
    val alignment = if (message.isSupport) Alignment.Start else Alignment.End
    val backgroundColor = if (message.isSupport) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val textColor = if (message.isSupport) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (message.statusMessage == StatusMessage.ERROR_SEND) {
                        Modifier.clickable { showRetryDialog = true }
                    } else Modifier
                )
                .drawBehind {
                    val cornerRadius = 16.dp.toPx()
                    val tailSize = 8.dp.toPx()
                    val path = Path().apply {
                        if (message.isSupport) {
                            // Хвостик слева внизу
                            moveTo(cornerRadius, 0f)
                            lineTo(size.width - cornerRadius, 0f)
                            arcTo(Rect(size.width - 2 * cornerRadius, 0f, size.width, 2 * cornerRadius), 270f, 90f, false)
                            lineTo(size.width, size.height - cornerRadius)
                            arcTo(Rect(size.width - 2 * cornerRadius, size.height - 2 * cornerRadius, size.width, size.height), 0f, 90f, false)
                            lineTo(cornerRadius, size.height)
                            // Рисуем хвостик
                            lineTo(-tailSize, size.height)
                            lineTo(0f, size.height - tailSize)
                            lineTo(0f, cornerRadius)
                            arcTo(Rect(0f, 0f, 2 * cornerRadius, 2 * cornerRadius), 180f, 90f, false)
                        } else {
                            // Хвостик справа внизу
                            moveTo(cornerRadius, 0f)
                            lineTo(size.width - cornerRadius, 0f)
                            arcTo(Rect(size.width - 2 * cornerRadius, 0f, size.width, 2 * cornerRadius), 270f, 90f, false)
                            // Рисуем хвостик
                            lineTo(size.width, size.height - tailSize)
                            lineTo(size.width + tailSize, size.height)
                            lineTo(size.width - cornerRadius, size.height)
                            lineTo(cornerRadius, size.height)
                            arcTo(Rect(0f, size.height - 2 * cornerRadius, 2 * cornerRadius, size.height), 90f, 90f, false)
                            lineTo(0f, cornerRadius)
                            arcTo(Rect(0f, 0f, 2 * cornerRadius, 2 * cornerRadius), 180f, 90f, false)
                        }
                        close()
                    }
                    drawPath(path, color = backgroundColor)
                }
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                if (message is Message) {
                    if (message.files.isNotEmpty()) {
                        MessageFiles(
                            files = message.files,
                            token = token,
                            onAction = onAction
                        )
                        if (message.text.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
                if (message is TmpMessage) {
                    if (message.urisFile.isNotEmpty()) {
                        TmpMessageFiles(
                            files = message.urisFile,
                            token = token,
                            onAction = onAction
                        )
                        if (message.text.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
                if (message.text.isNotEmpty()) {
                    Text(text = message.text, color = textColor)
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!message.isSupport) {
                        if (message.statusMessage == StatusMessage.ERROR_SEND) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Ошибка отправки",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { showRetryDialog = true }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        } else {
                            StatusIndicator(status = message.statusMessage)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                    Text(
                        text = message.date.toString().substring(11, 16),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.statusMessage == StatusMessage.ERROR_SEND) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

            }
        }
    }

    if (showRetryDialog && message is TmpMessage) {
        AlertDialog(
            onDismissRequest = { showRetryDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(text = "Ошибка отправки")
            },
            text = {
                Text(text = "Не удалось отправить сообщение. Повторить отправку?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRetryDialog = false
                        onAction(ChatScreenAction.RetrySendMessage(message.id))
                    }
                ) {
                    Text(text = "Повторить")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            showRetryDialog = false
                            onAction(ChatScreenAction.DeleteTmpMessage(message.id))
                        }
                    ) {
                        Text(
                            text = "Удалить",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(
                        onClick = { showRetryDialog = false }
                    ) {
                        Text(text = "Отмена")
                    }
                }
            }
        )
    }
}

@Composable
private fun MessageFiles(
    token: String,
    files: List<MessageFile>,
    onAction: (ChatScreenAction) -> Unit
) {
    FlowRow(
        //modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = 3
    ) {
        files.forEach { file ->
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
                FileItem(
                    file = file,
                    token = token,
                    onAction = onAction
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(bottomStart = 36.dp)
                        )
                        .padding(start = 4.dp, bottom = 4.dp)
                ) {
                    UiIconButton(
                        modifier = Modifier.size(36.dp),
                        onClick = {
                            onAction(
                                ChatScreenAction.SaveFileLocal(
                                    fileName = file.fileUrl,
                                    originalName = file.originalName
                                )
                            )
                        },
                        icon = ImageVector.vectorResource(R.drawable.download_24dp),
                        size = 24.dp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun TmpMessageFiles(
    token: String,
    files: List<Uri>,
    onAction: (ChatScreenAction) -> Unit
) {
    FlowRow(
        //modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = 3
    ) {
        files.forEach { file ->
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                TmpFileItem(
                    fileUri = file,
                    token = token,
                    onAction = onAction
                )
            }

        }
    }
}



@Composable
private fun StatusIndicator(status: StatusMessage) {
    val text = when (status) {
        StatusMessage.SENDED -> "..."
        StatusMessage.DELIVERED -> "✓"
        StatusMessage.ERROR_SEND -> "!"
        StatusMessage.READED -> "✓✓"
    }
    Text(
        text = text,
        fontSize = 10.sp,
        modifier = Modifier.padding(top = 2.dp),
        color = if (status == StatusMessage.ERROR_SEND) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    )
}

@Preview(showBackground = true)
@Composable
private fun MessageItemUserPreview() {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    MaterialTheme {
        Box(modifier = Modifier.padding(8.dp)) {
            MessageItem(
                message = Message(
                    date = now,
                    id = "1",
                    isSupport = false,
                    text = "Здравствуйте, у меня вопрос по оплате.",
                    statusMessage = StatusMessage.DELIVERED,
                    files = listOf(
                        MessageFile(
                            fileSize = 1024,
                            fileUrl = "https://example.com/image.jpg",
                            mimeType = MimeTypes.Image.JPEG,
                            originalName = "image.jpg"
                        )
                    )
                ),
                token = "",
                onAction = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageItemSupportPreview() {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    MaterialTheme {
        Box(modifier = Modifier.padding(8.dp)) {
            MessageItem(
                message = Message(
                    date = now,
                    id = "2",
                    isSupport = true,
                    text = "Добрый день! Слушаю вас.",
                    statusMessage = StatusMessage.READED,
                    files = emptyList()
                ),
                token = "",
                onAction = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageItemErrorPreview() {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    MaterialTheme {
        Box(modifier = Modifier.padding(8.dp)) {
            MessageItem(
                message = TmpMessage(
                    date = now,
                    id = "err_1",
                    isSupport = false,
                    text = "Сообщение, которое не удалось отправить",
                    statusMessage = StatusMessage.ERROR_SEND,
                    urisFile = emptyList()
                ),
                token = "",
                onAction = {}
            )
        }
    }
}
