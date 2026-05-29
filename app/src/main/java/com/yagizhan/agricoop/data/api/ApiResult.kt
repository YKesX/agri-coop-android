package com.yagizhan.agricoop.data.api

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class NetworkError(val cause: Throwable) : ApiResult<Nothing>
    data class ServerError(val code: Int, val body: String?) : ApiResult<Nothing>
    data class ParseError(val cause: Throwable) : ApiResult<Nothing>
    data object NoBaseUrl : ApiResult<Nothing>
}
