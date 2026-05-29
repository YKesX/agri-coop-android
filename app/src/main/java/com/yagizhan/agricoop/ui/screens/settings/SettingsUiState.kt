package com.yagizhan.agricoop.ui.screens.settings

data class SettingsUiState(
    val backendUrl: String = "",
    val themeMode: String = "system",
    val urlError: String? = null,
    val isTestingConnection: Boolean = false,
    val isSaving: Boolean = false
)
