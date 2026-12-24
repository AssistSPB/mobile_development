package com.example.lunchtray.mycity.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lunchtray.R
import com.example.lunchtray.mycity.data.MyCityDataSource

/** Главный экран: лента категорий (Feed), автоматически подстраивающаяся под ширину окна. */
@Composable
fun MyCityHomeScreen(
    onCategoryClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 220.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(dimensionResource(R.dimen.mycity_padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.mycity_padding_medium)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.mycity_padding_medium))
    ) {
        items(items = MyCityDataSource.categories, key = { it.id }) { category ->
            CategoryCard(
                title = stringResource(category.titleRes),
                imageRes = category.imageRes,
                onClick = { onCategoryClicked(category.id) }
            )
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    @androidx.annotation.DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier) {
        Column {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.mycity_card_height))
                    .clip(MaterialTheme.shapes.medium)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.mycity_padding_small)))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = dimensionResource(R.dimen.mycity_padding_medium))
            )
        }
    }
}
