package com.example.lunchtray.mycity.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.lunchtray.mycity.data.Place

/** Отдельный экран подробностей для компактных и средних размеров окна. */
@Composable
fun MyCityPlaceDetailsScreen(
    place: Place,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackPressed)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        PlaceDetailsContent(place = place)
    }
}
