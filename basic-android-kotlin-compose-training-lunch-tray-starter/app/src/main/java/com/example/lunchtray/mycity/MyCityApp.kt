package com.example.lunchtray.mycity

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.window.core.layout.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lunchtray.R
import com.example.lunchtray.mycity.data.MyCityDataSource
import com.example.lunchtray.mycity.ui.MyCityCategoryScreen
import com.example.lunchtray.mycity.ui.MyCityContentType
import com.example.lunchtray.mycity.ui.MyCityHomeScreen
import com.example.lunchtray.mycity.ui.MyCityNavigationDrawerContent
import com.example.lunchtray.mycity.ui.MyCityNavigationRailContent
import com.example.lunchtray.mycity.ui.MyCityNavigationType
import com.example.lunchtray.mycity.ui.MyCityBottomNavigationBar
import com.example.lunchtray.mycity.ui.MyCityPlaceDetailsScreen
import com.example.lunchtray.mycity.ui.MyCityViewModel

/** Маршруты приложения My City. */
sealed class MyCityRoute(val route: String) {
    data object Home : MyCityRoute("home")
    data object Category : MyCityRoute("category/{categoryId}") {
        fun routeFor(categoryId: String) = "category/$categoryId"
    }
    data object Place : MyCityRoute("place/{placeId}") {
        fun routeFor(placeId: String) = "place/$placeId"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCityAppBar(
    @StringRes titleRes: Int,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    onHomeClicked: () -> Unit,
    onOpenLunchTray: () -> Unit,
    showHomeAction: Boolean,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(titleRes),
                modifier = Modifier.clickable(onClick = onHomeClicked)
            )
        },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.mycity_back_button)
                    )
                }
            }
        },
        actions = {
            if (showHomeAction) {
                IconButton(onClick = onHomeClicked) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = stringResource(R.string.mycity_home_title)
                    )
                }
            }
            TextButton(onClick = onOpenLunchTray) {
                Text(stringResource(R.string.open_lunch_tray))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCityApp(
    onExit: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    viewModel: MyCityViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val uiState by viewModel.uiState.collectAsState()

    val (navigationType, contentType) = when {
        windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND
        ) -> MyCityNavigationType.PERMANENT_NAVIGATION_DRAWER to
            MyCityContentType.LIST_AND_DETAIL
        windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
        ) -> MyCityNavigationType.NAVIGATION_RAIL to MyCityContentType.LIST_ONLY
        else -> MyCityNavigationType.BOTTOM_NAVIGATION to MyCityContentType.LIST_ONLY
    }

    val titleRes: Int = when {
        currentRoute == null || currentRoute == MyCityRoute.Home.route ->
            R.string.mycity_home_title
        currentRoute.startsWith("category/") ->
            MyCityDataSource.categoryById(currentRoute.substringAfter("category/"))?.titleRes
                ?: R.string.mycity_home_title
        currentRoute.startsWith("place/") ->
            MyCityDataSource.placeById(currentRoute.substringAfter("place/"))?.nameRes
                ?: R.string.mycity_home_title
        else -> R.string.mycity_home_title
    }

    val selectedCategoryId: String? = when {
        currentRoute?.startsWith("category/") == true ->
            currentRoute.substringAfter("category/")
        currentRoute?.startsWith("place/") == true ->
            MyCityDataSource.placeById(currentRoute.substringAfter("place/"))?.categoryId
        else -> null
    }

    val navigateHome = {
        navController.popBackStack(MyCityRoute.Home.route, inclusive = false)
        viewModel.reset()
    }
    val navigateToCategory: (String) -> Unit = { categoryId ->
        viewModel.selectCategory(categoryId)
        val route = MyCityRoute.Category.routeFor(categoryId)
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(MyCityRoute.Home.route)
                launchSingleTop = true
            }
        }
    }

    MyCityAdaptiveScaffold(
        navigationType = navigationType,
        selectedCategoryId = selectedCategoryId,
        onHomeClicked = navigateHome,
        onCategoryClicked = navigateToCategory,
        topBar = {
            MyCityAppBar(
                titleRes = titleRes,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },
                onHomeClicked = navigateHome,
                onOpenLunchTray = onExit,
                showHomeAction = currentRoute != MyCityRoute.Home.route &&
                    navigationType == MyCityNavigationType.BOTTOM_NAVIGATION
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = MyCityRoute.Home.route,
                modifier = Modifier
                    .widthIn(max = dimensionResource(R.dimen.mycity_content_max_width))
                    .fillMaxSize()
            ) {
                composable(route = MyCityRoute.Home.route) {
                    MyCityHomeScreen(
                        onCategoryClicked = navigateToCategory,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.mycity_padding_small)
                        )
                    )
                }
                composable(route = MyCityRoute.Category.route) { backStackEntry ->
                    val categoryId = backStackEntry.arguments?.getString("categoryId")
                        ?: MyCityDataSource.categories.first().id
                    MyCityCategoryScreen(
                        categoryId = categoryId,
                        selectedPlace = uiState.currentPlace,
                        isListAndDetail = contentType == MyCityContentType.LIST_AND_DETAIL,
                        onPlaceClicked = { place ->
                            viewModel.selectPlace(place.id)
                            if (contentType == MyCityContentType.LIST_ONLY) {
                                navController.navigate(MyCityRoute.Place.routeFor(place.id))
                            }
                        }
                    )
                }
                composable(route = MyCityRoute.Place.route) { backStackEntry ->
                    val placeId = backStackEntry.arguments?.getString("placeId")
                    val place = MyCityDataSource.placeById(placeId.orEmpty())
                    if (place != null) {
                        MyCityPlaceDetailsScreen(
                            place = place,
                            onBackPressed = { navController.navigateUp() }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyCityAdaptiveScaffold(
    navigationType: MyCityNavigationType,
    selectedCategoryId: String?,
    onHomeClicked: () -> Unit,
    onCategoryClicked: (String) -> Unit,
    topBar: @Composable () -> Unit,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    when (navigationType) {
        MyCityNavigationType.BOTTOM_NAVIGATION -> {
            Scaffold(
                topBar = topBar,
                bottomBar = {
                    MyCityBottomNavigationBar(
                        selectedCategoryId = selectedCategoryId,
                        onCategoryClicked = onCategoryClicked
                    )
                },
                content = content
            )
        }
        MyCityNavigationType.NAVIGATION_RAIL -> {
            Row(modifier = Modifier.fillMaxSize()) {
                MyCityNavigationRailContent(
                    selectedCategoryId = selectedCategoryId,
                    onHomeClicked = onHomeClicked,
                    onCategoryClicked = onCategoryClicked
                )
                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    topBar = topBar,
                    content = content
                )
            }
        }
        MyCityNavigationType.PERMANENT_NAVIGATION_DRAWER -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(dimensionResource(R.dimen.mycity_drawer_width))
                    ) {
                        MyCityNavigationDrawerContent(
                            selectedCategoryId = selectedCategoryId,
                            onHomeClicked = onHomeClicked,
                            onCategoryClicked = onCategoryClicked
                        )
                    }
                }
            ) {
                Scaffold(topBar = topBar, content = content)
            }
        }
    }
}
