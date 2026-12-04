package com.example.lab6_2

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ArtSpaceViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ArtSpaceUiState())
    val uiState = _uiState.asStateFlow()

    private val imagesCount = 3

    fun nextImage() {
        _uiState.update { currentState ->
            currentState.copy(
                currentImage = (currentState.currentImage + 1) % imagesCount
            )
        }
    }

    fun previousImage() {
        _uiState.update { currentState ->
            currentState.copy(
                currentImage = (currentState.currentImage - 1 + imagesCount) % imagesCount
            )
        }
    }
}