package com.example.dessertclicker

data class DessertClickerUiState(
    val revenue: Int = 0,
    val dessertsSold: Int = 0,
    val currentDessertPrice: Int = 5,
    val currentDessertImageId: Int = R.drawable.cupcake
)