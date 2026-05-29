package com.yagizhan.agricoop.data.api

import com.yagizhan.agricoop.data.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface AgriCoopApi {
    @GET("api/v1/health")
    suspend fun health(): HealthStatus

    @GET("api/v1/farmers")
    suspend fun getFarmers(@Query("limit") limit: Int = 100): List<Farmer>

    @GET("api/v1/villages")
    suspend fun getVillages(): List<Village>

    @GET("api/v1/prices")
    suspend fun getCropPrices(): List<Crop>

    @GET("api/v1/sensors/{farm_id}/readings")
    suspend fun getSensorReadings(
        @Path("farm_id") farmId: Int,
        @Query("limit") limit: Int = 24
    ): List<SensorReading>

    @GET("api/v1/alerts")
    suspend fun getAlerts(@Query("resolved") resolved: Boolean = false): List<Alert>

    @POST("api/v1/alerts/{id}/resolve")
    suspend fun resolveAlert(@Path("id") id: Int): Response<Unit>

    @GET("api/v1/stats/avg-soil-moisture-by-village")
    suspend fun getAvgSoilMoisture(@Query("hours") hours: Int = 24): List<VillageStat>

    @GET("api/v1/stats/yield-by-village")
    suspend fun getYieldByVillage(): List<VillageYieldStat>
}
