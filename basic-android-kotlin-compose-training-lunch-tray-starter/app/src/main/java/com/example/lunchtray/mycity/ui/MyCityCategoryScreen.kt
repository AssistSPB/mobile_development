package com.example.lunchtray.mycity.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.lunchtray.R
import com.example.lunchtray.mycity.data.MyCityDataSource
import com.example.lunchtray.mycity.data.Place

/**
 * Экран категории: на компактных и средних экранах — только список,
 * на расширенных — канонический макет List-Detail (список + панель подробностей).
 */
@Composable
fun MyCityCategoryScreen(
    categoryId: String,
    selectedPlace: Place?,
    isListAndDetail: Boolean,
    onPlaceClicked: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    val places = MyCityDataSource.placesForCategory(categoryId)
    val padding = dimensionResource(R.dimen.mycity_padding_medium)
    val small = dimensionResource(R.dimen.mycity_padding_small)

    if (isListAndDetail) {
        Row(modifier = modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(padding),
                verticalArrangement = Arrangement.spacedBy(small)
            ) {
                items(items = places, key = { it.id }) { place ->
                    PlaceCard(place = place, onClick = { onPlaceClicked(place) })
                }
            }
            VerticalDivider()
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                if (selectedPlace != null && selectedPlace.categoryId == categoryId) {
                    PlaceDetailsContent(place = selectedPlace)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.mycity_choose_place),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(padding),
            verticalArrangement = Arrangement.spacedBy(small)
        ) {
            items(items = places, key = { it.id }) { place ->
                PlaceCard(place = place, onClick = { onPlaceClicked(place) })
            }
            item { Spacer(modifier = Modifier.height(padding)) }
        }
    }
}
