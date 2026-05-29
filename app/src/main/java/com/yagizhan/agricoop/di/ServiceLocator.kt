package com.yagizhan.agricoop.di

import android.content.Context
import com.yagizhan.agricoop.data.api.AgriCoopApi
import com.yagizhan.agricoop.data.api.ApiClientHolder
import com.yagizhan.agricoop.data.api.models.*
import com.yagizhan.agricoop.data.prefs.SettingsStore
import com.yagizhan.agricoop.data.repository.AgriRepository
import retrofit2.Response

object ServiceLocator {
    private var appContext: Context? = null

    val settingsStore: SettingsStore by lazy {
        SettingsStore(appContext ?: throw IllegalStateException("ServiceLocator not initialized"))
    }

    val apiClientHolder: ApiClientHolder by lazy {
        ApiClientHolder(settingsStore)
    }

    // Dynamic delegate of AgriCoopApi that matches the constructor contract of AgriRepository
    private val delegatingApi = object : AgriCoopApi {
        override suspend fun health(): HealthStatus = apiClientHolder.api().health()
        
        override suspend fun getFarmers(limit: Int): List<Farmer> = 
            apiClientHolder.api().getFarmers(limit)
        
        override suspend fun getVillages(): List<Village> = 
            apiClientHolder.api().getVillages()
        
        override suspend fun getCropPrices(): List<Crop> = 
            apiClientHolder.api().getCropPrices()
        
        override suspend fun getSensorReadings(farmId: Int, limit: Int): List<SensorReading> = 
            apiClientHolder.api().getSensorReadings(farmId, limit)
        
        override suspend fun getAlerts(resolved: Boolean): List<Alert> = 
            apiClientHolder.api().getAlerts(resolved)
        
        override suspend fun resolveAlert(id: Int): Response<Unit> = 
            apiClientHolder.api().resolveAlert(id)
        
        override suspend fun getAvgSoilMoisture(hours: Int): List<VillageStat> = 
            apiClientHolder.api().getAvgSoilMoisture(hours)

        override suspend fun getYieldByVillage(): List<VillageYieldStat> = 
            apiClientHolder.api().getYieldByVillage()
    }

    val repository: AgriRepository by lazy {
        AgriRepository(delegatingApi)
    }

    fun init(context: Context) {
        appContext = context.applicationContext
        // Eagerly initialize holder so it starts collecting DataStore settings immediately
        apiClientHolder
    }
}
