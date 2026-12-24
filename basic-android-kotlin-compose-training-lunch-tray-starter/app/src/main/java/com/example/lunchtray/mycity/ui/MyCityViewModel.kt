package com.example.lunchtray.mycity.ui

import androidx.lifecycle.ViewModel
import com.example.lunchtray.mycity.data.MyCityDataSource
import com.example.lunchtray.mycity.data.Place
import com.example.lunchtray.mycity.data.PlaceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Неизменяемое состояние экранов My City (однонаправленный поток данных, UDF). */
data class MyCityUiState(
    val currentCategory: PlaceCategory? = null,
    val currentPlace: Place? = null
)

/** Модель представления: хранит выбранную категорию и место, UI только наблюдает за состоянием. */
class MyCityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MyCityUiState())
    val uiState: StateFlow<MyCityUiState> = _uiState.asStateFlow()

    fun selectCategory(categoryId: String) {
        _uiState.update {
            it.copy(
                currentCategory = MyCityDataSource.categoryById(categoryId),
                currentPlace = null
            )
        }
    }

    fun selectPlace(placeId: String) {
        _uiState.update {
            it.copy(currentPlace = MyCityDataSource.placeById(placeId))
        }
    }

    fun clearPlace() {
        _uiState.update { it.copy(currentPlace = null) }
    }

    fun reset() {
        _uiState.value = MyCityUiState()
    }
}
