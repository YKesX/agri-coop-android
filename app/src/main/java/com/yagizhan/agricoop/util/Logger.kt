package com.yagizhan.agricoop.util

import android.util.Log
import com.yagizhan.agricoop.BuildConfig

object Logger {
    private const val TAG = "AgriCoop"
    private val isDebug = BuildConfig.DEBUG

    fun d(message: String) {
        if (isDebug) Log.d(TAG, message)
    }

    fun i(message: String) {
        if (isDebug) Log.i(TAG, message)
    }

    fun w(message: String, throwable: Throwable? = null) {
        if (isDebug) Log.w(TAG, message, throwable)
    }

    fun e(message: String, throwable: Throwable? = null) {
        Log.e(TAG, message, throwable)
    }
}
