package com.kvadroks.chat.domain.repository

import android.net.Uri
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.ResultWork
import java.io.File

interface FileRepository {
    suspend fun saveFile(
        byteArray: ByteArray,
        fileName: String
    ): ResultWork<Uri, ChatDataError.FileErrorChat>

    suspend fun saveFileLocal(
        url: String,
        fileName: String,
        token: String,
    ): ResultWork<Unit, ChatDataError.FileErrorChat>

    suspend fun getFileFromUri(uri: Uri): File?
}