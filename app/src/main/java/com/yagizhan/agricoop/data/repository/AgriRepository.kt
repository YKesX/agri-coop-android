package com.yagizhan.agricoop.data.repository

import com.yagizhan.agricoop.data.api.AgriCoopApi
import com.yagizhan.agricoop.data.api.ApiResult
import com.yagizhan.agricoop.data.api.models.*
import com.yagizhan.agricoop.util.Logger
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class AgriRepository(private val api: AgriCoopApi) {

    private suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(call())
        } catch (e: IOException) {
            Logger.w("Network error during API call", e)
            ApiResult.NetworkError(e)
        } catch (e: HttpException) {
            val code = e.code()
            val body = e.response()?.errorBody()?.string()
            Logger.w("Server error $code: $body", e)
            ApiResult.ServerError(code, body)
        } catch (e: SerializationException) {
            Logger.w("JSON parsing error during API call", e)
            ApiResult.ParseError(e)
        } catch (e: IllegalStateException) {
            Logger.w("State error during API call", e)
            if (e.message?.contains("Backend URL") == true) {
                ApiResult.NoBaseUrl
            } else {
                ApiResult.NetworkError(e)
            }
        } catch (e: Exception) {
            Logger.w("Unknown error during API call", e)
            ApiResult.NetworkError(e)
        }
    }

    suspend fun testConnectionWithApi(testApi: AgriCoopApi): ApiResult<HealthStatus> {
        return try {
            ApiResult.Success(testApi.health())
        } catch (e: IOException) {
            ApiResult.NetworkError(e)
        } catch (e: HttpException) {
            ApiResult.ServerError(e.code(), e.response()?.errorBody()?.string())
        } catch (e: SerializationException) {
            ApiResult.ParseError(e)
        } catch (e: Exception) {
            ApiResult.NetworkError(e)
        }
    }

    suspend fun getFarmers(limit: Int = 100): ApiResult<List<Farmer>> = safeApiCall {
        api.getFarmers(limit)
    }

    suspend fun getVillages(): ApiResult<List<Village>> = safeApiCall {
        api.getVillages()
    }

    suspend fun getCropPrices(): ApiResult<List<Crop>> = safeApiCall {
        api.getCropPrices()
    }

    suspend fun getSensorReadings(farmId: Int, limit: Int = 24): ApiResult<List<SensorReading>> = safeApiCall {
        api.getSensorReadings(farmId, limit)
    }

    suspend fun getAlerts(resolved: Boolean = false): ApiResult<List<Alert>> = safeApiCall {
        api.getAlerts(resolved)
    }

    suspend fun resolveAlert(id: Int): ApiResult<Unit> = safeApiCall {
        val response = api.resolveAlert(id)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun getAvgSoilMoisture(hours: Int = 24): ApiResult<List<VillageStat>> = safeApiCall {
        api.getAvgSoilMoisture(hours)
    }

    suspend fun getYieldByVillage(): ApiResult<List<VillageYieldStat>> = safeApiCall {
        api.getYieldByVillage()
    }
}
