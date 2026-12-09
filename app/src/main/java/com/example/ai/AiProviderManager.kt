package com.example.ai

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AiProviderManager(
    val localEngine: StudioLocalAiEngine = StudioLocalAiEngine(),
    val geminiProvider: GeminiAiProvider = GeminiAiProvider(localEngine)
) {
    val availableProviders: List<AiProvider> = listOf(
        localEngine,
        geminiProvider
    )

    private val _currentProvider = MutableStateFlow<AiProvider>(localEngine)
    val currentProvider: StateFlow<AiProvider> = _currentProvider.asStateFlow()

    fun selectProvider(providerId: String) {
        val found = availableProviders.firstOrNull { it.id == providerId }
        if (found != null) {
            _currentProvider.value = found
        }
    }
}
