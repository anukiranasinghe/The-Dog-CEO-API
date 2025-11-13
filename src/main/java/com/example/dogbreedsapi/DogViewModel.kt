package com.example.dogbreedsapi


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

class DogViewModel : ViewModel() {

    private val localList = listOf("dog1", "dog2", "dog3", "dog4", "dog5")

    private val _uiState = mutableStateOf(DogUiState(isLoading = true))
    val uiState: State<DogUiState> = _uiState

    init {
        loadImages()
    }

    private fun setState(update: DogUiState.() -> DogUiState) {
        _uiState.value = _uiState.value.update()
    }

    private fun loadImages() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            // Try online first; if any error, fallback to local
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getRandomDogs()
                }
                if (response.status == "success" && response.message.isNotEmpty()) {
                    // Use remote URLs
                    setState { copy(images = response.message, isLoading = false) }
                } else {
                    // Fallback
                    setState { copy(images = localList, isLoading = false) }
                }
            } catch (e: Exception) {
                // Fallback to local drawables
                setState { copy(images = localList, isLoading = false, error = "Offline - showing local images") }
            }
        }
    }
}
