package com.yagizhan.agricoop.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yagizhan.agricoop.data.api.ApiClientHolder
import com.yagizhan.agricoop.data.api.ApiResult
import com.yagizhan.agricoop.data.prefs.SettingsStore
import com.yagizhan.agricoop.data.repository.AgriRepository
import com.yagizhan.agricoop.util.Logger
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URI

class SettingsViewModel(
    private val repository: AgriRepository,
    private val settingsStore: SettingsStore,
    private val apiClientHolder: ApiClientHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        // Collect current preferences on start
        viewModelScope.launch {
            combine(settingsStore.backendUrlFlow, settingsStore.themeModeFlow) { url, theme ->
                url to theme
            }.collect { (url, theme) ->
                _uiState.update { it.copy(backendUrl = url, themeMode = theme) }
            }
        }
    }

    fun onUrlChanged(url: String) {
        _uiState.update { it.copy(backendUrl = url, urlError = null) }
    }

    fun testConnection(onResult: (Boolean, String) -> Unit) {
        val rawUrl = _uiState.value.backendUrl.trim()
        if (rawUrl.isBlank()) {
            _uiState.update { it.copy(urlError = "URL cannot be empty") }
            onResult(false, "URL cannot be empty")
            return
        }

        val testUrl = if (!rawUrl.endsWith("/")) "$rawUrl/" else rawUrl
        if (!isValidUri(testUrl)) {
            _uiState.update { it.copy(urlError = "Invalid URL format. Must include http:// or https://") }
            onResult(false, "Invalid URL format")
            return
        }

        _uiState.update { it.copy(isTestingConnection = true) }
        viewModelScope.launch {
            try {
                val testApi = apiClientHolder.buildTestApi(testUrl)
                when (val result = repository.testConnectionWithApi(testApi)) {
                    is ApiResult.Success -> {
                        onResult(true, "Connected successfully!")
                    }
                    is ApiResult.ServerError -> {
                        onResult(false, "Failed: Server returned code ${result.code}")
                    }
                    is ApiResult.NetworkError -> {
                        onResult(false, "Failed: Cannot reach host. Check network/URL.")
                    }
                    else -> {
                        onResult(false, "Failed: Unknown error occurred")
                    }
                }
            } catch (e: Exception) {
                Logger.e("Exception during connection test", e)
                onResult(false, "Failed: ${e.localizedMessage ?: "Unknown error"}")
            } finally {
                _uiState.update { it.copy(isTestingConnection = false) }
            }
        }
    }

    fun saveSettings(onSuccess: () -> Unit) {
        val rawUrl = _uiState.value.backendUrl.trim()
        if (rawUrl.isBlank()) {
            _uiState.update { it.copy(urlError = "URL cannot be empty") }
            return
        }

        val formattedUrl = if (!rawUrl.endsWith("/")) "$rawUrl/" else rawUrl
        if (!isValidUri(formattedUrl)) {
            _uiState.update { it.copy(urlError = "Invalid URL format. Must include http:// or https://") }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            settingsStore.saveBackendUrl(formattedUrl)
            _uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }

    fun onThemeModeChanged(mode: String) {
        viewModelScope.launch {
            settingsStore.saveThemeMode(mode)
        }
    }

    private fun isValidUri(url: String): Boolean {
        return try {
            val uri = URI(url)
            uri.scheme != null && (uri.scheme == "http" || uri.scheme == "https")
        } catch (e: Exception) {
            false
        }
    }
}
