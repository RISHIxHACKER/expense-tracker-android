package com.rishi.expensetracker.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rishi.expensetracker.BuildConfig
import com.rishi.expensetracker.R
import com.rishi.expensetracker.data.preferences.ThemeMode
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.ui.components.CategoryCircleIcon
import com.rishi.expensetracker.ui.components.CustomCategoryDialog
import com.rishi.expensetracker.ui.theme.Dimens
import com.rishi.expensetracker.ui.theme.LocalExtendedColors
import com.rishi.expensetracker.util.BudgetNotificationHelper
import com.rishi.expensetracker.util.CsvExporter
import com.rishi.expensetracker.util.DateUtils
import com.rishi.expensetracker.util.MoneyFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    notificationHelper: BudgetNotificationHelper,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extended = LocalExtendedColors.current

    var showBudgetDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showCustomCategoriesSheet by remember { mutableStateOf(false) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember {
        mutableStateOf(notificationHelper.hasNotificationPermission())
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || notificationHelper.hasNotificationPermission()
    }

    val exportSuccessTemplate = stringResource(R.string.settings_export_success)
    val exportEmptyMsg = stringResource(R.string.settings_export_empty)
    val exportErrorMsg = stringResource(R.string.settings_export_error)
    val dataClearedMsg = stringResource(R.string.settings_data_cleared)

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val expenses = viewModel.getExpensesForExport()
            if (expenses.isEmpty()) {
                snackbarHostState.showSnackbar(exportEmptyMsg)
                return@launch
            }
            val result = CsvExporter.writeCsvToUri(
                context = context,
                uri = uri,
                expenses = expenses,
                currencySymbol = uiState.settings.currencySymbol
            )
            result.onSuccess { count ->
                snackbarHostState.showSnackbar(
                    String.format(exportSuccessTemplate, count)
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching {
                    context.startActivity(
                        Intent.createChooser(shareIntent, context.getString(R.string.settings_export_csv))
                    )
                }
            }.onFailure {
                snackbarHostState.showSnackbar(exportErrorMsg)
            }
        }
    }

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
                .testTag("settings_screen_list")
        ) {
            item(key = "settings_header") {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = Dimens.Space4)
                )
            }

            // Budget & Currency Group
            item(key = "section_budget") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_budget)) {
                    val budgetSubtitle = if (uiState.settings.monthlyBudgetPaise > 0L) {
                        MoneyFormatter.formatPaise(
                            uiState.settings.monthlyBudgetPaise,
                            uiState.settings.currencySymbol
                        )
                    } else {
                        stringResource(R.string.settings_monthly_budget_not_set)
                    }
                    SettingsActionRow(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = stringResource(R.string.settings_monthly_budget),
                        subtitle = budgetSubtitle,
                        onClick = { showBudgetDialog = true },
                        modifier = Modifier.testTag("settings_monthly_budget_row")
                    )

                    SettingsRowDivider()

                    SettingsActionRow(
                        icon = Icons.Rounded.CurrencyRupee,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        title = stringResource(R.string.settings_currency_symbol),
                        subtitle = uiState.settings.currencySymbol,
                        onClick = { showCurrencyDialog = true },
                        modifier = Modifier.testTag("settings_currency_row")
                    )

                    SettingsRowDivider()

                    SettingsActionRow(
                        icon = Icons.Rounded.Category,
                        iconTint = Color(0xFFA855F7),
                        title = stringResource(R.string.settings_manage_categories),
                        subtitle = if (uiState.customCategories.isEmpty()) {
                            stringResource(R.string.settings_manage_categories_subtitle)
                        } else {
                            "${uiState.customCategories.size} custom"
                        },
                        onClick = { showCustomCategoriesSheet = true },
                        modifier = Modifier.testTag("settings_custom_categories_row")
                    )
                }
            }

            // Appearance Group
            item(key = "section_appearance") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_appearance)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.Space16, vertical = Dimens.Space16)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_theme_mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(Dimens.Space12))
                        val modes = listOf(
                            ThemeMode.SYSTEM to R.string.settings_theme_system,
                            ThemeMode.LIGHT to R.string.settings_theme_light,
                            ThemeMode.DARK to R.string.settings_theme_dark
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            modes.forEachIndexed { index, (mode, labelRes) ->
                                SegmentedButton(
                                    selected = uiState.settings.themeMode == mode,
                                    onClick = { viewModel.updateThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = modes.size
                                    ),
                                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SettingsRowDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .clickable {
                                    viewModel.updateUseDynamicColor(!uiState.settings.useDynamicColor)
                                }
                                .padding(horizontal = Dimens.Space16, vertical = Dimens.Space12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Palette,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(Dimens.Space12))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_dynamic_color),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_dynamic_color_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(Dimens.Space8))
                            Switch(
                                checked = uiState.settings.useDynamicColor,
                                onCheckedChange = viewModel::updateUseDynamicColor,
                                modifier = Modifier.testTag("settings_dynamic_color_switch")
                            )
                        }
                    }
                }
            }

            // Notifications Group
            item(key = "section_alerts") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_alerts)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.NotificationsActive,
                        iconTint = extended.warning,
                        title = stringResource(R.string.settings_notifications_title),
                        subtitle = stringResource(
                            if (hasNotificationPermission) {
                                R.string.settings_notifications_enabled
                            } else {
                                R.string.settings_notifications_disabled
                            }
                        ),
                        showChevron = !hasNotificationPermission,
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        modifier = Modifier.testTag("settings_notifications_row")
                    )
                }
            }

            // Data & Privacy Group
            item(key = "section_data") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_data)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.FileDownload,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = stringResource(R.string.settings_export_csv),
                        subtitle = stringResource(R.string.settings_export_csv_subtitle),
                        onClick = {
                            val fileName = "expenses_${DateUtils.formatIsoDate(DateUtils.todayEpochDay())}.csv"
                            createCsvLauncher.launch(fileName)
                        },
                        modifier = Modifier.testTag("settings_export_csv_row")
                    )

                    SettingsRowDivider()

                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteForever,
                        iconTint = extended.danger,
                        title = stringResource(R.string.settings_delete_all),
                        subtitle = stringResource(R.string.settings_delete_all_subtitle),
                        titleColor = extended.danger,
                        onClick = { showDeleteAllDialog = true },
                        modifier = Modifier.testTag("settings_delete_all_row")
                    )
                }
            }

            // About Group
            item(key = "section_about") {
                SettingsSectionGroup(title = stringResource(R.string.settings_section_about)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.Space16),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(
                            icon = Icons.Rounded.Shield,
                            tint = extended.success
                        )
                        Spacer(modifier = Modifier.width(Dimens.Space12))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_about_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.settings_about_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.settings_version_label,
                                        BuildConfig.VERSION_NAME
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetEditDialog(
            currentBudgetPaise = uiState.settings.monthlyBudgetPaise,
            currencySymbol = uiState.settings.currencySymbol,
            onDismiss = { showBudgetDialog = false },
            onConfirm = { paise ->
                viewModel.updateMonthlyBudgetPaise(paise)
                showBudgetDialog = false
            }
        )
    }

    if (showCurrencyDialog) {
        CurrencyEditDialog(
            currentSymbol = uiState.settings.currencySymbol,
            onDismiss = { showCurrencyDialog = false },
            onConfirm = { symbol ->
                viewModel.updateCurrencySymbol(symbol)
                showCurrencyDialog = false
            }
        )
    }

    if (showCustomCategoriesSheet) {
        CustomCategoriesBottomSheet(
            customCategories = uiState.customCategories,
            onAddClick = { showCreateCategoryDialog = true },
            onDeleteCategory = viewModel::deleteCustomCategory,
            onDismiss = { showCustomCategoriesSheet = false }
        )
    }

    if (showCreateCategoryDialog) {
        CustomCategoryDialog(
            onDismiss = { showCreateCategoryDialog = false },
            onCreate = { name, icon, hex ->
                viewModel.addCustomCategory(name, icon, hex)
                showCreateCategoryDialog = false
            }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            shape = RoundedCornerShape(Dimens.CardRadius),
            title = { Text(stringResource(R.string.settings_delete_confirm_title)) },
            text = { Text(stringResource(R.string.settings_delete_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAllDialog = false
                        viewModel.deleteAllData {
                            scope.launch { snackbarHostState.showSnackbar(dataClearedMsg) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.danger,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(Dimens.ChipRadius),
                    modifier = Modifier.testTag("confirm_delete_all_btn")
                ) {
                    Text(stringResource(R.string.settings_delete_confirm_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Dimens.Space4)
        )
        Surface(
            shape = RoundedCornerShape(Dimens.CardRadius),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = Dimens.SoftElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.Space16, vertical = Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(Dimens.Space12))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        color = LocalExtendedColors.current.subtleDivider,
        modifier = Modifier.padding(start = 68.dp, end = Dimens.Space16)
    )
}

@Composable
private fun BudgetEditDialog(
    currentBudgetPaise: Long,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var input by remember { mutableStateOf(MoneyFormatter.paiseToRawInput(currentBudgetPaise)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Dimens.CardRadius),
        title = { Text(stringResource(R.string.settings_monthly_budget)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { candidate ->
                        if (candidate.isEmpty() || MoneyFormatter.parseInputToPaise(candidate) != null) {
                            input = candidate
                        }
                    },
                    prefix = { Text(currencySymbol) },
                    placeholder = { Text("25000") },
                    singleLine = true,
                    shape = RoundedCornerShape(Dimens.FieldRadius),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_dialog_input")
                )
                Text(
                    text = "Set to 0 to disable budget tracking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paise = MoneyFormatter.parseInputToPaise(input) ?: 0L
                    onConfirm(paise)
                },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                modifier = Modifier.testTag("budget_dialog_save_btn")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun CurrencyEditDialog(
    currentSymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var symbol by remember { mutableStateOf(currentSymbol) }
    val presets = listOf("₹", "$", "€", "£", "¥", "A$")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Dimens.CardRadius),
        title = { Text(stringResource(R.string.settings_currency_symbol)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)
                ) {
                    presets.forEach { preset ->
                        SuggestionChip(
                            onClick = { symbol = preset },
                            label = { Text(preset) },
                            shape = RoundedCornerShape(Dimens.ChipRadius),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = symbol,
                    onValueChange = { if (it.length <= 4) symbol = it },
                    singleLine = true,
                    shape = RoundedCornerShape(Dimens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("currency_dialog_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(symbol.ifBlank { "₹" }) },
                shape = RoundedCornerShape(Dimens.ChipRadius),
                modifier = Modifier.testTag("currency_dialog_save_btn")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomCategoriesBottomSheet(
    customCategories: List<Category>,
    onAddClick: () -> Unit,
    onDeleteCategory: (Long) -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_manage_categories),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(Dimens.ChipRadius),
                    contentPadding = PaddingValues(horizontal = Dimens.Space12, vertical = Dimens.Space8)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.category_add_custom))
                }
            }

            Spacer(modifier = Modifier.height(Dimens.Space16))

            if (customCategories.isEmpty()) {
                Text(
                    text = "You haven't created any custom categories yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Dimens.Space16)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8)
                ) {
                    items(customCategories, key = { it.id }) { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.Space4),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryCircleIcon(
                                iconName = cat.iconName,
                                colorHex = cat.colorHex,
                                contentDescription = cat.name,
                                size = 38.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(Dimens.Space12))
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = LocalExtendedColors.current.danger
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.Space24))
        }
    }
}
