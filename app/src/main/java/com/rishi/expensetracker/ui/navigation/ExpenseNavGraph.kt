package com.rishi.expensetracker.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.rishi.expensetracker.R
import com.rishi.expensetracker.di.AppContainer
import com.rishi.expensetracker.ui.components.FloatingBottomNavBar
import com.rishi.expensetracker.ui.components.MainTab
import com.rishi.expensetracker.ui.screens.addedit.AddEditExpenseScreen
import com.rishi.expensetracker.ui.screens.addedit.AddEditViewModel
import com.rishi.expensetracker.ui.screens.home.HomeScreen
import com.rishi.expensetracker.ui.screens.home.HomeViewModel
import com.rishi.expensetracker.ui.screens.settings.SettingsScreen
import com.rishi.expensetracker.ui.screens.settings.SettingsViewModel
import com.rishi.expensetracker.ui.screens.stats.StatsScreen
import com.rishi.expensetracker.ui.screens.stats.StatsViewModel
import com.rishi.expensetracker.ui.theme.Dimens
import kotlinx.serialization.Serializable

@Serializable
data object MainTabsRoute

@Serializable
data object AddExpenseRoute

@Serializable
data class EditExpenseRoute(val expenseId: Long)

@Composable
fun ExpenseTrackerNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val transitionDuration = 280

    NavHost(
        navController = navController,
        startDestination = MainTabsRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            ) + fadeIn(tween(transitionDuration))
        },
        exitTransition = {
            fadeOut(tween(200))
        },
        popEnterTransition = {
            fadeIn(tween(240))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(transitionDuration))
        },
        modifier = modifier
    ) {
        composable<MainTabsRoute> {
            MainTabsShell(
                container = container,
                onNavigateToAddExpense = {
                    navController.navigate(AddExpenseRoute)
                },
                onNavigateToEditExpense = { expenseId ->
                    navController.navigate(EditExpenseRoute(expenseId))
                }
            )
        }

        composable<AddExpenseRoute> {
            val viewModel: AddEditViewModel = viewModel(
                factory = AddEditViewModel.provideFactory(
                    repository = container.expenseRepository,
                    editExpenseId = null
                )
            )
            AddEditExpenseScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<EditExpenseRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EditExpenseRoute>()
            val viewModel: AddEditViewModel = viewModel(
                factory = AddEditViewModel.provideFactory(
                    repository = container.expenseRepository,
                    editExpenseId = route.expenseId
                )
            )
            AddEditExpenseScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MainTabsShell(
    container: AppContainer,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToEditExpense: (Long) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val homeListState = rememberLazyListState()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.provideFactory(container.expenseRepository)
    )
    val statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.provideFactory(container.expenseRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.provideFactory(container.expenseRepository)
    )

    // Shrink Extended FAB to a circle while scrolling down on Home
    var previousFirstVisibleIndex by remember { mutableIntStateOf(0) }
    var previousScrollOffset by remember { mutableIntStateOf(0) }
    val isFabExpanded by remember(homeListState, selectedTab) {
        derivedStateOf {
            if (selectedTab != MainTab.HOME) {
                false
            } else if (homeListState.firstVisibleItemIndex == 0 && homeListState.firstVisibleItemScrollOffset < 60) {
                true
            } else {
                val scrollingUp = if (homeListState.firstVisibleItemIndex != previousFirstVisibleIndex) {
                    homeListState.firstVisibleItemIndex < previousFirstVisibleIndex
                } else {
                    homeListState.firstVisibleItemScrollOffset <= previousScrollOffset
                }
                previousFirstVisibleIndex = homeListState.firstVisibleItemIndex
                previousScrollOffset = homeListState.firstVisibleItemScrollOffset
                scrollingUp
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = stringResource(tab.titleRes)
                                )
                            },
                            label = { Text(stringResource(tab.titleRes)) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(bottom = if (useNavigationRail) 16.dp else 84.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                        },
                        label = "main_tab_transition"
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                viewModel = homeViewModel,
                                listState = homeListState,
                                snackbarHostState = snackbarHostState,
                                onAddExpenseClick = onNavigateToAddExpense,
                                onEditExpenseClick = onNavigateToEditExpense
                            )
                            MainTab.STATS -> StatsScreen(
                                viewModel = statsViewModel
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                viewModel = settingsViewModel,
                                notificationHelper = container.budgetNotificationHelper,
                                snackbarHostState = snackbarHostState
                            )
                        }
                    }

                    // Extended FAB (shrinks cleanly to a rounded circle while scrolling down)
                    if (selectedTab == MainTab.HOME) {
                        ExtendedFloatingActionButton(
                            onClick = onNavigateToAddExpense,
                            expanded = isFabExpanded,
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.home_add_expense_fab)
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(R.string.home_add_expense_fab),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .navigationBarsPadding()
                                .padding(
                                    end = Dimens.Space20,
                                    bottom = if (useNavigationRail) Dimens.Space24 else 92.dp
                                )
                                .testTag("add_expense_fab")
                        )
                    }

                    // Floating Rounded Bottom Navigation Bar (Compact / Medium screens)
                    if (!useNavigationRail) {
                        FloatingBottomNavBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
