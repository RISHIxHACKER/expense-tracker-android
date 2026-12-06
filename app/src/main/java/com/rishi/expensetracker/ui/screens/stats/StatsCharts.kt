package com.rishi.expensetracker.ui.screens.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rishi.expensetracker.R
import com.rishi.expensetracker.domain.model.CategorySpending
import com.rishi.expensetracker.domain.model.DailySpending
import com.rishi.expensetracker.ui.theme.Dimens
import com.rishi.expensetracker.ui.theme.LocalExtendedColors
import com.rishi.expensetracker.ui.theme.parseHexColor
import com.rishi.expensetracker.util.MoneyFormatter
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun SpendingDonutChart(
    categories: List<CategorySpending>,
    totalSpentPaise: Long,
    currencySymbol: String,
    selectedCategoryId: Long?,
    onSelectCategory: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val sweepProgress = remember { Animatable(0f) }
    LaunchedEffect(categories, totalSpentPaise) {
        sweepProgress.snapTo(0f)
        sweepProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }

    val selectedCategory = remember(categories, selectedCategoryId) {
        categories.firstOrNull { it.categoryId == selectedCategoryId }
    }

    val slices = remember(categories) {
        var currentAngle = -90f
        categories.map { item ->
            val sweep = ((item.percentage / 100f) * 360f).coerceAtLeast(2f)
            val start = currentAngle
            currentAngle += sweep
            Triple(item, start, sweep)
        }
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(220.dp)
                .pointerInput(slices) {
                    detectTapGestures { tapOffset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = tapOffset.x - center.x
                        val dy = tapOffset.y - center.y
                        val distance = hypot(dx, dy)
                        val outerRadius = size.width / 2f
                        val innerRadius = outerRadius * 0.45f

                        if (distance in innerRadius..outerRadius) {
                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            if (angle < -90f) angle += 360f
                            // Normalize to [-90, 270)
                            val normalized = if (angle < -90f) angle + 360f else angle
                            val tapped = slices.firstOrNull { (_, start, sweep) ->
                                normalized >= start && normalized <= start + sweep
                            }
                            tapped?.let { onSelectCategory(it.first.categoryId) }
                        }
                    }
                }
        ) {
            val baseStroke = 28.dp.toPx()
            val selectedStroke = 36.dp.toPx()
            val inset = selectedStroke / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Subtle background track ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = baseStroke)
            )

            val gapDegrees = if (slices.size > 1) 2.5f else 0f
            val progress = sweepProgress.value

            slices.forEach { (item, startAngle, rawSweep) ->
                val isSelected = selectedCategoryId == item.categoryId
                val alpha = when {
                    selectedCategoryId == null -> 1f
                    isSelected -> 1f
                    else -> 0.36f
                }
                val color = parseHexColor(item.colorHex).copy(alpha = alpha)
                val animatedSweep = ((rawSweep - gapDegrees).coerceAtLeast(1f)) * progress

                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = if (isSelected) selectedStroke else baseStroke,
                        cap = StrokeCap.Butt
                    )
                )
            }
        }

        // Center Total / Selected Slice Readout
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "donut_center_label",
            modifier = Modifier.padding(horizontal = 44.dp)
        ) { active ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (active != null) {
                    Text(
                        text = active.categoryName,
                        style = MaterialTheme.typography.labelLarge,
                        color = parseHexColor(active.colorHex),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = MoneyFormatter.formatPaise(
                            active.totalPaise,
                            currencySymbol,
                            showDecimals = false
                        ),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "${active.percentage.roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.stats_total_spent),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = MoneyFormatter.formatPaise(
                            totalSpentPaise,
                            currencySymbol,
                            showDecimals = false
                        ),
                        style = MaterialTheme.typography.headlineSmall.copy(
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

@Composable
fun DailySpendingBarChart(
    dailySpendings: List<DailySpending>,
    currencySymbol: String,
    selectedDayOfMonth: Int?,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val growProgress = remember { Animatable(0f) }
    LaunchedEffect(dailySpendings) {
        growProgress.snapTo(0f)
        growProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val maxPaise = remember(dailySpendings) {
        dailySpendings.maxOfOrNull { it.totalPaise }?.coerceAtLeast(100L) ?: 100L
    }
    val barColor = MaterialTheme.colorScheme.primary
    val secondaryBarColor = MaterialTheme.colorScheme.secondary
    val emptyBarColor = MaterialTheme.colorScheme.surfaceVariant
    val gridColor = LocalExtendedColors.current.subtleDivider

    val selectedEntry = remember(dailySpendings, selectedDayOfMonth) {
        dailySpendings.firstOrNull { it.dayOfMonth == selectedDayOfMonth }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Y-axis max reference & tapped day readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Peak: ${MoneyFormatter.formatCompactPaise(maxPaise, currencySymbol)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (selectedEntry != null) {
                Text(
                    text = "Day ${selectedEntry.dayOfMonth}: ${
                        MoneyFormatter.formatPaise(selectedEntry.totalPaise, currencySymbol)
                    }",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.Space12))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .pointerInput(dailySpendings) {
                    detectTapGestures { offset ->
                        if (dailySpendings.isEmpty()) return@detectTapGestures
                        val slotWidth = size.width.toFloat() / dailySpendings.size.toFloat()
                        val index = (offset.x / slotWidth).toInt()
                            .coerceIn(0, dailySpendings.lastIndex)
                        onSelectDay(dailySpendings[index].dayOfMonth)
                    }
                }
        ) {
            val count = dailySpendings.size
            if (count == 0) return@Canvas

            val chartHeight = size.height
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            // Draw horizontal reference grid lines (top, mid, bottom)
            listOf(0.05f, 0.5f, 0.98f).forEach { fraction ->
                val y = chartHeight * fraction
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (fraction < 0.9f) dashEffect else null
                )
            }

            val slotWidth = size.width / count.toFloat()
            val barWidth = (slotWidth * 0.62f).coerceIn(3.dp.toPx(), 14.dp.toPx())
            val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
            val progress = growProgress.value

            dailySpendings.forEachIndexed { index, entry ->
                val centerX = slotWidth * index + slotWidth / 2f
                val left = centerX - barWidth / 2f
                val isSelected = selectedDayOfMonth == entry.dayOfMonth

                if (entry.totalPaise <= 0L) {
                    val stubHeight = 4.dp.toPx()
                    drawRoundRect(
                        color = emptyBarColor,
                        topLeft = Offset(left, chartHeight - stubHeight),
                        size = Size(barWidth, stubHeight),
                        cornerRadius = corner
                    )
                } else {
                    val ratio = (entry.totalPaise.toFloat() / maxPaise.toFloat()).coerceIn(0.06f, 1f)
                    val barHeight = (chartHeight * 0.90f * ratio * progress).coerceAtLeast(4.dp.toPx())
                    val color = when {
                        isSelected -> secondaryBarColor
                        selectedDayOfMonth != null -> barColor.copy(alpha = 0.35f)
                        else -> barColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, chartHeight - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.Space8))

        // Clean X-axis day markers
        val daysCount = dailySpendings.size.coerceAtLeast(28)
        val markers = listOf(1, 8, 15, 22, daysCount)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            markers.forEach { day ->
                Text(
                    text = day.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
