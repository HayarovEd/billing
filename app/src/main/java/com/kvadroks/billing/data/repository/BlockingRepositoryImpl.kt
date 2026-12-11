package com.kvadroks.billing.data.repository

import com.kvadroks.billing.data.handler.handleResponse
import com.kvadroks.billing.data.mapper.toBlocking
import com.kvadroks.billing.data.remote.BlockingDto
import com.kvadroks.billing.data.remote.SuccessValueDto
import com.kvadroks.billing.data.remote.requests.BlockingRequest
import com.kvadroks.billing.domain.model.BlockVgroup
import com.kvadroks.billing.domain.repository.BlockingRepository
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import com.kvadroks.billing.domain.utils.toBillingFormat
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class BlockingRepositoryImpl(
    private val client: HttpClient,
): BlockingRepository {

    override suspend fun insertBlocking(
        token: String,
        vgId: Long,
        agrmId: Long,
        changeTime: LocalDate,
        blkReq: Int,
    ): ResultWork<Long, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.post ("block/rasp") {
                        bearerAuth(token)
                        contentType(ContentType.Application.Json)
                        setBody(
                            BlockingRequest(
                                agrmId = agrmId,
                                blkReq = blkReq,
                                changeTime = "${changeTime.toBillingFormat()} 00:00:00",
                                vgId = vgId
                            )
                        )
                    }
                },
                data = {
                    it.body<SuccessValueDto>().recordNumber
                }
            )
        }
    }

    override suspend fun getBlocking(
        token: String,
        vgId: Long,
        dateFrom: LocalDate,
        dateTo: LocalDate,
    ): ResultWork<List<BlockVgroup>, DataError> {
        return withContext(Dispatchers.IO) {
            handleResponse(
                request = {
                    client.get ("block/rasp") {
                        bearerAuth(token)
                        contentType(ContentType.Application.Json)
                        parameter("vgid", vgId)
                        parameter("date_from", dateFrom.toBillingFormat())
                        parameter("date_to", dateTo.toBillingFormat())
                    }
                },
                data = {
                    it.body<List<BlockingDto>>().map { it.toBlocking() }
                }
            )
        }
    }
}