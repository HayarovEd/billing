package com.kvadroks.billing.data.handler


import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

suspend fun <D> handleWrite(data: suspend () -> D): ResultWork<D, DataError.DataStore> {
    return try {
        ResultWork.Success(data())

    }  catch (e: Exception) {
        Log.e("DataStoreHandler", "Failed to write data", e)
        ResultWork.Error(DataError.DataStore.ERROR_WRITE_DATA)
    }
}

fun <D> handleReadFlow(data: () -> Flow <D>): Flow<ResultWork<D, DataError.DataStore>> {
    return flow<ResultWork<D, DataError.DataStore>> {
        data.invoke().collect { collector ->
            emit(
                ResultWork.Success(collector)
            )
        }
    }.catch {
        emit(
            ResultWork.Error(DataError.DataStore.ERROR_READ_DATA)
        )
    }
}

suspend fun <D> handleRead(data: suspend () -> D): ResultWork<D, DataError.DataStore> {
    return try {
        ResultWork.Success(data())

    }  catch (e: Exception) {
        Log.e("DataStoreHandler", "Failed to read data", e)
        ResultWork.Error(DataError.DataStore.ERROR_READ_DATA)
    }
}