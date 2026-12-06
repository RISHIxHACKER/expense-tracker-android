package com.rishi.expensetracker.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rishi.expensetracker.R
import com.rishi.expensetracker.domain.model.BudgetStatus
import com.rishi.expensetracker.domain.model.BudgetSummary
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.domain.model.ExpenseItem
import com.rishi.expensetracker.ui.components.CategoryCircleIcon
import com.rishi.expensetracker.ui.components.EmptyStateView
import com.rishi.expensetracker.ui.components.pressScale
import com.rishi.expensetracker.ui.theme.Dimens
import com.rishi.expensetracker.ui.theme.LocalExtendedColors
import com.rishi.expensetracker.util.DateUtils
import com.rishi.expensetracker.util.MoneyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToLong

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    onAddExpenseClick: () -> Unit,
    onEditExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showCategoryFilterSheet by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }

    val deletedMessage = stringResource(R.string.home_deleted_snackbar)
    val undoLabel = stringResource(R.string.home_undo_action)
    val todayLabel = stringResource(R.string.day_today)
    val yesterdayLabel = stringResource(R.string.day_yesterday)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = Dimens.ScreenPadding,
                end = Dimens.ScreenPadding,
                top = Dimens.Space12,
                bottom = Dimens.BottomBarClearance + 56.dp
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding()
                .testTag("home_expense_list")
        ) {
            item(key = "home_top_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.Space4),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = DateUtils.formatMonthYear(DateUtils.currentYearMonth()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "home_budget_hero") {
                MonthlyBudgetHeroCard(
                    summary = uiState.budgetSummary,
                    currencySymbol = uiState.currencySymbol
                )
            }

            item(key = "home_search_bar") {
                SearchInputField(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange
                )
            }

            item(key = "home_filter_chips") {
                QuickFilterRow(
                    selectedPreset = uiState.selectedPreset,
                    selectedCategory = uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId },
                    customStartEpochDay = uiState.customStartEpochDay,
                    customEndEpochDay = uiState.customEndEpochDay,
                    hasActiveFilters = uiState.hasActiveFilters,
                    onSelectPreset = viewModel::onSelectPreset,
                    onOpenCategorySheet = { showCategoryFilterSheet = true },
                    onOpenDateRange = { showDateRangePicker = true },
                    onClearFilters = viewModel::clearAllFilters
                )
            }

            if (!uiState.isLoading && uiState.groupedExpenses.isEmpty()) {
                item(key = "home_empty_state") {
                    if (uiState.hasActiveFilters) {
                        EmptyStateView(
                            title = stringResource(R.string.home_empty_filtered_title),
                            subtitle = stringResource(R.string.home_empty_filtered_subtitle),
                            showIllustration = false,
                            fallbackIcon = Icons.Rounded.Search,
                            actionLabel = stringResource(R.string.home_clear_filters),
                            actionTestTag = "home_clear_filters_empty_btn",
                            onActionClick = viewModel::clearAllFilters
                        )
                    } else {
                        EmptyStateView(
                            title = stringResource(R.string.home_empty_title),
                            subtitle = stringResource(R.string.home_empty_subtitle),
                            showIllustration = true,
                            actionLabel = stringResource(R.string.home_add_first_expense),
                            actionTestTag = "home_add_first_expense_btn",
                            onActionClick = onAddExpenseClick
                        )
                    }
                }
            } else {
                uiState.groupedExpenses.forEach { group ->
                    stickyHeader(key = "day_header_${group.dateEpochDay}") {
                        DayGroupStickyHeader(
                            title = DateUtils.formatDayHeader(
                                epochDay = group.dateEpochDay,
                                todayLabel = todayLabel,
                                yesterdayLabel = yesterdayLabel
                            ),
                            totalFormatted = MoneyFormatter.formatPaise(
                                group.dayTotalPaise,
                                uiState.currencySymbol
                            )
                        )
                    }

                    itemsIndexed(
                        items = group.items,
                        key = { _, item -> "expense_${item.id}" }
                    ) { index, expense ->
                        StaggeredEntranceItem(index = index) {
                            SwipeableExpenseRow(
                                item = expense,
                                currencySymbol = uiState.currencySymbol,
                                onClick = { onEditExpenseClick(expense.id) },
                                onDelete = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.deleteExpense(expense)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = deletedMessage,
                                            actionLabel = undoLabel,
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoDeleteExpense()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategoryFilterSheet) {
        CategoryFilterBottomSheet(
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            onSelectCategory = { catId ->
                viewModel.onSelectCategoryFilter(catId)
                showCategoryFilterSheet = false
            },
            onDismiss = { showCategoryFilterSheet = false }
        )
    }

    if (showDateRangePicker) {
        DateRangePickerModal(
            initialStartEpochDay = uiState.customStartEpochDay,
            initialEndEpochDay = uiState.customEndEpochDay,
            onConfirm = { startDay, endDay ->
                viewModel.onSelectCustomDateRange(startDay, endDay)
                showDateRangePicker = false
            },
            onDismiss = { showDateRangePicker = false }
        )
    }
}

@Composable
private fun MonthlyBudgetHeroCard(
    summary: BudgetSummary,
    currencySymbol: String
) {
    val extended = LocalExtendedColors.current

    // Smooth count-up animation for monthly total
    val animatedSpent = remember { Animatable(0f) }
    LaunchedEffect(summary.spentPaise) {
        animatedSpent.animateTo(
            targetValue = summary.spentPaise.toFloat(),
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val animatedProgress by animateFloatAsState(
        targetValue = summary.progress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "budget_progress"
    )

    val progressBarColor by animateColorAsState(
        targetValue = when (summary.status) {
            BudgetStatus.EXCEEDED -> extended.danger
            BudgetStatus.WARNING -> extended.warning
            else -> extended.success
        },
        animationSpec = tween(300),
        label = "budget_bar_color"
    )

    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("home_budget_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(extended.heroGradientStart, extended.heroGradientEnd)
                    )
                )
                .drawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = size.width * 0.42f,
                        center = Offset(size.width * 0.92f, size.height * 0.1f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.width * 0.30f,
                        center = Offset(size.width * 0.12f, size.height * 0.95f)
                    )
                }
                .padding(Dimens.CardPadding)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_this_month_spent),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    if (summary.status == BudgetStatus.WARNING || summary.status == BudgetStatus.EXCEEDED) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = progressBarColor.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${summary.usedPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.Space8))

                Text(
                    text = MoneyFormatter.formatPaise(
                        animatedSpent.value.roundToLong(),
                        currencySymbol
                    ),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_monthly_total_text")
                )

                Spacer(modifier = Modifier.height(Dimens.Space16))

                if (summary.status == BudgetStatus.NO_BUDGET) {
                    Text(
                        text = stringResource(R.string.home_no_budget_set),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val budgetSubtitle = if (summary.remainingPaise >= 0L) {
                            stringResource(
                                R.string.home_remaining_budget,
                                MoneyFormatter.formatPaise(summary.remainingPaise, currencySymbol)
                            )
                        } else {
                            stringResource(
                                R.string.home_over_budget,
                                MoneyFormatter.formatPaise(abs(summary.remainingPaise), currencySymbol)
                            )
                        }

                        Text(
                            text = budgetSubtitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(Dimens.Space8))

                        Text(
                            text = stringResource(
                                R.string.home_budget_used_pct,
                                summary.usedPercent,
                                MoneyFormatter.formatPaise(
                                    summary.budgetPaise,
                                    currencySymbol,
                                    showDecimals = false
                                )
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Slim animated budget progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(progressBarColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = stringResource(R.string.home_search_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("home_clear_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(Dimens.FieldRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_search_input")
    )
}

@Composable
private fun QuickFilterRow(
    selectedPreset: DateFilterPreset,
    selectedCategory: Category?,
    customStartEpochDay: Long?,
    customEndEpochDay: Long?,
    hasActiveFilters: Boolean,
    onSelectPreset: (DateFilterPreset) -> Unit,
    onOpenCategorySheet: () -> Unit,
    onOpenDateRange: () -> Unit,
    onClearFilters: () -> Unit
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.primary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "chip_all") {
            FilterChip(
                selected = selectedPreset == DateFilterPreset.ALL,
                onClick = { onSelectPreset(DateFilterPreset.ALL) },
                label = { Text(stringResource(R.string.home_filter_all)) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_all")
            )
        }
        item(key = "chip_today") {
            FilterChip(
                selected = selectedPreset == DateFilterPreset.TODAY,
                onClick = { onSelectPreset(DateFilterPreset.TODAY) },
                label = { Text(stringResource(R.string.home_filter_today)) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_today")
            )
        }
        item(key = "chip_week") {
            FilterChip(
                selected = selectedPreset == DateFilterPreset.THIS_WEEK,
                onClick = { onSelectPreset(DateFilterPreset.THIS_WEEK) },
                label = { Text(stringResource(R.string.home_filter_week)) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_week")
            )
        }
        item(key = "chip_month") {
            FilterChip(
                selected = selectedPreset == DateFilterPreset.THIS_MONTH,
                onClick = { onSelectPreset(DateFilterPreset.THIS_MONTH) },
                label = { Text(stringResource(R.string.home_filter_month)) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_month")
            )
        }
        item(key = "chip_category") {
            FilterChip(
                selected = selectedCategory != null,
                onClick = onOpenCategorySheet,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(selectedCategory?.name ?: stringResource(R.string.home_filter_category))
                },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_category")
            )
        }
        item(key = "chip_custom_date") {
            val label = if (
                selectedPreset == DateFilterPreset.CUSTOM &&
                customStartEpochDay != null &&
                customEndEpochDay != null
            ) {
                "${DateUtils.formatShortDate(customStartEpochDay)} – ${DateUtils.formatShortDate(customEndEpochDay)}"
            } else {
                stringResource(R.string.home_filter_custom_dates)
            }
            FilterChip(
                selected = selectedPreset == DateFilterPreset.CUSTOM,
                onClick = onOpenDateRange,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(label) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                colors = chipColors,
                border = null,
                modifier = Modifier.testTag("filter_chip_date_range")
            )
        }
        if (hasActiveFilters) {
            item(key = "chip_clear") {
                FilterChip(
                    selected = false,
                    onClick = onClearFilters,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(stringResource(R.string.home_clear_filters)) },
                    shape = RoundedCornerShape(Dimens.ChipRadius),
                    colors = chipColors,
                    border = null,
                    modifier = Modifier.testTag("filter_chip_clear")
                )
            }
        }
    }
}

@Composable
private fun DayGroupStickyHeader(
    title: String,
    totalFormatted: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .padding(vertical = Dimens.Space8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = totalFormatted,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun StaggeredEntranceItem(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val cappedDelay = (index.coerceAtMost(8)) * 35L
        delay(cappedDelay)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + slideInVertically(
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            initialOffsetY = { it / 5 }
        )
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableExpenseRow(
    item: ExpenseItem,
    currencySymbol: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.35f }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val progress = dismissState.progress
            val iconScale by animateFloatAsState(
                targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    1.25f
                } else {
                    0.75f + (progress * 0.4f).coerceIn(0f, 0.4f)
                },
                animationSpec = tween(150),
                label = "trash_scale"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(Dimens.CardRadius))
                    .background(extended.danger)
                    .padding(horizontal = Dimens.Space24),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.cd_delete_expense),
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        },
        content = {
            ExpenseItemCard(
                item = item,
                currencySymbol = currencySymbol,
                onClick = onClick
            )
        }
    )
}

@Composable
private fun ExpenseItemCard(
    item: ExpenseItem,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Dimens.SoftElevation,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("expense_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = Dimens.Space16, vertical = Dimens.Space12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryCircleIcon(
                iconName = item.categoryIconName,
                colorHex = item.categoryColorHex,
                contentDescription = item.categoryName,
                size = Dimens.CategoryCircleSize,
                iconSize = 21.dp
            )

            Spacer(modifier = Modifier.width(Dimens.Space12))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = item.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(Dimens.Space12))

            Text(
                text = MoneyFormatter.formatPaise(item.amountPaise, currencySymbol),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFilterBottomSheet(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = Dimens.SheetRadius, topEnd = Dimens.SheetRadius),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.Space20, vertical = Dimens.Space8)
        ) {
            Text(
                text = stringResource(R.string.home_filter_category),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Dimens.Space16))

            // All categories option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.MinTouchTarget)
                    .clip(RoundedCornerShape(Dimens.ChipRadius))
                    .clickable { onSelectCategory(null) }
                    .padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.home_filter_all),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (selectedCategoryId == null) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(Dimens.Space4)
            ) {
                items(categories, key = { it.id }) { category ->
                    val isSelected = category.id == selectedCategoryId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.MinTouchTarget)
                            .clip(RoundedCornerShape(Dimens.ChipRadius))
                            .clickable { onSelectCategory(category.id) }
                            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryCircleIcon(
                            iconName = category.iconName,
                            colorHex = category.colorHex,
                            contentDescription = category.name,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(Dimens.Space12))
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space24))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangePickerModal(
    initialStartEpochDay: Long?,
    initialEndEpochDay: Long?,
    onConfirm: (Long, Long) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartEpochDay?.let { DateUtils.epochDayToUtcMillis(it) },
        initialSelectedEndDateMillis = initialEndEpochDay?.let { DateUtils.epochDayToUtcMillis(it) }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val startMillis = pickerState.selectedStartDateMillis
                    val endMillis = pickerState.selectedEndDateMillis ?: startMillis
                    if (startMillis != null && endMillis != null) {
                        onConfirm(
                            DateUtils.utcMillisToEpochDay(startMillis),
                            DateUtils.utcMillisToEpochDay(endMillis)
                        )
                    }
                },
                enabled = pickerState.selectedStartDateMillis != null
            ) {
                Text(stringResource(R.string.action_done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DateRangePicker(
            state = pickerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
        )
    }
}
