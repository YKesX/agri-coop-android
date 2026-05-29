package com.yagizhan.agricoop

import android.app.Application
import com.yagizhan.agricoop.data.api.BlacklistManager
import com.yagizhan.agricoop.di.ServiceLocator

class AgriCoopApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        BlacklistManager.init(this)
    }
}
