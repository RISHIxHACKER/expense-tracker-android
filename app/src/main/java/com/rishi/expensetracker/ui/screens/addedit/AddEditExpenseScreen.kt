package com.rishi.expensetracker.ui.screens.addedit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rishi.expensetracker.R
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.ui.components.CategoryCircleIcon
import com.rishi.expensetracker.ui.components.CustomCategoryDialog
import com.rishi.expensetracker.ui.components.pressScale
import com.rishi.expensetracker.ui.theme.Dimens
import com.rishi.expensetracker.ui.theme.LocalExtendedColors
import com.rishi.expensetracker.util.DateUtils
import com.rishi.expensetracker.util.MoneyFormatter
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseScreen(
    viewModel: AddEditViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    var isNoteFocused by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (isNoteFocused) {
            focusManager.clearFocus()
        } else {
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.savedSuccess) {
        if (uiState.savedSuccess) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(520L)
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.deletedSuccess) {
        if (uiState.deletedSuccess) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onNavigateBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(
                                if (uiState.isEditMode) R.string.edit_expense_title else R.string.add_expense_title
                            ),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("add_edit_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }
                    },
                    actions = {
                        if (uiState.isEditMode) {
                            IconButton(
                                onClick = viewModel::deleteCurrentExpense,
                                modifier = Modifier.testTag("edit_delete_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_expense),
                                    tint = LocalExtendedColors.current.danger
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.Space12),
                        contentAlignment = Alignment.Center
                    ) {
                        val saveInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.saveExpense()
                            },
                            enabled = !uiState.isSaving && !uiState.savedSuccess,
                            interactionSource = saveInteraction,
                            shape = RoundedCornerShape(Dimens.ChipRadius),
                            contentPadding = PaddingValues(vertical = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp)
                                .heightIn(min = 56.dp)
                                .pressScale(saveInteraction)
                                .testTag("save_expense_button")
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.isEditMode) R.string.expense_update_button else R.string.expense_save_button
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 580.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.Space8),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space16)
                ) {
                    // Huge Amount Display (actively focused on open, tapped to return from Note keyboard)
                    AmountHeroDisplay(
                        rawInput = uiState.rawAmountInput,
                        currencySymbol = uiState.currencySymbol,
                        isAmountActive = !isNoteFocused,
                        hasError = uiState.amountError,
                        onTapAmount = { focusManager.clearFocus() }
                    )

                    // Custom Rounded Numeric Keypad (collapses neatly while typing Note so Save stays visible)
                    AnimatedVisibility(
                        visible = !isNoteFocused,
                        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                    ) {
                        CustomNumericKeypad(
                            onDigit = { digit ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onDigitPress(digit)
                            },
                            onDecimal = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onDecimalPress()
                            },
                            onBackspace = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onBackspacePress()
                            }
                        )
                    }

                    // Category Grid
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        Text(
                            text = stringResource(R.string.expense_category_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        CategorySelectionGrid(
                            categories = uiState.categories,
                            selectedCategoryId = uiState.selectedCategoryId,
                            onSelectCategory = { id ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusManager.clearFocus()
                                viewModel.onCategorySelected(id)
                            },
                            onAddCustomClick = {
                                focusManager.clearFocus()
                                viewModel.openCustomCategoryDialog()
                            }
                        )
                    }

                    // Quick Date Chips
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                        Text(
                            text = stringResource(R.string.expense_date_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        QuickDateSelectorRow(
                            selectedEpochDay = uiState.dateEpochDay,
                            onSelectEpochDay = {
                                focusManager.clearFocus()
                                viewModel.onDateSelected(it)
                            },
                            onPickDateClick = {
                                focusManager.clearFocus()
                                showDatePicker = true
                            }
                        )
                    }

                    // Optional Note Field
                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = viewModel::onNoteChanged,
                        label = { Text(stringResource(R.string.expense_note_label)) },
                        placeholder = { Text(stringResource(R.string.expense_note_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(Dimens.FieldRadius),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isNoteFocused = it.isFocused }
                            .testTag("expense_note_input")
                    )

                    Spacer(modifier = Modifier.height(Dimens.Space8))
                }
            }
        }

        // Animated Checkmark Success Overlay after Saving
        AnimatedVisibility(
            visible = uiState.savedSuccess,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            SaveSuccessOverlay()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(uiState.dateEpochDay)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onDateSelected(DateUtils.utcMillisToEpochDay(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_done))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (uiState.showCustomCategoryDialog) {
        CustomCategoryDialog(
            onDismiss = viewModel::dismissCustomCategoryDialog,
            onCreate = viewModel::createCustomCategory
        )
    }
}

@Composable
private fun AmountHeroDisplay(
    rawInput: String,
    currencySymbol: String,
    isAmountActive: Boolean,
    hasError: Boolean,
    onTapAmount: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val formatted = MoneyFormatter.formatKeypadDisplay(rawInput, currencySymbol)
    val fontSize = when {
        formatted.length > 13 -> 30.sp
        formatted.length > 10 -> 36.sp
        else -> 44.sp
    }

    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = Dimens.SoftElevation,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hasError) {
                    Modifier.border(
                        1.5.dp,
                        extended.danger,
                        RoundedCornerShape(Dimens.CardRadius)
                    )
                } else if (isAmountActive) {
                    Modifier.border(
                        1.5.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        RoundedCornerShape(Dimens.CardRadius)
                    )
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .clickable(onClick = onTapAmount)
            .testTag("amount_display_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.Space20, vertical = Dimens.Space20),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatted,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSize),
                color = if (rawInput.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("amount_display_text")
            )

            AnimatedVisibility(visible = hasError) {
                Text(
                    text = stringResource(R.string.expense_amount_error),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.danger,
                    modifier = Modifier.padding(top = Dimens.Space8)
                )
            }
        }
    }
}

@Composable
private fun CustomNumericKeypad(
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onBackspace: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "DEL")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_numeric_keypad")
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)
            ) {
                rowKeys.forEach { key ->
                    val interactionSource = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(Dimens.ChipRadius),
                        color = if (key == "DEL") {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .pressScale(interactionSource, pressedScale = 0.94f)
                            .clip(RoundedCornerShape(Dimens.ChipRadius))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = {
                                    when (key) {
                                        "DEL" -> onBackspace()
                                        "." -> onDecimal()
                                        else -> onDigit(key.first())
                                    }
                                }
                            )
                            .testTag("keypad_key_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = stringResource(R.string.cd_backspace),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategorySelectionGrid(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long) -> Unit,
    onAddCustomClick: () -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        maxItemsInEachRow = 4,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
    ) {
        categories.forEach { category ->
            val isSelected = category.id == selectedCategoryId
            val interactionSource = remember { MutableInteractionSource() }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 72.dp)
                    .pressScale(interactionSource)
                    .clip(RoundedCornerShape(Dimens.ChipRadius))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = { onSelectCategory(category.id) }
                    )
                    .padding(vertical = Dimens.Space4)
                    .testTag("category_chip_${category.name.lowercase()}")
            ) {
                CategoryCircleIcon(
                    iconName = category.iconName,
                    colorHex = category.colorHex,
                    contentDescription = category.name,
                    size = Dimens.CategoryGridCircleSize,
                    iconSize = 24.dp,
                    selected = isSelected
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        // "+ New" Custom Category tile
        val addInteraction = remember { MutableInteractionSource() }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .widthIn(min = 72.dp)
                .pressScale(addInteraction)
                .clip(RoundedCornerShape(Dimens.ChipRadius))
                .clickable(
                    interactionSource = addInteraction,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onAddCustomClick
                )
                .padding(vertical = Dimens.Space4)
                .testTag("add_custom_category_tile")
        ) {
            Box(
                modifier = Modifier
                    .padding(3.dp)
                    .size(Dimens.CategoryGridCircleSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.category_dialog_title),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.category_add_custom),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickDateSelectorRow(
    selectedEpochDay: Long,
    onSelectEpochDay: (Long) -> Unit,
    onPickDateClick: () -> Unit
) {
    val today = remember { DateUtils.todayEpochDay() }
    val yesterday = remember { DateUtils.yesterdayEpochDay() }
    val isCustomDate = selectedEpochDay != today && selectedEpochDay != yesterday

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.primary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)
    ) {
        FilterChip(
            selected = selectedEpochDay == today,
            onClick = { onSelectEpochDay(today) },
            label = { Text(stringResource(R.string.day_today)) },
            shape = RoundedCornerShape(Dimens.ChipRadius),
            colors = chipColors,
            border = null,
            modifier = Modifier.testTag("date_chip_today")
        )
        FilterChip(
            selected = selectedEpochDay == yesterday,
            onClick = { onSelectEpochDay(yesterday) },
            label = { Text(stringResource(R.string.day_yesterday)) },
            shape = RoundedCornerShape(Dimens.ChipRadius),
            colors = chipColors,
            border = null,
            modifier = Modifier.testTag("date_chip_yesterday")
        )
        FilterChip(
            selected = isCustomDate,
            onClick = onPickDateClick,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    if (isCustomDate) {
                        DateUtils.formatShortDate(selectedEpochDay)
                    } else {
                        stringResource(R.string.expense_pick_date)
                    }
                )
            },
            shape = RoundedCornerShape(Dimens.ChipRadius),
            colors = chipColors,
            border = null,
            modifier = Modifier.testTag("date_chip_pick")
        )
    }
}

@Composable
private fun SaveSuccessOverlay() {
    val extended = LocalExtendedColors.current
    var triggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { triggered = true }

    val scale by animateFloatAsState(
        targetValue = if (triggered) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "save_check_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = triggered,
            enter = scaleIn(tween(220)) + fadeIn(tween(180))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space16)
            ) {
                Box(
                    modifier = Modifier
                        .size((92 * scale).dp)
                        .clip(CircleShape)
                        .background(extended.success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.expense_saved_feedback),
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.expense_saved_feedback),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
