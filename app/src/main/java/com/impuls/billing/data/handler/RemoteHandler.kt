package com.impuls.billing.data.handler

import com.impuls.billing.data.remote.ErrorDto
import com.impuls.billing.domain.utils.DataError
import com.impuls.billing.domain.utils.ResultWork
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import io.ktor.util.network.UnresolvedAddressException
import io.ktor.utils.io.ClosedByteChannelException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

suspend fun <D> handleResponse(
    request: suspend () -> HttpResponse,
    data: suspend (HttpResponse) -> D
): ResultWork<D, DataError> {
    return try {
        val response = request()
        val txt = response.bodyAsText()
        if (response.status.isSuccess()) {
            println(txt)
            ResultWork.Success(data(response))
        } else {
            println(txt)
            response.toErrorResult()
        }
    } catch (e: ClientRequestException) {
        // Страховка на случай expectSuccess=true где-то в цепочке
        e.response.toErrorResult()
    } catch (e: ServerResponseException) {
        ResultWork.Error(DataError.Network.SERVER_ERROR)
    } catch (e: HttpRequestTimeoutException) {
        ResultWork.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (e: SocketTimeoutException) {
        ResultWork.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (e: ConnectException) {
        ResultWork.Error(DataError.Network.NO_INTERNET)
    } catch (e: UnknownHostException) {
        ResultWork.Error(DataError.Network.NO_INTERNET)
    } catch (e: NoRouteToHostException) {
        ResultWork.Error(DataError.Network.NO_INTERNET)
    } catch (e: UnresolvedAddressException) {
        ResultWork.Error(DataError.Network.NO_INTERNET)
    } catch (e: ClosedByteChannelException) {
        ResultWork.Error(DataError.Network.SERVER_ERROR)
    } catch (e: SSLException) {
        ResultWork.Error(DataError.Network.SERVER_ERROR)
    } catch (e: JsonConvertException) {
        ResultWork.Error(DataError.SerializationError.FORMAT_ERROR)
    } catch (e: Exception) {
        ResultWork.Error(DataError.Network.UNKNOWN)
    }
}

private suspend fun <D> HttpResponse.toErrorResult(): ResultWork<D, DataError> {
    return when (status.value) {
        400 -> parseBadRequest()
        401, 403 -> ResultWork.Error(DataError.Network.UNAUTHORIZED)
        404 -> ResultWork.Error(DataError.Network.UNKNOWN) // при желании добавьте NOT_FOUND в enum
        408 -> ResultWork.Error(DataError.Network.REQUEST_TIMEOUT)
        429 -> ResultWork.Error(DataError.Network.UNKNOWN) // при желании добавьте TOO_MANY_REQUESTS
        in 500..599 -> ResultWork.Error(DataError.Network.SERVER_ERROR)
        else -> ResultWork.Error(DataError.Network.UNKNOWN)
    }
}

private suspend fun <D> HttpResponse.parseBadRequest(): ResultWork<D, DataError> {
    val message = runCatching {
        body<ErrorDto>().let { it.message ?: it.error ?: it.detail }
    }.getOrNull()

    return when {
        message.isNullOrBlank() -> ResultWork.Error(DataError.Network.BAD_REQUEST)
        message.isAuthError() -> ResultWork.Error(DataError.Network.UNAUTHORIZED)
        else -> ResultWork.Error(DataError.CustomError(message))
    }
}

private fun String.isAuthError(): Boolean {
    val lower = lowercase()
    return lower == "error_auth" ||
            lower.contains("error_auth") ||
            lower.contains("unauthorized") ||
            lower.contains("авториз")
}
