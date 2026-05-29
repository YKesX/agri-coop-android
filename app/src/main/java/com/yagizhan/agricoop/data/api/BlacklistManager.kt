package com.yagizhan.agricoop.data.api

import android.content.Context
import com.yagizhan.agricoop.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object BlacklistManager {
    private const val BLOCKLIST_URL = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/hosts/ultimate.txt"
    private const val FILENAME = "ultimate_blocklist.txt"
    
    private val blockedDomains = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var isLoaded = false

    fun init(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) {
        scope.launch {
            val file = File(context.filesDir, FILENAME)
            if (file.exists()) {
                loadFromFile(file)
            }
            // Trigger background update/download to pull the latest file
            downloadBlocklist(context, file)
        }
    }

    fun isBlocked(host: String): Boolean {
        if (!isLoaded) return false
        val cleanHost = host.lowercase().trim()
        
        // Match exact domain
        if (blockedDomains.contains(cleanHost)) return true
        
        // Traverse subdomains recursively (e.g. ad.example.com -> check example.com)
        var parts = cleanHost.split(".")
        while (parts.size > 1) {
            parts = parts.drop(1)
            val parentDomain = parts.joinToString(".")
            if (blockedDomains.contains(parentDomain)) {
                return true
            }
        }
        return false
    }

    private fun loadFromFile(file: File) {
        try {
            Logger.d("Loading blocklist from local cache...")
            file.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val clean = line.trim()
                    if (clean.isNotEmpty() && !clean.startsWith("#")) {
                        // Support hosts mapping format: "0.0.0.0 domain.com" or "127.0.0.1 domain.com" or just "domain.com"
                        val tokens = clean.split(Regex("\\s+"))
                        val domain = if (tokens.size > 1) tokens[1] else tokens[0]
                        if (domain != "0.0.0.0" && domain != "127.0.0.1" && domain.isNotBlank()) {
                            blockedDomains.add(domain.lowercase().trim())
                        }
                    }
                }
            }
            isLoaded = true
            Logger.d("Blocklist loaded successfully. Total domains: ${blockedDomains.size}")
        } catch (e: Exception) {
            Logger.e("Failed to load blocklist from file", e)
        }
    }

    private fun downloadBlocklist(context: Context, file: File) {
        val client = OkHttpClient.Builder().build()
        val request = Request.Builder().url(BLOCKLIST_URL).build()
        try {
            Logger.d("Downloading blocklist asynchronously from GitHub...")
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body
                    if (body != null) {
                        file.outputStream().use { out ->
                            body.byteStream().copyTo(out)
                        }
                        Logger.d("Blocklist downloaded and cached locally.")
                        loadFromFile(file)
                    }
                } else {
                    Logger.e("Failed to download blocklist: server returned ${response.code}")
                }
            }
        } catch (e: Exception) {
            Logger.e("Failed to download blocklist from network", e)
        }
    }
}
