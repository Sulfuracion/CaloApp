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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.controlcal.app.R
import com.controlcal.app.ui.components.CaloCalorieRing
import com.controlcal.app.ui.components.CaloMacroBar
import com.controlcal.app.ui.components.CaloMiniRing
import com.controlcal.app.ui.components.CaloSegmentedTabs
import com.controlcal.app.ui.components.CaloStatusChip
import com.controlcal.app.ui.components.CaloStatusLevel
import com.controlcal.app.ui.components.CaloWaterCard
import com.controlcal.app.ui.feedback.HandleFeedbackEvents
import com.controlcal.core.date.DateHelper
import com.controlcal.core.model.DayType
import com.controlcal.core.model.DefaultMealIds
import com.controlcal.core.nutrition.NumberFormatHelper
import com.controlcal.core.suggest.QuickLogSuggestion
import com.controlcal.core.tdee.TdeeCalculationResult
import com.controlcal.core.tdee.TdeeGoalProposal
import kotlinx.coroutines.flow.collectLatest
import mi.ui.LocalColores
import mi.ui.LocalTipografia
import mi.ui.MiAvisoEnSitio
import mi.ui.MiAvisoFlotanteContenido
import mi.ui.MiBoton
import mi.ui.MiBotonRedondo
import mi.ui.MiCampo
import mi.ui.MiTarjeta
import mi.ui.TipoAvisoEnSitio
import mi.ui.TipoBoton
import mi.ui.Tokens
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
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
        containerColor = colores.fondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appBarTitle,
                        style = tipografia.tituloDePantalla,
                        color = colores.texto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToMacroTetris) {
                        Icon(
                            painter = painterResource(R.drawable.ic_macro_tetris),
                            contentDescription = stringResource(R.string.daily_panel_tetris_action),
                            tint = colores.texto,
                        )
                    }
                    IconButton(onClick = onNavigateToWeight) {
                        Icon(
                            painter = painterResource(R.drawable.ic_scale),
                            contentDescription = stringResource(R.string.weight_navigate_action),
                            tint = colores.texto,
                        )
                    }
                    Box {
                        IconButton(onClick = { showOptionsMenu = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_vert),
                                contentDescription = stringResource(R.string.meal_detail_options_menu),
                                tint = colores.texto,
                            )
                        }
                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false },
                            containerColor = colores.tarjeta,
                        ) {
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.pantry_action), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pantry),
                                        contentDescription = null,
                                        tint = colores.texto,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToPantry()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.recipes_title), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_recipe),
                                        contentDescription = null,
                                        tint = colores.texto,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToRecipes()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.saved_meals_action), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_repeat),
                                        contentDescription = null,
                                        tint = colores.texto,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToSavedMeals()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.supplements_action), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pill),
                                        contentDescription = null,
                                        tint = colores.texto,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onNavigateToSupplements()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.daily_panel_copy_yesterday_action), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_copy),
                                        contentDescription = null,
                                        tint = colores.texto,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    showOptionsMenu = false
                                    onCopyYesterday()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.settings_action), color = colores.texto) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_settings),
                                        contentDescription = null,
                                        tint = colores.texto,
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
                    containerColor = colores.fondo,
                    scrolledContainerColor = colores.fondo,
                    titleContentColor = colores.texto,
                    actionIconContentColor = colores.texto,
                ),
            )
        },
        floatingActionButton = {
            MiBotonRedondo(
                descripcionDeContenido = stringResource(R.string.daily_panel_scanner_action),
                alPulsar = onNavigateToScanner,
                esPrincipal = true,
            ) { colorIcono ->
                Icon(
                    painter = painterResource(R.drawable.ic_document_scanner),
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val textoAccion = data.visuals.actionLabel
                val modAviso = Modifier.padding(
                    horizontal = Tokens.espacioPantallaHorizontal,
                    vertical = Tokens.espacioPantallaVertical,
                )
                if (textoAccion != null) {
                    MiAvisoFlotanteContenido(
                        mensaje = data.visuals.message,
                        textoAccion = textoAccion,
                        alDeshacer = { data.performAction() },
                        modifier = modAviso,
                    )
                } else {
                    MiAvisoFlotanteContenido(
                        mensaje = data.visuals.message,
                        alDeshacer = null,
                        modifier = modAviso,
                    )
                }
            }
        },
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
                start = Tokens.espacioPantallaHorizontal,
                end = Tokens.espacioPantallaHorizontal,
                top = Tokens.espacioPantallaVertical,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(Tokens.espacioEntreTarjetas),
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    var showDatePicker by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Tokens.espacioBarraRelleno),
        ) {
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier.size(Tokens.medidaZonaTactil),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = stringResource(R.string.daily_panel_previous_day),
                    tint = colores.texto,
                    modifier = Modifier.size(22.dp),
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Tokens.medidaZonaTactil)
                    .clip(RoundedCornerShape(Tokens.radioPildora))
                    .background(colores.tarjetaInterior)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.date_picker_select_date),
                        onClick = { showDatePicker = true },
                    )
                    .padding(horizontal = Tokens.espacioCampoHorizontal, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = colores.textoSecundario,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = dateFormatted,
                    style = tipografia.textoMedio,
                    color = colores.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.size(Tokens.medidaZonaTactil),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.daily_panel_next_day),
                    tint = colores.texto,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (!isToday) {
            MiBoton(
                texto = stringResource(R.string.daily_panel_today),
                alPulsar = onSelectToday,
                tipo = TipoBoton.Secundario,
            )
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
                MiBoton(
                    texto = stringResource(R.string.date_picker_confirm),
                    alPulsar = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = DateHelper.utcMillisToLocalDate(millis)
                            onDateSelected(selected)
                        }
                        showDatePicker = false
                    },
                    tipo = TipoBoton.Principal,
                )
            },
            dismissButton = {
                MiBoton(
                    texto = stringResource(R.string.daily_panel_cancel_action),
                    alPulsar = { showDatePicker = false },
                    tipo = TipoBoton.Texto,
                )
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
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

    MiTarjeta(modifier = modifier) {
        // Card header: category icon + title + unified StatusChip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fire),
                    contentDescription = null,
                    tint = colores.accion,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.ds_calories_title),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
            }
            if (targetKcal > 0.0) {
                CaloStatusChip(
                    label = statusLabel,
                    level = statusLevel,
                )
            }
        }

        Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))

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

        Spacer(modifier = Modifier.height(Tokens.espacioTarjeta))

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

        Spacer(modifier = Modifier.height(Tokens.espacioTarjeta))

        // Three MacroBars in exact design system order: Protein, Carbs, Fat
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Tokens.espacioEntreMacros),
        ) {
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_protein_label),
                consumedGrams = totals.protein,
                targetGrams = targetProfile?.proteinG ?: 0.0,
                barColor = colores.proteina,
            )
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_carbs_label),
                consumedGrams = totals.carbs,
                targetGrams = targetProfile?.carbsG ?: 0.0,
                barColor = colores.carbohidratos,
            )
            CaloMacroBar(
                label = stringResource(R.string.daily_panel_fat_label),
                consumedGrams = totals.fat,
                targetGrams = targetProfile?.fatG ?: 0.0,
                barColor = colores.grasa,
            )
        }

        if (targetKcal > 0.0 && remaining != null && (remaining.remainingKcal > 0.0 || remaining.remainingProtein > 0.0 || remaining.remainingCarbs > 0.0 || remaining.remainingFat > 0.0)) {
            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))
            MiBoton(
                texto = stringResource(R.string.daily_panel_adjust_with_tetris),
                alPulsar = onNavigateToMacroTetris,
                tipo = TipoBoton.Secundario,
                modifier = Modifier.fillMaxWidth(),
            )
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
    val colores = LocalColores.current
    MiTarjeta(modifier = modifier) {
        sections.forEachIndexed { index, section ->
            if (index > 0) {
                HorizontalDivider(
                    color = colores.linea,
                    thickness = 1.dp,
                )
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val mealTitle = if (section.isUnassigned) stringResource(R.string.unassigned_meal_name) else section.name
    val hasEntries = section.summary.isNotEmpty() || section.totalKcal > 0.0
    val summaryText = section.summary.ifEmpty { stringResource(R.string.daily_panel_empty_meal) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onRowClick)
            .padding(vertical = Tokens.espacioFila),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.espacioEntreMacros),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (hasEntries) colores.accionSuave else colores.tarjetaInterior),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(mealIconForId(section.mealId)),
                contentDescription = null,
                tint = if (hasEntries) colores.accionSobreSuave else colores.textoSecundario,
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
                    style = tipografia.fila,
                    color = colores.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (section.isInactive) {
                    Surface(
                        color = colores.tarjetaInterior,
                        shape = RoundedCornerShape(Tokens.radioPildora),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_meal_inactive_badge),
                            style = tipografia.minimo,
                            color = colores.error,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = summaryText,
                style = tipografia.secundario,
                color = colores.textoSecundario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (hasEntries) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = NumberFormatHelper.formatInteger(section.totalKcal.roundToInt()),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
                Text(
                    text = stringResource(R.string.daily_panel_kcal_label),
                    style = tipografia.minimo,
                    color = colores.textoSecundario,
                )
            }
        }

        MiBotonRedondo(
            descripcionDeContenido = stringResource(R.string.daily_panel_meal_add_food_description, mealTitle),
            alPulsar = onAddFoodClick,
            esPrincipal = false,
        ) { colorIcono ->
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                tint = colorIcono,
                modifier = Modifier.size(20.dp),
            )
        }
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    MiTarjeta(
        modifier = modifier,
        titulo = stringResource(R.string.daily_panel_quick_log_title),
    ) {
        Text(
            text = "$currentSlotMealName · ${stringResource(R.string.daily_panel_quick_log_subtitle)}",
            style = tipografia.secundario,
            color = colores.textoSecundario,
        )
        Spacer(modifier = Modifier.height(Tokens.espacioFila))

        if (suggestions.isEmpty()) {
            Text(
                text = stringResource(R.string.daily_panel_quick_log_empty),
                style = tipografia.secundario,
                color = colores.textoSecundario,
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
                verticalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val shape = RoundedCornerShape(Tokens.radioSugerencia)
    Surface(
        modifier = modifier
            .heightIn(min = Tokens.medidaZonaTactil)
            .clip(shape)
            .combinedClickable(
                role = Role.Button,
                onClick = onTap,
                onLongClick = onLongPress,
            ),
        shape = shape,
        color = colores.tarjetaInterior,
        contentColor = colores.texto,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Tokens.espacioCampoHorizontal, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = suggestion.productName,
                style = tipografia.textoMedio,
                color = colores.texto,
            )
            Spacer(modifier = Modifier.width(6.dp))
            val unitLabel = if (suggestion.isLiquid) "ml" else "g"
            Text(
                text = "${NumberFormatHelper.formatDecimal(suggestion.defaultGrams)} $unitLabel",
                style = tipografia.secundario,
                color = colores.textoSecundario,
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val stepsGoal = 10_000f
    val progress = (steps / stepsGoal).coerceIn(0f, 1f)

    MiTarjeta(
        modifier = modifier
            .clip(RoundedCornerShape(Tokens.radioTarjeta))
            .clickable(role = Role.Button, onClick = onEdit),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_steps),
                    contentDescription = null,
                    tint = colores.enObjetivo,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = if (isToday) {
                        stringResource(R.string.panel_steps_yesterday_title)
                    } else {
                        stringResource(R.string.panel_steps_title)
                    },
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioBarraRelleno),
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(Tokens.medidaZonaTactil),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.panel_steps_manual_edit_action),
                        tint = colores.textoSecundario,
                    )
                }
                if (isSyncEnabled) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(Tokens.medidaZonaTactil),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_repeat),
                            contentDescription = stringResource(R.string.panel_steps_sync_action),
                            tint = colores.textoSecundario,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Tokens.espacioFila))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Tokens.espacioDentroDeTarjeta),
        ) {
            CaloMiniRing(
                progress = progress,
                color = colores.enObjetivo,
                size = 40.dp,
                strokeWidth = 5.dp,
            )

            Column {
                if (steps > 0) {
                    Text(
                        text = NumberFormatHelper.formatInteger(steps),
                        style = tipografia.tituloDePantalla,
                        color = colores.texto,
                    )
                    Text(
                        text = stringResource(R.string.ds_steps_goal_subtitle),
                        style = tipografia.secundario,
                        color = colores.textoSecundario,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.panel_steps_no_data),
                        style = tipografia.secundario,
                        color = colores.textoSecundario,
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val campoEstado = rememberTextFieldState(initialText = stepsText)
    val textoActual by rememberUpdatedState(stepsText)
    val alCambiarActual by rememberUpdatedState(onStepsChanged)

    LaunchedEffect(stepsText) {
        if (campoEstado.text.toString() != stepsText) {
            campoEstado.setTextAndPlaceCursorAtEnd(stepsText)
        }
    }

    LaunchedEffect(campoEstado) {
        snapshotFlow { campoEstado.text.toString() }.collectLatest { nuevoTexto ->
            if (nuevoTexto != textoActual) {
                alCambiarActual(nuevoTexto)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colores.tarjeta,
        title = {
            Text(
                text = if (isToday) {
                    stringResource(R.string.panel_steps_edit_dialog_yesterday_title)
                } else {
                    stringResource(R.string.panel_steps_edit_dialog_title)
                },
                style = tipografia.tituloDeTarjeta,
                color = colores.texto,
            )
        },
        text = {
            Column(modifier = modifier.fillMaxWidth()) {
                MiCampo(
                    etiqueta = stringResource(R.string.panel_steps_edit_dialog_label),
                    estado = campoEstado,
                    ejemplo = stringResource(R.string.panel_steps_edit_dialog_placeholder),
                    error = errorText,
                    opcionesDeTeclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            MiBoton(
                texto = stringResource(R.string.panel_steps_edit_dialog_save),
                alPulsar = onConfirm,
                tipo = TipoBoton.Principal,
                estaActivo = stepsText.isNotBlank() && errorText == null,
            )
        },
        dismissButton = {
            MiBoton(
                texto = stringResource(R.string.panel_steps_edit_dialog_cancel),
                alPulsar = onDismiss,
                tipo = TipoBoton.Texto,
            )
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    MiTarjeta(
        modifier = modifier,
        titulo = stringResource(R.string.tdee_card_title),
    ) {
        Text(
            text = proposal.explanation,
            style = tipografia.texto,
            color = colores.texto,
        )
        Text(
            text = proposal.disclaimer,
            style = tipografia.minimo,
            color = colores.textoSecundario,
        )
        Spacer(modifier = Modifier.height(Tokens.espacioBarraRelleno))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiBoton(
                texto = stringResource(R.string.tdee_card_reject_action),
                alPulsar = onRejectProposal,
                tipo = TipoBoton.Texto,
            )
            Spacer(modifier = Modifier.width(Tokens.espacioFila))
            MiBoton(
                texto = stringResource(R.string.tdee_card_accept_action),
                alPulsar = onAcceptProposal,
                tipo = TipoBoton.Principal,
            )
        }
    }
}

@Composable
private fun BackupNoticeCard(
    isNeverDone: Boolean,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MiAvisoEnSitio(
        mensaje = stringResource(
            if (isNeverDone) R.string.backup_notice_never else R.string.backup_notice_overdue,
        ),
        modifier = modifier,
        tipo = TipoAvisoEnSitio.Advertencia,
        textoAccion = stringResource(R.string.backup_notice_action),
        alPulsarAccion = onNavigateToSettings,
    )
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    MiTarjeta(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onManageSupplements),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pill),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = colores.grasa,
                )
                Text(
                    text = stringResource(R.string.supplements_today_card_title),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = stringResource(R.string.supplements_action),
                modifier = Modifier.size(20.dp),
                tint = colores.textoSecundario,
            )
        }

        Spacer(modifier = Modifier.height(Tokens.espacioEntreMacros))

        if (!hasConfiguredSupplements) {
            Text(
                text = stringResource(R.string.supplements_empty_title),
                style = tipografia.secundario,
                color = colores.textoSecundario,
            )
            Spacer(modifier = Modifier.height(Tokens.espacioEntreMacros))
            MiBoton(
                texto = stringResource(R.string.supplements_add_action),
                alPulsar = onManageSupplements,
                tipo = TipoBoton.Secundario,
            )
        } else if (doses.isEmpty()) {
            Text(
                text = stringResource(R.string.supplement_today_empty),
                style = tipografia.secundario,
                color = colores.textoSecundario,
            )
        } else {
            val allTaken = doses.all { it.isTaken }
            if (allTaken) {
                CaloStatusChip(
                    label = stringResource(R.string.supplement_today_all_taken),
                    level = CaloStatusLevel.GOOD,
                    modifier = Modifier.padding(bottom = Tokens.espacioFila),
                )
            }

            doses.forEachIndexed { index, dose ->
                if (index > 0) {
                    HorizontalDivider(
                        color = colores.linea,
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
                            horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
                        ) {
                            Text(
                                text = dose.scheduledTime.toString(),
                                style = tipografia.textoMedio,
                                color = colores.accionSobreSuave,
                            )
                            Text(
                                text = dose.supplement.name,
                                style = tipografia.fila,
                                color = colores.texto,
                            )
                        }
                        Text(
                            text = "${NumberFormatHelper.formatDecimal(dose.supplement.doseAmount)} ${dose.supplement.doseUnit}",
                            style = tipografia.secundario,
                            color = colores.textoSecundario,
                        )
                    }

                    if (dose.isPending) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiBoton(
                                texto = stringResource(R.string.supplement_mark_skipped_action),
                                alPulsar = { onMarkSkipped(dose) },
                                tipo = TipoBoton.Texto,
                            )
                            MiBoton(
                                texto = stringResource(R.string.supplement_mark_taken_action),
                                alPulsar = { onMarkTaken(dose) },
                                tipo = TipoBoton.Secundario,
                            )
                        }
                    } else if (dose.isTaken) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Tokens.radioPildora))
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
                                .clip(RoundedCornerShape(Tokens.radioPildora))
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    if (uiState.isProfileIncomplete) {
        MiTarjeta(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_person),
                    contentDescription = null,
                    tint = colores.accion,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.expenditure_card_incomplete_title),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
            }
            Spacer(modifier = Modifier.height(Tokens.espacioFila))
            Text(
                text = stringResource(R.string.expenditure_card_incomplete_desc),
                style = tipografia.secundario,
                color = colores.textoSecundario,
            )
            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))
            MiBoton(
                texto = stringResource(R.string.expenditure_card_complete_action),
                alPulsar = onNavigateToSettings,
                tipo = TipoBoton.Secundario,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else if (uiState.isWeightMissingForExpenditure) {
        MiTarjeta(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_scale),
                    contentDescription = null,
                    tint = colores.accion,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.expenditure_card_title),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
            }
            Spacer(modifier = Modifier.height(Tokens.espacioFila))
            Text(
                text = stringResource(R.string.expenditure_card_missing_weight_desc),
                style = tipografia.secundario,
                color = colores.textoSecundario,
            )
            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))
            MiBoton(
                texto = stringResource(R.string.expenditure_card_log_weight_action),
                alPulsar = onNavigateToWeight,
                tipo = TipoBoton.Secundario,
                modifier = Modifier.fillMaxWidth(),
            )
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

        MiTarjeta(modifier = modifier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = colores.accion,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.expenditure_card_title),
                            style = tipografia.tituloDeTarjeta,
                            color = colores.texto,
                        )
                        Text(
                            text = stringResource(R.string.expenditure_card_subtitle),
                            style = tipografia.minimo,
                            color = colores.textoSecundario,
                        )
                    }
                }
                Surface(
                    color = colores.tarjetaInterior,
                    contentColor = colores.textoSecundario,
                    shape = RoundedCornerShape(Tokens.radioPildora),
                ) {
                    Text(
                        text = stringResource(R.string.expenditure_card_theoretical_badge),
                        style = tipografia.minimo,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))

            // TDEE comparison block (tarjetaInterior, radioSugerencia)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Tokens.radioSugerencia))
                    .background(colores.tarjetaInterior)
                    .padding(Tokens.espacioDentroDeTarjeta),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.expenditure_comparison_title),
                    style = tipografia.textoMedio,
                    color = colores.accionSobreSuave,
                )
                val tdeeResult = uiState.tdeeCalculationResult
                if (tdeeResult is TdeeCalculationResult.Success) {
                    Text(
                        text = stringResource(
                            R.string.expenditure_comparison_both,
                            NumberFormatHelper.formatDecimal(breakdown.averageDay.totalKcal),
                            NumberFormatHelper.formatDecimal(tdeeResult.tdeeKcal),
                        ),
                        style = tipografia.secundario,
                        color = colores.texto,
                    )
                } else {
                    Text(
                        text = stringResource(
                            R.string.expenditure_comparison_formula_only,
                            NumberFormatHelper.formatDecimal(breakdown.averageDay.totalKcal),
                        ),
                        style = tipografia.secundario,
                        color = colores.texto,
                    )
                    Text(
                        text = stringResource(R.string.expenditure_comparison_insufficient_data),
                        style = tipografia.minimo,
                        color = colores.textoSecundario,
                    )
                    Spacer(modifier = Modifier.height(Tokens.espacioBarraRelleno))
                    MiBoton(
                        texto = stringResource(R.string.expenditure_use_as_initial_target_action),
                        alPulsar = onUseFormulaAsGoalProposal,
                        tipo = TipoBoton.Secundario,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))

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

            Spacer(modifier = Modifier.height(Tokens.espacioDentroDeTarjeta))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Tokens.espacioFila),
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

            Spacer(modifier = Modifier.height(Tokens.espacioEntreMacros))
            HorizontalDivider(color = colores.linea, thickness = 1.dp)
            Spacer(modifier = Modifier.height(Tokens.espacioEntreMacros))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.expenditure_total_label),
                    style = tipografia.tituloDeTarjeta,
                    color = colores.texto,
                )
                Text(
                    text = "${NumberFormatHelper.formatDecimal(currentDay.totalKcal)} kcal",
                    style = tipografia.tituloDeTarjeta,
                    color = colores.accionSobreSuave,
                )
            }

            Spacer(modifier = Modifier.height(Tokens.espacioFila))
            Text(
                text = stringResource(R.string.expenditure_disclaimer),
                style = tipografia.minimo,
                color = colores.textoSecundario,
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
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = tipografia.secundarioMedio,
                color = colores.texto,
            )
            Text(
                text = subtitle,
                style = tipografia.minimo,
                color = colores.textoSecundario,
            )
        }
        Text(
            text = "${NumberFormatHelper.formatDecimal(kcalValue)} kcal",
            style = tipografia.textoMedio,
            color = colores.texto,
        )
    }
}
