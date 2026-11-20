package com.controlcal.app.ui.panel

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.controlcal.app.R
import com.controlcal.app.ui.components.CaloCalorieRing
import com.controlcal.app.ui.components.CaloCard
import com.controlcal.app.ui.components.CaloCircleIconButton
import com.controlcal.app.ui.components.CaloGroupedCard
import com.controlcal.app.ui.components.CaloInsetDivider
import com.controlcal.app.ui.components.CaloInsightCard
import com.controlcal.app.ui.components.CaloMacroBar
import com.controlcal.app.ui.components.CaloMiniRing
import com.controlcal.app.ui.components.CaloNeutralButton
import com.controlcal.app.ui.components.CaloPrimaryButton
import com.controlcal.app.ui.components.CaloSegmentedTabs
import com.controlcal.app.ui.components.CaloStatusChip
import com.controlcal.app.ui.components.CaloStatusLevel
import com.controlcal.app.ui.components.CaloTextActionButton
import com.controlcal.app.ui.components.CaloTonalButton
import com.controlcal.app.ui.components.CaloWaterCard
import com.controlcal.app.ui.feedback.HandleFeedbackEvents
import com.controlcal.app.ui.theme.CaloShapes
import com.controlcal.app.ui.theme.CaloSpacing
import com.controlcal.app.ui.theme.CaloTextStyles
import com.controlcal.app.ui.theme.CaloTheme
import com.controlcal.core.date.DateHelper
import com.controlcal.core.model.DayType
import com.controlcal.core.model.DefaultMealIds
import com.controlcal.core.nutrition.NumberFormatHelper
import com.controlcal.core.suggest.QuickLogSuggestion
import com.controlcal.core.tdee.TdeeCalculationResult
import com.controlcal.core.tdee.TdeeGoalProposal
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun DailyPanelRoute(
    viewModel: DailyPanelViewModel,
    onNavigateToScanner: () -> Unit,
    onNavigateToWeight: () -> Unit = {},
    onNavigateToPantry: () -> Unit = {},
    onNavigateToRecipes: () -> Unit = {},
    onNavigateToSavedMeals: () -> Unit = {},
    onNavigateToSupplements: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToMacroTetris: () -> Unit = {},
    onNavigateToMealDetail: (mealId: String) -> Unit = {},
    onNavigateToAddFood: (mealId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    HandleFeedbackEvents(
        events = viewModel.feedbackEvents,
        snackbarHostState = snackbarHostState,
    )

    DailyPanelScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateToScanner = onNavigateToScanner,
        onNavigateToWeight = onNavigateToWeight,
        onNavigateToPantry = onNavigateToPantry,
        onNavigateToRecipes = onNavigateToRecipes,
        onNavigateToSavedMeals = onNavigateToSavedMeals,
        onNavigateToSupplements = onNavigateToSupplements,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToMacroTetris = onNavigateToMacroTetris,
        onNavigateToMealDetail = onNavigateToMealDetail,
        onNavigateToAddFood = onNavigateToAddFood,
        onMarkDoseTaken = viewModel::onMarkDoseTaken,
        onMarkDoseSkipped = viewModel::onMarkDoseSkipped,
        onUndoDoseIntake = viewModel::onUndoDoseIntake,
        onPreviousDay = viewModel::onPreviousDay,
        onNextDay = viewModel::onNextDay,
        onSelectToday = viewModel::onSelectToday,
        onDateSelected = viewModel::onDateSelected,
        onCopyYesterday = viewModel::onCopyYesterday,
        onRepeatMeal = viewModel::onRepeatMeal,
        onDayTypeChanged = viewModel::onDayTypeChanged,
        onSuggestionTapped = viewModel::onSuggestionTapped,
        onSuggestionLongPressed = viewModel::onSuggestionLongPressed,
        onEditingGramsChanged = viewModel::onEditingGramsChanged,
        onConfirmQuickLog = viewModel::onConfirmQuickLog,
        onDismissEditDialog = viewModel::onDismissEditDialog,
        onAcceptTdeeProposal = viewModel::onAcceptTdeeProposal,
        onRejectTdeeProposal = viewModel::onRejectTdeeProposal,
        onAddWater = viewModel::onAddWater,
        onRefreshSteps = viewModel::refreshSteps,
        onOpenManualStepsDialog = viewModel::onOpenManualStepsDialog,
        onManualStepsTextChanged = viewModel::onManualStepsTextChanged,
        onDismissManualStepsDialog = viewModel::onDismissManualStepsDialog,
        onSaveManualSteps = viewModel::onSaveManualSteps,
        onUseFormulaAsGoalProposal = viewModel::onUseFormulaAsGoalProposal,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyPanelScreen(
    uiState: DailyPanelUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateToScanner: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onNavigateToPantry: () -> Unit,
    onNavigateToRecipes: () -> Unit = {},
    onNavigateToSavedMeals: () -> Unit = {},
    onNavigateToSupplements: () -> Unit = {},
    onNavigateToSettings: () -> Unit,
    onNavigateToMacroTetris: () -> Unit = {},
    onNavigateToMealDetail: (mealId: String) -> Unit = {},
    onNavigateToAddFood: (mealId: String) -> Unit = {},
    onMarkDoseTaken: (com.controlcal.core.supplement.ScheduledDose) -> Unit = {},
    onMarkDoseSkipped: (com.controlcal.core.supplement.ScheduledDose) -> Unit = {},
    onUndoDoseIntake: (com.controlcal.core.supplement.ScheduledDose) -> Unit = {},
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectToday: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onCopyYesterday: () -> Unit,
    onRepeatMeal: (String) -> Unit,
    onDayTypeChanged: (DayType) -> Unit,
    onSuggestionTapped: (QuickLogSuggestion) -> Unit,
    onSuggestionLongPressed: (QuickLogSuggestion) -> Unit,
    onEditingGramsChanged: (String) -> Unit,
    onConfirmQuickLog: () -> Unit,
    onDismissEditDialog: () -> Unit,
    onAcceptTdeeProposal: () -> Unit,
    onRejectTdeeProposal: () -> Unit,
    onAddWater: (Int) -> Unit = {},
    onRefreshSteps: () -> Unit = {},
    onOpenManualStepsDialog: () -> Unit = {},
    onManualStepsTextChanged: (String) -> Unit = {},
    onDismissManualStepsDialog: () -> Unit = {},
    onSaveManualSteps: () -> Unit = {},
    onUseFormulaAsGoalProposal: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    var showOptionsMenu by remember { mutableStateOf(false) }

    val currentYear = remember { DateHelper.getToday().year }
    val sameYearPattern = stringResource(R.string.date_pattern_nav_current_year)
    val otherYearPattern = stringResource(R.string.date_pattern_nav_other_year)
    val dateFormatted = remember(uiState.selectedDate, currentYear, sameYearPattern, otherYearPattern) {
        DateHelper.formatDate(uiState.selectedDate, currentYear, sameYearPattern, otherYearPattern)
    }

    val appBarTitle = if (uiState.isToday) {
        stringResource(R.string.daily_panel_today)
    } else {
        dateFormatted
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appBarTitle,
                        style = CaloTextStyles.TitleL,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToMacroTetris) {
                        Icon(
                            painter = painterResource(R.drawable.ic_macro_tetris),
                            contentDescription = stringResource(R.string.daily_panel_tetris_action),
                            tint = colors.ink,
                        )
                    }
                    IconButton(onClick = onNavigateToWeight) {
                        Icon(
                            painter = painterResource(R.drawable.ic_scale),
                            contentDescription = stringResource(R.string.weight_navigate_action),
                            tint = colors.ink,
                        )
                    }
                    Box {
                        IconButton(onClick = { showOptionsMenu = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_vert),
                                contentDescription = stringResource(R.string.meal_detail_options_menu),
                                tint = colors.ink,
                            )
                        }
                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false },
                            containerColor = colors.surfaceRaised,
                        ) {
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.pantry_action), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pantry),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToPantry()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.recipes_title), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_recipe),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToRecipes()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.saved_meals_action), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_repeat),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToSavedMeals()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.supplements_action), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pill),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToSupplements()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.daily_panel_copy_yesterday_action), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_copy),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onCopyYesterday()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.settings_action), color = colors.ink) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_settings),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToSettings()
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.bg,
                    scrolledContainerColor = colors.bg,
                    titleContentColor = colors.ink,
                    actionIconContentColor = colors.ink,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToScanner,
                shape = CircleShape,
                containerColor = colors.brandStrong,
                contentColor = colors.onBrand,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 10.dp,
                ),
                modifier = Modifier.size(56.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_document_scanner),
                    contentDescription = stringResource(R.string.daily_panel_scanner_action),
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        var totalDragX by remember { mutableFloatStateOf(0f) }
        val density = LocalDensity.current
        val thresholdPx = remember(density) { with(density) { 50.dp.toPx() } }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(uiState.selectedDate) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (totalDragX > thresholdPx) {
                                onPreviousDay()
                            } else if (totalDragX < -thresholdPx) {
                                onNextDay()
                            }
                            totalDragX = 0f
                        },
                        onDragCancel = {
                            totalDragX = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDragX += dragAmount
                        },
                    )
                },
            contentPadding = PaddingValues(
                start = CaloSpacing.Space4,
                end = CaloSpacing.Space4,
                top = CaloSpacing.Space2,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(CaloSpacing.Space3),
        ) {
            item(key = "date_navigator") {
                DateNavigatorRow(
                    selectedDate = uiState.selectedDate,
                    dateFormatted = dateFormatted,
                    isToday = uiState.isToday,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onSelectToday = onSelectToday,
                    onDateSelected = onDateSelected,
                )
            }

            if (uiState.isWeeklyProposalVisible && uiState.tdeeProposal != null) {
                item(key = "tdee_proposal") {
                    WeeklyTdeeProposalCard(
                        proposal = uiState.tdeeProposal,
                        onAcceptProposal = onAcceptTdeeProposal,
                        onRejectProposal = onRejectTdeeProposal,
                    )
                }
            }

            if (uiState.isBackupOverdue) {
                item(key = "backup_notice") {
                    BackupNoticeCard(
                        isNeverDone = uiState.isBackupNeverDone,
                        onNavigateToSettings = onNavigateToSettings,
                    )
                }
            }

            item(key = "daily_summary") {
                DailySummaryCard(
                    uiState = uiState,
                    onDayTypeChanged = onDayTypeChanged,
                    onNavigateToMacroTetris = onNavigateToMacroTetris,
                )
            }

            if (uiState.mealSections.isNotEmpty()) {
                item(key = "meals_grouped") {
                    MealsGroupedCard(
                        sections = uiState.mealSections,
                        onMealClick = onNavigateToMealDetail,
                        onAddFoodClick = onNavigateToAddFood,
                    )
                }
            }

            item(key = "quick_log") {
                QuickLogSuggestionsSection(
                    suggestions = uiState.suggestions,
                    currentSlotMealName = uiState.currentSlotMealName,
                    onSuggestionTapped = onSuggestionTapped,
                    onSuggestionLongPressed = onSuggestionLongPressed,
                )
            }

            item(key = "water_card") {
                CaloWaterCard(
                    waterMl = uiState.waterMl,
                    onAddWater = { onAddWater(250) },
                    onSubtractWater = { onAddWater(-250) },
                )
            }

            item(key = "steps_card") {
                StepsCard(
                    isToday = uiState.isToday,
                    steps = if (uiState.isToday) (uiState.yesterdaySteps ?: 0) else uiState.steps,
                    isSyncEnabled = uiState.isStepsSyncEnabled,
                    onRefresh = onRefreshSteps,
                    onEdit = onOpenManualStepsDialog,
                )
            }

            item(key = "supplements_card") {
                SupplementsTodayCard(
                    doses = uiState.todayDoses,
                    hasConfiguredSupplements = uiState.hasConfiguredSupplements,
                    onMarkTaken = onMarkDoseTaken,
                    onMarkSkipped = onMarkDoseSkipped,
                    onUndo = onUndoDoseIntake,
                    onManageSupplements = onNavigateToSupplements,
                )
            }

            item(key = "energy_expenditure") {
                EnergyExpenditureCard(
                    uiState = uiState,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToWeight = onNavigateToWeight,
                    onUseFormulaAsGoalProposal = onUseFormulaAsGoalProposal,
                )
            }
        }
    }

    val editing = uiState.editingSuggestion
    if (editing != null) {
        QuickLogQuantityDialog(
            suggestion = editing,
            gramsText = uiState.editingGramsText,
            errorText = uiState.editingGramsError,
            portionKcal = uiState.portionPreviewKcal,
            portionProtein = uiState.portionPreviewProtein,
            portionCarbs = uiState.portionPreviewCarbs,
            portionFat = uiState.portionPreviewFat,
            isSaving = uiState.isSaving,
            onGramsChanged = onEditingGramsChanged,
            onConfirm = onConfirmQuickLog,
            onDismiss = onDismissEditDialog,
        )
    }

    if (uiState.isEditingManualSteps) {
        ManualStepsDialog(
            isToday = uiState.isToday,
            stepsText = uiState.editingManualStepsText,
            errorText = uiState.editingManualStepsError?.asString(),
            onStepsChanged = onManualStepsTextChanged,
            onConfirm = onSaveManualSteps,
            onDismiss = onDismissManualStepsDialog,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateNavigatorRow(
    selectedDate: LocalDate,
    dateFormatted: String,
    isToday: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectToday: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    var showDatePicker by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space1),
        ) {
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier.size(CaloSpacing.Space12),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = stringResource(R.string.daily_panel_previous_day),
                    tint = colors.ink,
                    modifier = Modifier.size(22.dp),
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CaloSpacing.Space12)
                    .clip(CaloShapes.Pill)
                    .background(colors.surface2)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.date_picker_select_date),
                        onClick = { showDatePicker = true },
                    )
                    .padding(horizontal = CaloSpacing.Space4, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = colors.inkMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = dateFormatted,
                    style = CaloTextStyles.Label,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.size(CaloSpacing.Space12),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.daily_panel_next_day),
                    tint = colors.ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (!isToday) {
            Surface(
                modifier = Modifier
                    .heightIn(min = CaloSpacing.Space12)
                    .clip(CaloShapes.Pill)
                    .clickable(role = Role.Button, onClick = onSelectToday),
                shape = CaloShapes.Pill,
                color = colors.brandSoft,
                contentColor = colors.brandInk,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = CaloSpacing.Space4, vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.daily_panel_today),
                        style = CaloTextStyles.Label,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate) {
            DateHelper.localDateToUtcMillis(selectedDate)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = DateHelper.utcMillisToLocalDate(millis)
                            onDateSelected(selected)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(text = stringResource(R.string.date_picker_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.daily_panel_cancel_action))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DailySummaryCard(
    uiState: DailyPanelUiState,
    onDayTypeChanged: (DayType) -> Unit,
    onNavigateToMacroTetris: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    val totals = uiState.dayTotals.totals
    val targetProfile = uiState.activeGoalProfile
    val remaining = uiState.dayRemaining
    val targetKcal = targetProfile?.kcal ?: 0.0

    val ratio = if (targetKcal > 0.0) totals.kcal / targetKcal else 0.0
    val statusLevel = when {
        targetKcal <= 0.0 -> CaloStatusLevel.GOOD
        (remaining?.surplusKcal ?: 0.0) > 0.0 -> CaloStatusLevel.ALERT
        ratio >= 0.90 -> CaloStatusLevel.FAIR
        else -> CaloStatusLevel.GOOD
    }
    val statusLabel = when (statusLevel) {
        CaloStatusLevel.GOOD -> stringResource(R.string.ds_status_good)
        CaloStatusLevel.FAIR -> stringResource(R.string.ds_status_fair)
        CaloStatusLevel.ALERT -> stringResource(R.string.ds_status_alert)
    }

    CaloCard(modifier = modifier) {
        // Card header: category icon + title + unified StatusChip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fire),
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.ds_calories_title),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }
            if (targetKcal > 0.0) {
                CaloStatusChip(
                    label = statusLabel,
                    level = statusLevel,
                )
            }
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space4))

        // DayType segmented pill (TopTabs style)
        CaloSegmentedTabs(
            options = listOf(
                DayType.TRAINING to stringResource(R.string.day_type_training),
                DayType.REST to stringResource(R.string.day_type_rest),
            ),
            selected = uiState.dayType,
            onSelected = onDayTypeChanged,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(CaloSpacing.Space5))

        // Hero CalorieRing (210 dp, stroke 20 dp)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            CaloCalorieRing(
                consumedKcal = totals.kcal,
                targetKcal = targetKcal,
                remainingKcal = remaining?.remainingKcal ?: 0.0,
                surplusKcal = remaining?.surplusKcal ?: 0.0,
                statusLabel = statusLabel,
                size = 210.dp,
                strokeWidth = 20.dp,
            )
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space5))

        // Three MacroBars in exact design system order: Protein, Carbs, Fat
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(CaloSpacing.Space3),
        ) {
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_protein_label),
                consumedGrams = totals.protein,
                targetGrams = targetProfile?.proteinG ?: 0.0,
                barColor = colors.protein,
            )
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_carbs_label),
                consumedGrams = totals.carbs,
                targetGrams = targetProfile?.carbsG ?: 0.0,
                barColor = colors.carbs,
            )
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_fat_label),
                consumedGrams = totals.fat,
                targetGrams = targetProfile?.fatG ?: 0.0,
                barColor = colors.fat,
            )
        }

        if (targetKcal > 0.0 && remaining != null && (remaining.remainingKcal > 0.0 || remaining.remainingProtein > 0.0 || remaining.remainingCarbs > 0.0 || remaining.remainingFat > 0.0)) {
            Spacer(modifier = Modifier.height(CaloSpacing.Space4))
            CaloTonalButton(
                onClick = onNavigateToMacroTetris,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_macro_tetris),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(CaloSpacing.Space2))
                Text(
                    text = stringResource(R.string.daily_panel_adjust_with_tetris),
                    style = CaloTextStyles.ButtonLabel,
                )
            }
        }
    }
}

@Composable
private fun MealsGroupedCard(
    sections: List<MealSectionUiModel>,
    onMealClick: (String) -> Unit,
    onAddFoodClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CaloGroupedCard(modifier = modifier) {
        sections.forEachIndexed { index, section ->
            if (index > 0) {
                CaloInsetDivider()
            }
            MealListRow(
                section = section,
                onRowClick = { onMealClick(section.mealId) },
                onAddFoodClick = { onAddFoodClick(section.mealId) },
            )
        }
    }
}

@DrawableRes
private fun mealIconForId(mealId: String): Int = when (mealId) {
    DefaultMealIds.BREAKFAST -> R.drawable.ic_meal_breakfast
    DefaultMealIds.LUNCH -> R.drawable.ic_meal_lunch
    DefaultMealIds.SNACK -> R.drawable.ic_meal_snack
    DefaultMealIds.DINNER -> R.drawable.ic_meal_dinner
    else -> R.drawable.ic_meal_default
}

@Composable
private fun MealListRow(
    section: MealSectionUiModel,
    onRowClick: () -> Unit,
    onAddFoodClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    val mealTitle = if (section.isUnassigned) stringResource(R.string.unassigned_meal_name) else section.name
    val hasEntries = section.summary.isNotEmpty() || section.totalKcal > 0.0
    val summaryText = section.summary.ifEmpty { stringResource(R.string.daily_panel_empty_meal) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onRowClick)
            .padding(horizontal = CaloSpacing.Space4, vertical = CaloSpacing.Space3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space3),
    ) {
        // 40 dp circular avatar (brand-soft + brand-ink when logged; surface-2 + ink-muted when empty)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (hasEntries) colors.brandSoft else colors.surface2),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(mealIconForId(section.mealId)),
                contentDescription = null,
                tint = if (hasEntries) colors.brandInk else colors.inkMuted,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = mealTitle,
                    style = CaloTextStyles.BodyL.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (section.isInactive) {
                    Surface(
                        color = colors.surface2,
                        shape = CaloShapes.Pill,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_meal_inactive_badge),
                            style = CaloTextStyles.Caption,
                            color = colors.statusAlert,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = summaryText,
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (hasEntries) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = NumberFormatHelper.formatInteger(section.totalKcal.roundToInt()),
                    style = CaloTextStyles.MetricM.copy(fontSize = 17.sp, lineHeight = 22.sp),
                    color = colors.ink,
                )
                Text(
                    text = stringResource(R.string.daily_panel_kcal_label),
                    style = CaloTextStyles.Caption,
                    color = colors.inkMuted,
                )
            }
        }

        CaloCircleIconButton(
            iconRes = R.drawable.ic_add,
            contentDescription = stringResource(R.string.daily_panel_meal_add_food_description, mealTitle),
            containerColor = colors.brandSoft,
            contentColor = colors.brandInk,
            onClick = onAddFoodClick,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickLogSuggestionsSection(
    suggestions: List<QuickLogSuggestion>,
    currentSlotMealName: String,
    onSuggestionTapped: (QuickLogSuggestion) -> Unit,
    onSuggestionLongPressed: (QuickLogSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    CaloCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.daily_panel_quick_log_title),
            style = CaloTextStyles.TitleM,
            color = colors.ink,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$currentSlotMealName · ${stringResource(R.string.daily_panel_quick_log_subtitle)}",
            style = CaloTextStyles.BodyM,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(CaloSpacing.Space3))

        if (suggestions.isEmpty()) {
            Text(
                text = stringResource(R.string.daily_panel_quick_log_empty),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
                verticalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                suggestions.forEach { suggestion ->
                    QuickLogChip(
                        suggestion = suggestion,
                        onTap = { onSuggestionTapped(suggestion) },
                        onLongPress = { onSuggestionLongPressed(suggestion) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickLogChip(
    suggestion: QuickLogSuggestion,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = CaloSpacing.Space12)
            .clip(CaloShapes.Pill)
            .combinedClickable(
                role = Role.Button,
                onClick = onTap,
                onLongClick = onLongPress,
            ),
        shape = CaloShapes.Pill,
        color = colors.surface2,
        contentColor = colors.ink,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CaloSpacing.Space4, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = suggestion.productName,
                style = CaloTextStyles.Label,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.width(6.dp))
            val unitLabel = if (suggestion.isLiquid) "ml" else "g"
            Text(
                text = "${NumberFormatHelper.formatDecimal(suggestion.defaultGrams)} $unitLabel",
                style = CaloTextStyles.Caption,
                color = colors.inkMuted,
            )
        }
    }
}

@Composable
private fun StepsCard(
    isToday: Boolean,
    steps: Int,
    isSyncEnabled: Boolean,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    val stepsGoal = 10_000f
    val progress = (steps / stepsGoal).coerceIn(0f, 1f)

    CaloCard(
        modifier = modifier,
        onClick = onEdit,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_steps),
                    contentDescription = null,
                    tint = colors.activity,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = if (isToday) {
                        stringResource(R.string.panel_steps_yesterday_title)
                    } else {
                        stringResource(R.string.panel_steps_title)
                    },
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space1),
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(CaloSpacing.Space12),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.panel_steps_manual_edit_action),
                        tint = colors.inkMuted,
                    )
                }
                if (isSyncEnabled) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(CaloSpacing.Space12),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_repeat),
                            contentDescription = stringResource(R.string.panel_steps_sync_action),
                            tint = colors.inkMuted,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space3))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space4),
        ) {
            CaloMiniRing(
                progress = progress,
                color = colors.activity,
                size = 40.dp,
                strokeWidth = 5.dp,
            )

            Column {
                if (steps > 0) {
                    Text(
                        text = NumberFormatHelper.formatInteger(steps),
                        style = CaloTextStyles.MetricL,
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.ds_steps_goal_subtitle),
                        style = CaloTextStyles.BodyM,
                        color = colors.inkMuted,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.panel_steps_no_data),
                        style = CaloTextStyles.BodyM,
                        color = colors.inkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualStepsDialog(
    isToday: Boolean,
    stepsText: String,
    errorText: String?,
    onStepsChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isToday) {
                    stringResource(R.string.panel_steps_edit_dialog_yesterday_title)
                } else {
                    stringResource(R.string.panel_steps_edit_dialog_title)
                },
                style = CaloTextStyles.TitleL,
            )
        },
        text = {
            Column(modifier = modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = onStepsChanged,
                    label = { Text(text = stringResource(R.string.panel_steps_edit_dialog_label)) },
                    placeholder = { Text(text = stringResource(R.string.panel_steps_edit_dialog_placeholder)) },
                    isError = errorText != null,
                    supportingText = errorText?.let { { Text(text = it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = CaloShapes.Block,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            CaloPrimaryButton(
                onClick = onConfirm,
                enabled = stepsText.isNotBlank() && errorText == null,
            ) {
                Text(text = stringResource(R.string.panel_steps_edit_dialog_save))
            }
        },
        dismissButton = {
            CaloTextActionButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.panel_steps_edit_dialog_cancel))
            }
        },
    )
}

@Composable
private fun WeeklyTdeeProposalCard(
    proposal: TdeeGoalProposal,
    onAcceptProposal: () -> Unit,
    onRejectProposal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    CaloInsightCard(
        kicker = stringResource(R.string.tdee_card_title),
        kickerIconRes = R.drawable.ic_lightbulb,
        modifier = modifier,
    ) {
        Text(
            text = proposal.explanation,
            style = CaloTextStyles.BodyL,
            color = colors.ink,
        )
        Text(
            text = proposal.disclaimer,
            style = CaloTextStyles.Caption,
            color = colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(CaloSpacing.Space1))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CaloTextActionButton(onClick = onRejectProposal) {
                Text(text = stringResource(R.string.tdee_card_reject_action))
            }
            Spacer(modifier = Modifier.width(CaloSpacing.Space2))
            CaloPrimaryButton(onClick = onAcceptProposal) {
                Text(text = stringResource(R.string.tdee_card_accept_action))
            }
        }
    }
}

@Composable
private fun BackupNoticeCard(
    isNeverDone: Boolean,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    CaloInsightCard(
        kicker = stringResource(R.string.backup_notice_title),
        kickerIconRes = R.drawable.ic_info,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(
                if (isNeverDone) R.string.backup_notice_never else R.string.backup_notice_overdue,
            ),
            style = CaloTextStyles.BodyM,
            color = colors.ink,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            CaloTextActionButton(onClick = onNavigateToSettings) {
                Text(text = stringResource(R.string.backup_notice_action))
            }
        }
    }
}

@Composable
private fun SupplementsTodayCard(
    doses: List<com.controlcal.core.supplement.ScheduledDose>,
    hasConfiguredSupplements: Boolean,
    onMarkTaken: (com.controlcal.core.supplement.ScheduledDose) -> Unit,
    onMarkSkipped: (com.controlcal.core.supplement.ScheduledDose) -> Unit,
    onUndo: (com.controlcal.core.supplement.ScheduledDose) -> Unit,
    onManageSupplements: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    CaloCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onManageSupplements),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pill),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = colors.fat,
                )
                Text(
                    text = stringResource(R.string.supplements_today_card_title),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = stringResource(R.string.supplements_action),
                modifier = Modifier.size(20.dp),
                tint = colors.inkMuted,
            )
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space3))

        if (!hasConfiguredSupplements) {
            Text(
                text = stringResource(R.string.supplements_empty_title),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(CaloSpacing.Space3))
            CaloTonalButton(onClick = onManageSupplements) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.supplements_add_action))
            }
        } else if (doses.isEmpty()) {
            Text(
                text = stringResource(R.string.supplement_today_empty),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
            )
        } else {
            val allTaken = doses.all { it.isTaken }
            if (allTaken) {
                CaloStatusChip(
                    label = stringResource(R.string.supplement_today_all_taken),
                    level = CaloStatusLevel.GOOD,
                    modifier = Modifier.padding(bottom = CaloSpacing.Space2),
                )
            }

            doses.forEachIndexed { index, dose ->
                if (index > 0) {
                    HorizontalDivider(
                        color = colors.outline,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
                        ) {
                            Text(
                                text = dose.scheduledTime.toString(),
                                style = CaloTextStyles.Label,
                                color = colors.brandInk,
                            )
                            Text(
                                text = dose.supplement.name,
                                style = CaloTextStyles.BodyL.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink,
                            )
                        }
                        Text(
                            text = "${NumberFormatHelper.formatDecimal(dose.supplement.doseAmount)} ${dose.supplement.doseUnit}",
                            style = CaloTextStyles.BodyM,
                            color = colors.inkMuted,
                        )
                    }

                    if (dose.isPending) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .clip(CaloShapes.Pill)
                                    .clickable(role = Role.Button) { onMarkSkipped(dose) },
                                shape = CaloShapes.Pill,
                                color = colors.surface2,
                                contentColor = colors.ink,
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.supplement_mark_skipped_action),
                                        style = CaloTextStyles.Caption.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .clip(CaloShapes.Pill)
                                    .clickable(role = Role.Button) { onMarkTaken(dose) },
                                shape = CaloShapes.Pill,
                                color = colors.brandSoft,
                                contentColor = colors.brandInk,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.supplement_mark_taken_action),
                                        style = CaloTextStyles.Caption.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                }
                            }
                        }
                    } else if (dose.isTaken) {
                        Box(
                            modifier = Modifier
                                .clip(CaloShapes.Pill)
                                .clickable(role = Role.Button) { onUndo(dose) },
                        ) {
                            CaloStatusChip(
                                label = stringResource(R.string.supplement_status_taken),
                                level = CaloStatusLevel.GOOD,
                            )
                        }
                    } else if (dose.isSkipped) {
                        Box(
                            modifier = Modifier
                                .clip(CaloShapes.Pill)
                                .clickable(role = Role.Button) { onUndo(dose) },
                        ) {
                            CaloStatusChip(
                                label = stringResource(R.string.supplement_status_skipped),
                                level = CaloStatusLevel.FAIR,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class ExpenditureDayView {
    TRAINING,
    REST,
    AVERAGE,
}

@Composable
private fun EnergyExpenditureCard(
    uiState: DailyPanelUiState,
    onNavigateToSettings: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onUseFormulaAsGoalProposal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    if (uiState.isProfileIncomplete) {
        CaloCard(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_person),
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.expenditure_card_incomplete_title),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }
            Spacer(modifier = Modifier.height(CaloSpacing.Space2))
            Text(
                text = stringResource(R.string.expenditure_card_incomplete_desc),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(CaloSpacing.Space4))
            CaloTonalButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.expenditure_card_complete_action))
            }
        }
    } else if (uiState.isWeightMissingForExpenditure) {
        CaloCard(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_scale),
                    contentDescription = null,
                    tint = colors.weight,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.expenditure_card_title),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }
            Spacer(modifier = Modifier.height(CaloSpacing.Space2))
            Text(
                text = stringResource(R.string.expenditure_card_missing_weight_desc),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(CaloSpacing.Space4))
            CaloTonalButton(
                onClick = onNavigateToWeight,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.expenditure_card_log_weight_action))
            }
        }
    } else if (uiState.energyExpenditureBreakdown != null) {
        val breakdown = uiState.energyExpenditureBreakdown
        var selectedDayView by remember(uiState.dayType) {
            mutableStateOf(
                if (uiState.dayType == DayType.TRAINING) ExpenditureDayView.TRAINING else ExpenditureDayView.REST,
            )
        }
        val currentDay = when (selectedDayView) {
            ExpenditureDayView.TRAINING -> breakdown.trainingDay
            ExpenditureDayView.REST -> breakdown.restDay
            ExpenditureDayView.AVERAGE -> breakdown.averageDay
        }

        CaloCard(modifier = modifier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = colors.weight,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.expenditure_card_title),
                            style = CaloTextStyles.TitleM,
                            color = colors.ink,
                        )
                        Text(
                            text = stringResource(R.string.expenditure_card_subtitle),
                            style = CaloTextStyles.Caption,
                            color = colors.inkMuted,
                        )
                    }
                }
                Surface(
                    color = colors.surface2,
                    contentColor = colors.inkMuted,
                    shape = CaloShapes.Pill,
                ) {
                    Text(
                        text = stringResource(R.string.expenditure_card_theoretical_badge),
                        style = CaloTextStyles.Caption,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(CaloSpacing.Space4))

            // TDEE comparison block (surface-2, radius-m = 16 dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CaloShapes.Block)
                    .background(colors.surface2)
                    .padding(CaloSpacing.Space4),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.expenditure_comparison_title),
                    style = CaloTextStyles.Label,
                    color = colors.brandInk,
                )
                val tdeeResult = uiState.tdeeCalculationResult
                if (tdeeResult is TdeeCalculationResult.Success) {
                    Text(
                        text = stringResource(
                            R.string.expenditure_comparison_both,
                            NumberFormatHelper.formatDecimal(breakdown.averageDay.totalKcal),
                            NumberFormatHelper.formatDecimal(tdeeResult.tdeeKcal),
                        ),
                        style = CaloTextStyles.BodyM,
                        color = colors.ink,
                    )
                } else {
                    Text(
                        text = stringResource(
                            R.string.expenditure_comparison_formula_only,
                            NumberFormatHelper.formatDecimal(breakdown.averageDay.totalKcal),
                        ),
                        style = CaloTextStyles.BodyM,
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.expenditure_comparison_insufficient_data),
                        style = CaloTextStyles.Caption,
                        color = colors.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(CaloSpacing.Space1))
                    CaloTonalButton(
                        onClick = onUseFormulaAsGoalProposal,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.expenditure_use_as_initial_target_action))
                    }
                }
            }

            Spacer(modifier = Modifier.height(CaloSpacing.Space4))

            // Segmented tabs for Training / Rest / Average
            CaloSegmentedTabs(
                options = listOf(
                    ExpenditureDayView.TRAINING to stringResource(R.string.expenditure_tab_training),
                    ExpenditureDayView.REST to stringResource(R.string.expenditure_tab_rest),
                    ExpenditureDayView.AVERAGE to stringResource(R.string.expenditure_tab_average),
                ),
                selected = selectedDayView,
                onSelected = { selectedDayView = it },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(CaloSpacing.Space4))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                ExpenditureItemRow(
                    title = stringResource(R.string.expenditure_concept_bmr),
                    subtitle = stringResource(
                        R.string.expenditure_concept_bmr_detail,
                        NumberFormatHelper.formatDecimal(breakdown.weightTrendKg),
                        NumberFormatHelper.formatDecimal(breakdown.heightCm),
                        breakdown.ageYears,
                    ),
                    kcalValue = currentDay.basalKcal,
                )
                ExpenditureItemRow(
                    title = stringResource(R.string.expenditure_concept_steps),
                    subtitle = if (breakdown.validStepsDaysCount > 0) {
                        stringResource(
                            R.string.expenditure_concept_steps_detail,
                            NumberFormatHelper.formatDecimal(breakdown.averageSteps.toDouble()),
                            breakdown.validStepsDaysCount,
                        )
                    } else {
                        stringResource(R.string.expenditure_concept_steps_no_data)
                    },
                    kcalValue = currentDay.stepsKcal,
                )
                ExpenditureItemRow(
                    title = stringResource(R.string.expenditure_concept_workout),
                    subtitle = when (selectedDayView) {
                        ExpenditureDayView.TRAINING -> stringResource(
                            R.string.expenditure_concept_workout_training,
                            NumberFormatHelper.formatDecimal(currentDay.workoutKcal),
                        )
                        ExpenditureDayView.REST -> stringResource(R.string.expenditure_concept_workout_rest)
                        ExpenditureDayView.AVERAGE -> stringResource(
                            R.string.expenditure_concept_workout_avg,
                            breakdown.weeklyTrainingDays,
                            NumberFormatHelper.formatDecimal(currentDay.workoutKcal),
                        )
                    },
                    kcalValue = currentDay.workoutKcal,
                )
                ExpenditureItemRow(
                    title = stringResource(R.string.expenditure_concept_tef),
                    subtitle = stringResource(R.string.expenditure_concept_tef_detail),
                    kcalValue = currentDay.digestionKcal,
                )
            }

            Spacer(modifier = Modifier.height(CaloSpacing.Space3))
            HorizontalDivider(color = colors.outline, thickness = 1.dp)
            Spacer(modifier = Modifier.height(CaloSpacing.Space3))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.expenditure_total_label),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
                Text(
                    text = "${NumberFormatHelper.formatDecimal(currentDay.totalKcal)} kcal",
                    style = CaloTextStyles.MetricM,
                    color = colors.brandInk,
                )
            }

            Spacer(modifier = Modifier.height(CaloSpacing.Space2))
            Text(
                text = stringResource(R.string.expenditure_disclaimer),
                style = CaloTextStyles.Caption,
                color = colors.inkMuted,
            )
        }
    }
}

@Composable
private fun ExpenditureItemRow(
    title: String,
    subtitle: String,
    kcalValue: Double,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = CaloTextStyles.BodyM.copy(fontWeight = FontWeight.Medium),
                color = colors.ink,
            )
            Text(
                text = subtitle,
                style = CaloTextStyles.Caption,
                color = colors.inkMuted,
            )
        }
        Text(
            text = "${NumberFormatHelper.formatDecimal(kcalValue)} kcal",
            style = CaloTextStyles.Label,
            color = colors.ink,
        )
    }
}
