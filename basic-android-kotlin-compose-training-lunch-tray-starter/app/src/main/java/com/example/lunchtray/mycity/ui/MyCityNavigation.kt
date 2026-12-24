package com.example.lunchtray.mycity.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.lunchtray.R

/** Тип элемента навигации в зависимости от класса размера окна (табл. 7.3). */
enum class MyCityNavigationType {
    BOTTOM_NAVIGATION,
    NAVIGATION_RAIL,
    PERMANENT_NAVIGATION_DRAWER
}

/** Вариант расположения контента: только список или список + подробности. */
enum class MyCityContentType {
    LIST_ONLY,
    LIST_AND_DETAIL
}

data class MyCityNavItem(
    val categoryId: String,
    val titleRes: Int,
    val icon: ImageVector
)

val myCityNavItems: List<MyCityNavItem> = listOf(
    MyCityNavItem("restaurants", R.string.mycity_category_restaurants, Icons.Filled.Restaurant),
    MyCityNavItem("parks", R.string.mycity_category_parks, Icons.Filled.Park),
    MyCityNavItem("cafes", R.string.mycity_category_cafes, Icons.Filled.LocalCafe),
    MyCityNavItem("cinemas", R.string.mycity_category_cinemas, Icons.Filled.Movie),
    MyCityNavItem("malls", R.string.mycity_category_malls, Icons.Filled.ShoppingBag)
)

@Composable
fun MyCityBottomNavigationBar(
    selectedCategoryId: String?,
    onCategoryClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        myCityNavItems.forEach { item ->
            NavigationBarItem(
                selected = selectedCategoryId == item.categoryId,
                onClick = { onCategoryClicked(item.categoryId) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.titleRes)) }
            )
        }
    }
}

@Composable
fun MyCityNavigationRailContent(
    selectedCategoryId: String?,
    onHomeClicked: () -> Unit,
    onCategoryClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(modifier = modifier) {
        NavigationRailItem(
            selected = selectedCategoryId == null,
            onClick = onHomeClicked,
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.mycity_home_title)) }
        )
        myCityNavItems.forEach { item ->
            NavigationRailItem(
                selected = selectedCategoryId == item.categoryId,
                onClick = { onCategoryClicked(item.categoryId) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.titleRes)) }
            )
        }
    }
}

@Composable
fun MyCityNavigationDrawerContent(
    selectedCategoryId: String?,
    onHomeClicked: () -> Unit,
    onCategoryClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.mycity_padding_medium))
    ) {
        Text(
            text = stringResource(R.string.mycity_app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.mycity_padding_large))
        )
        DrawerButton(
            title = stringResource(R.string.mycity_home_title),
            icon = Icons.Filled.Home,
            selected = selectedCategoryId == null,
            onClick = onHomeClicked
        )
        myCityNavItems.forEach { item ->
            DrawerButton(
                title = stringResource(item.titleRes),
                icon = item.icon,
                selected = selectedCategoryId == item.categoryId,
                onClick = { onCategoryClicked(item.categoryId) }
            )
        }
    }
}

@Composable
private fun DrawerButton(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.NavigationDrawerItem(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        label = {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    )
}
