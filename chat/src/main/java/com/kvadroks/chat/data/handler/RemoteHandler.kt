package com.kvadroks.chat.data.handler

import android.util.Log
import com.kvadroks.chat.data.remote.ErrorDto
import com.kvadroks.chat.domain.utils.ChatDataError
import com.kvadroks.chat.domain.utils.ResultWork
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import io.ktor.util.network.UnresolvedAddressException
import io.ktor.utils.io.ClosedByteChannelException
import java.net.ConnectException

internal suspend fun <D> handleResponse(
    request: suspend () -> HttpResponse,
    data: suspend (HttpResponse) -> D
): ResultWork<D, ChatDataError> {
    return try {
        val response = request()
        if (response.status.isSuccess()) {
            ResultWork.Success(data(response))
        } else {
            logError("Server returned error: ${response.status.value}")
            mapStatusError(response)
        }
    } catch (e: ClientRequestException) {
        logError("ClientRequestException: ${e.response.status.value}")
        mapStatusError(e.response)
    } catch (e: ClosedByteChannelException) {
        logError("ClosedByteChannelException", e)
        ResultWork.Error(ChatDataError.Network.SERVER_ERROR)
    } catch (e: ConnectException) {
        logError("ConnectException", e)
        ResultWork.Error(ChatDataError.Network.SERVER_ERROR)
    } catch (e: ServerResponseException) {
        logError("ServerResponseException", e)
        ResultWork.Error(ChatDataError.Network.SERVER_ERROR)
    } catch (e: HttpRequestTimeoutException) {
        logError("HttpRequestTimeoutException", e)
        ResultWork.Error(ChatDataError.Network.REQUEST_TIMEOUT)
    } catch (e: UnresolvedAddressException) {
        logError("UnresolvedAddressException", e)
        ResultWork.Error(ChatDataError.Network.NO_INTERNET)
    } catch (e: JsonConvertException) {
        logError("JsonConvertException", e)
        ResultWork.Error(ChatDataError.Network.UNKNOWN)
    } catch (e: Exception) {
        logError("General Exception in handleResponse", e)
        ResultWork.Error(ChatDataError.Network.UNKNOWN)
    }
}

private fun logError(message: String, throwable: Throwable? = null) {
    runCatching {
        if (throwable != null) {
            Log.e("TAG", message, throwable)
        } else {
            Log.e("TAG", message)
        }
    }
}

private suspend fun <D> mapStatusError(response: HttpResponse): ResultWork<D, ChatDataError> {
    return when (response.status.value) {
        400 -> parseBadRequest(response)
        401 -> ResultWork.Error(ChatDataError.Network.UNAUTHORIZED)
        403 -> ResultWork.Error(ChatDataError.Network.FORBIDDEN)
        404 -> ResultWork.Error(ChatDataError.Network.NOT_FOUND)
        409 -> ResultWork.Error(ChatDataError.Network.CONFLICT)
        429 -> {
            val retryAfter = response.headers[HttpHeaders.RetryAfter]?.toLongOrNull()
            ResultWork.Error(ChatDataError.RateLimited(retryAfter))
        }
        else -> ResultWork.Error(ChatDataError.Network.UNKNOWN)
    }
}

private suspend fun <D> parseBadRequest(response: HttpResponse): ResultWork<D, ChatDataError> {
    val errorMessage = runCatching {
        val dto = response.body<ErrorDto>()
        dto.message ?: dto.error ?: dto.detail
    }.getOrNull()
    return if (!errorMessage.isNullOrBlank()) {
        ResultWork.Error(ChatDataError.CustomErrorChat(errorMessage))
    } else {
        ResultWork.Error(ChatDataError.Network.BAD_REQUEST)
    }
}
