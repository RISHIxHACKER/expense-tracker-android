package com.rishi.expensetracker.ui.screens.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rishi.expensetracker.R
import com.rishi.expensetracker.domain.model.CategorySpending
import com.rishi.expensetracker.ui.components.CategoryCircleIcon
import com.rishi.expensetracker.ui.components.EmptyStateView
import com.rishi.expensetracker.ui.components.pressScale
import com.rishi.expensetracker.ui.theme.Dimens
import com.rishi.expensetracker.ui.theme.parseHexColor
import com.rishi.expensetracker.util.DateUtils
import com.rishi.expensetracker.util.MoneyFormatter
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = Dimens.ScreenPadding,
                end = Dimens.ScreenPadding,
                top = Dimens.Space12,
                bottom = Dimens.BottomBarClearance + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding()
                .testTag("stats_screen_list")
        ) {
            item(key = "stats_header") {
                Text(
                    text = stringResource(R.string.stats_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = Dimens.Space4)
                )
            }

            item(key = "stats_month_selector") {
                MonthSelectorCard(
                    selectedMonth = uiState.selectedMonth,
                    canGoNext = uiState.canGoNextMonth,
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth
                )
            }

            item(key = "stats_animated_body") {
                AnimatedContent(
                    targetState = uiState,
                    contentKey = { it.selectedMonth to (it.categorySpendings.isEmpty()) },
                    transitionSpec = {
                        fadeIn(tween(260)) togetherWith fadeOut(tween(180))
                    },
                    label = "stats_month_crossfade"
                ) { state ->
                    if (!state.isLoading && state.categorySpendings.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.stats_empty_title),
                            subtitle = stringResource(R.string.stats_empty_subtitle),
                            showIllustration = false,
                            fallbackIcon = Icons.Rounded.PieChart
                        )
                    } else if (!state.isLoading) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space16)
                        ) {
                            // Donut Chart Card
                            Surface(
                                shape = RoundedCornerShape(Dimens.CardRadius),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = Dimens.SoftElevation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(Dimens.CardPadding),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.stats_by_category),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.stats_tap_slice_hint),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(Dimens.Space12))

                                    SpendingDonutChart(
                                        categories = state.categorySpendings,
                                        totalSpentPaise = state.totalSpentPaise,
                                        currencySymbol = state.currencySymbol,
                                        selectedCategoryId = state.selectedCategoryId,
                                        onSelectCategory = viewModel::toggleCategorySelection
                                    )
                                }
                            }

                            // Top 3 Categories Card
                            if (state.topThreeCategories.isNotEmpty()) {
                                TopThreeCategoriesSection(
                                    topCategories = state.topThreeCategories,
                                    currencySymbol = state.currencySymbol,
                                    onSelectCategory = viewModel::toggleCategorySelection
                                )
                            }

                            // Category Legend & Percentage Bars Card
                            CategoryLegendCard(
                                categories = state.categorySpendings,
                                currencySymbol = state.currencySymbol,
                                selectedCategoryId = state.selectedCategoryId,
                                onSelectCategory = viewModel::toggleCategorySelection
                            )

                            // Daily Spending Bar Chart Card
                            Surface(
                                shape = RoundedCornerShape(Dimens.CardRadius),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = Dimens.SoftElevation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(Dimens.CardPadding)
                                ) {
                                    Text(
                                        text = stringResource(R.string.stats_daily_spending),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.Space12))
                                    DailySpendingBarChart(
                                        dailySpendings = state.dailySpendings,
                                        currencySymbol = state.currencySymbol,
                                        selectedDayOfMonth = state.selectedDayOfMonth,
                                        onSelectDay = viewModel::toggleDaySelection
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSelectorCard(
    selectedMonth: YearMonth,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Dimens.SoftElevation,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.Space8, vertical = Dimens.Space4),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("stats_prev_month_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_previous_month),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = DateUtils.formatMonthYear(selectedMonth),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("stats_month_label")
            )

            IconButton(
                onClick = onNext,
                enabled = canGoNext,
                modifier = Modifier.testTag("stats_next_month_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_next_month),
                    tint = if (canGoNext) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    }
                )
            }
        }
    }
}

@Composable
private fun TopThreeCategoriesSection(
    topCategories: List<CategorySpending>,
    currencySymbol: String,
    onSelectCategory: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(
            text = stringResource(R.string.stats_top_categories),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)
        ) {
            topCategories.forEachIndexed { index, item ->
                val interactionSource = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(Dimens.CardRadius),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = Dimens.SoftElevation,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(interactionSource)
                        .clip(RoundedCornerShape(Dimens.CardRadius))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onSelectCategory(item.categoryId) }
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(Dimens.Space12),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "${item.percentage.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimens.Space8))

                        CategoryCircleIcon(
                            iconName = item.iconName,
                            colorHex = item.colorHex,
                            contentDescription = item.categoryName,
                            size = 40.dp,
                            iconSize = 19.dp
                        )

                        Spacer(modifier = Modifier.height(Dimens.Space8))

                        Text(
                            text = item.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = MoneyFormatter.formatCompactPaise(
                                item.totalPaise,
                                currencySymbol
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryLegendCard(
    categories: List<CategorySpending>,
    currencySymbol: String,
    selectedCategoryId: Long?,
    onSelectCategory: (Long) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Dimens.SoftElevation,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16)
        ) {
            categories.forEach { item ->
                val isSelected = selectedCategoryId == item.categoryId
                val color = remember(item.colorHex) { parseHexColor(item.colorHex) }
                val animatedBar by animateFloatAsState(
                    targetValue = (item.percentage / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(550, easing = FastOutSlowInEasing),
                    label = "legend_bar"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.ChipRadius))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable { onSelectCategory(item.categoryId) }
                        .padding(
                            horizontal = if (isSelected) Dimens.Space8 else 0.dp,
                            vertical = if (isSelected) Dimens.Space8 else 0.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryCircleIcon(
                            iconName = item.iconName,
                            colorHex = item.colorHex,
                            contentDescription = item.categoryName,
                            size = 36.dp,
                            iconSize = 18.dp
                        )

                        Spacer(modifier = Modifier.width(Dimens.Space12))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.categoryName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.expenseCount} ${if (item.expenseCount == 1) "entry" else "entries"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = MoneyFormatter.formatPaise(item.totalPaise, currencySymbol),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.1f", item.percentage)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = color
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Dimens.Space8))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedBar)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}
