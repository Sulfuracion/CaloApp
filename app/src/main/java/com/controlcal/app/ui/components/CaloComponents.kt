package com.controlcal.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlcal.app.R
import com.controlcal.app.ui.theme.CaloShapes
import com.controlcal.app.ui.theme.CaloSpacing
import com.controlcal.app.ui.theme.CaloTextStyles
import com.controlcal.app.ui.theme.CaloTheme
import com.controlcal.core.nutrition.NumberFormatHelper
import kotlin.math.roundToInt

enum class CaloStatusLevel {
    GOOD,
    FAIR,
    ALERT,
}

/**
 * Standard One UI card: surface background, 26.dp radius, 20.dp padding, zero shadow, zero border.
 * When clickable, scales to 97% on press (100 ms) per CaloApp motion spec.
 */
@Composable
fun CaloCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CaloTheme.colors.surface,
    contentPadding: PaddingValues = PaddingValues(CaloSpacing.Space5),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "caloCardPressScale",
    )

    val cardModifier = modifier
        .fillMaxWidth()
        .scale(scale)
        .clip(CaloShapes.Card)
        .background(containerColor)
        .let { base ->
            if (onClick != null) {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    role = Role.Button,
                    onClick = onClick,
                )
            } else {
                base
            }
        }

    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content,
    )
}

/**
 * Grouped list container in surface with 26.dp radius and no internal padding (rows manage their own padding).
 */
@Composable
fun CaloGroupedCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CaloTheme.colors.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CaloShapes.Card)
            .background(containerColor),
        content = content,
    )
}

/**
 * One UI inset divider starting after a 40.dp leading avatar (68.dp start, 16.dp end).
 */
@Composable
fun CaloInsetDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 68.dp,
    endIndent: Dp = CaloSpacing.Space4,
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startIndent, end = endIndent),
        thickness = 1.dp,
        color = CaloTheme.colors.outline,
    )
}

/**
 * Unified status chip: surface-2 pill, 8.dp status dot, ink text. Never relies on color alone.
 */
@Composable
fun CaloStatusChip(
    label: String,
    level: CaloStatusLevel,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    val dotColor = when (level) {
        CaloStatusLevel.GOOD -> colors.statusGood
        CaloStatusLevel.FAIR -> colors.statusFair
        CaloStatusLevel.ALERT -> colors.statusAlert
    }

    Row(
        modifier = modifier
            .height(28.dp)
            .clip(CaloShapes.Pill)
            .background(colors.surface2)
            .padding(start = 10.dp, end = CaloSpacing.Space3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = CaloTextStyles.Label.copy(fontSize = 13.sp, lineHeight = 16.sp),
            color = colors.ink,
            maxLines = 1,
        )
    }
}

/**
 * Hero Calorie Ring (Canvas): starts at 12 o'clock (-90°), clockwise, rounded stroke cap,
 * 700 ms FastOutSlowInEasing animation, tabular Outfit metric-xl center number.
 */
@Composable
fun CaloCalorieRing(
    consumedKcal: Double,
    targetKcal: Double,
    remainingKcal: Double,
    surplusKcal: Double,
    statusLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 210.dp,
    strokeWidth: Dp = 20.dp,
) {
    val colors = CaloTheme.colors
    val hasTarget = targetKcal > 0.0
    val isOver = hasTarget && surplusKcal > 0.0
    val rawProgress = if (hasTarget) {
        (consumedKcal / targetKcal.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "calorieRingProgress",
    )

    val heroNumber = when {
        !hasTarget -> consumedKcal
        isOver -> surplusKcal
        else -> remainingKcal
    }
    val animatedHeroNumber by animateFloatAsState(
        targetValue = heroNumber.toFloat(),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "calorieRingNumber",
    )

    val arcColor = if (isOver) colors.statusAlert else colors.brand
    val trackColor = colors.surface2

    val topLabel = when {
        !hasTarget -> stringResource(R.string.ds_ring_consumed_label)
        isOver -> stringResource(R.string.ds_ring_over_label)
        else -> stringResource(R.string.ds_ring_remaining_label)
    }
    val bottomLabel = if (hasTarget) {
        stringResource(R.string.ds_ring_of_target, NumberFormatHelper.formatInteger(targetKcal.roundToInt()))
    } else {
        stringResource(R.string.daily_panel_kcal_label)
    }

    val a11yDescription = if (hasTarget) {
        stringResource(
            R.string.ds_ring_accessibility,
            NumberFormatHelper.formatInteger(consumedKcal.roundToInt()),
            NumberFormatHelper.formatInteger(targetKcal.roundToInt()),
            statusLabel,
        )
    } else {
        "${NumberFormatHelper.formatInteger(consumedKcal.roundToInt())} ${stringResource(R.string.daily_panel_kcal_label)}"
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics(mergeDescendants = true) {
                contentDescription = a11yDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                width = this.size.width - strokePx,
                height = this.size.height - strokePx,
            )
            val topLeft = Offset(inset, inset)

            // Full track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active progress arc
            if (animatedProgress > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = topLabel,
                style = CaloTextStyles.Caption.copy(fontSize = 13.sp),
                color = if (isOver) colors.statusAlert else colors.inkMuted,
            )
            Text(
                text = NumberFormatHelper.formatInteger(animatedHeroNumber.roundToInt()),
                style = CaloTextStyles.MetricXl,
                color = colors.ink,
                maxLines = 1,
            )
            Text(
                text = bottomLabel,
                style = CaloTextStyles.Caption.copy(fontSize = 13.sp),
                color = colors.inkMuted,
            )
        }
    }
}

/**
 * Mini ring (40.dp, 5.dp stroke) for 1x1 MetricCard graphics (e.g. Steps / Activity).
 */
@Composable
fun CaloMiniRing(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    strokeWidth: Dp = 5.dp,
) {
    val trackColor = CaloTheme.colors.surface2
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "miniRingProgress",
    )

    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = androidx.compose.ui.geometry.Size(
            width = this.size.width - strokePx,
            height = this.size.height - strokePx,
        )
        val topLeft = Offset(inset, inset)
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        if (animated > 0f) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Macro progress bar per design system:
 * 8.dp pill track (surface-2), category color fill, bold consumed in ink + target in ink-muted.
 * If exceeded, bar stays at 100% and consumed value switches to status-alert.
 */
@Composable
fun CaloMacroBar(
    label: String,
    consumedGrams: Double,
    targetGrams: Double,
    barColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    val hasTarget = targetGrams > 0.0
    val isOver = hasTarget && consumedGrams > targetGrams
    val targetFraction = if (hasTarget) {
        (consumedGrams / targetGrams.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "macroBarProgress",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = CaloTextStyles.Label,
                color = colors.ink,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = if (isOver) colors.statusAlert else colors.ink,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) {
                        append(NumberFormatHelper.formatDecimal(consumedGrams))
                    }
                    withStyle(
                        SpanStyle(
                            color = colors.inkMuted,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ) {
                        if (hasTarget) {
                            append(" / ${NumberFormatHelper.formatDecimal(targetGrams)} g")
                        } else {
                            append(" g")
                        }
                    }
                },
                style = CaloTextStyles.Label,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CaloShapes.Pill)
                .background(colors.surface2),
        ) {
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(8.dp)
                        .clip(CaloShapes.Pill)
                        .background(barColor),
                )
            }
        }
    }
}

/**
 * TopTabs / Segmented pill switcher:
 * surface-2 pill track, 4.dp padding, active tab in surface with ink text, inactive in ink-muted.
 */
@Composable
fun <T> CaloSegmentedTabs(
    options: List<Pair<T, String>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CaloTheme.colors
    Row(
        modifier = modifier
            .clip(CaloShapes.Pill)
            .background(colors.surface2)
            .padding(CaloSpacing.Space1),
        horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.surface else Color.Transparent,
                animationSpec = tween(durationMillis = 200),
                label = "tabBg",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) colors.ink else colors.inkMuted,
                animationSpec = tween(durationMillis = 200),
                label = "tabText",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(CaloShapes.Pill)
                    .background(bgColor)
                    .clickable(role = Role.Tab) { onSelected(value) }
                    .padding(horizontal = CaloSpacing.Space3, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = CaloTextStyles.Label,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Insight card: the single gradient in the design system (135° brand-soft -> surface 75%).
 */
@Composable
fun CaloInsightCard(
    kicker: String,
    @DrawableRes kickerIconRes: Int = R.drawable.ic_lightbulb,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CaloTheme.colors
    val gradient = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to colors.brandSoft,
            0.75f to colors.surface,
            1.0f to colors.surface,
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CaloShapes.Card)
            .background(gradient)
            .padding(CaloSpacing.Space5),
        verticalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(kickerIconRes),
                contentDescription = null,
                tint = colors.brandInk,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = kicker,
                style = CaloTextStyles.Label.copy(fontSize = 13.sp, lineHeight = 16.sp),
                color = colors.brandInk,
            )
        }
        content()
    }
}

/**
 * WaterCard per design system:
 * 8 glass segments (250 ml each = 2.000 ml goal), filled in water color,
 * neutral "-" circle button, water-colored "+" circle button, haptic feedback & 150 ms segment animation.
 */
@Composable
fun CaloWaterCard(
    waterMl: Int,
    onAddWater: () -> Unit,
    onSubtractWater: () -> Unit,
    modifier: Modifier = Modifier,
    glassCount: Int = 8,
    glassVolumeMl: Int = 250,
) {
    val colors = CaloTheme.colors
    val haptic = LocalHapticFeedback.current
    val filledGlasses = (waterMl / glassVolumeMl).coerceIn(0, glassCount)
    val totalGlasses = waterMl / glassVolumeMl

    CaloCard(modifier = modifier) {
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
                    painter = painterResource(R.drawable.ic_water_drop),
                    contentDescription = null,
                    tint = colors.water,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.daily_panel_water_title),
                    style = CaloTextStyles.TitleM,
                    color = colors.ink,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space2),
            ) {
                CaloCircleIconButton(
                    iconRes = R.drawable.ic_remove,
                    contentDescription = stringResource(R.string.ds_water_subtract_desc),
                    containerColor = colors.surface2,
                    contentColor = colors.ink,
                    enabled = waterMl > 0,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSubtractWater()
                    },
                )
                CaloCircleIconButton(
                    iconRes = R.drawable.ic_add,
                    contentDescription = stringResource(R.string.ds_water_add_desc),
                    containerColor = colors.water,
                    contentColor = Color.White,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddWater()
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space3))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val glassShape = RoundedCornerShape(
                topStart = 6.dp,
                topEnd = 6.dp,
                bottomStart = 10.dp,
                bottomEnd = 10.dp,
            )
            for (index in 0 until glassCount) {
                val isFilled = index < filledGlasses
                val segmentColor by animateColorAsState(
                    targetValue = if (isFilled) colors.water else colors.surface2,
                    animationSpec = tween(durationMillis = 150),
                    label = "waterGlass$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(glassShape)
                        .background(segmentColor),
                )
            }
        }

        Spacer(modifier = Modifier.height(CaloSpacing.Space3))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(CaloSpacing.Space1),
        ) {
            Text(
                text = NumberFormatHelper.formatInteger(waterMl),
                style = CaloTextStyles.MetricL,
                color = colors.ink,
            )
            Text(
                text = "ml",
                style = CaloTextStyles.Caption.copy(fontSize = 13.sp),
                color = colors.inkMuted,
                modifier = Modifier.padding(bottom = 5.dp),
            )
            Spacer(modifier = Modifier.width(CaloSpacing.Space2))
            Text(
                text = stringResource(R.string.ds_water_of_target, totalGlasses),
                style = CaloTextStyles.BodyM,
                color = colors.inkMuted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
    }
}

@Composable
fun CaloPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CaloTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CaloShapes.Pill,
        contentPadding = PaddingValues(horizontal = CaloSpacing.Space6, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.brandStrong,
            contentColor = colors.onBrand,
            disabledContainerColor = colors.brandStrong.copy(alpha = 0.38f),
            disabledContentColor = colors.onBrand.copy(alpha = 0.38f),
        ),
        modifier = modifier.heightIn(min = CaloSpacing.Space12),
        content = content,
    )
}

@Composable
fun CaloTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CaloTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CaloShapes.Pill,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = CaloSpacing.Space6, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.brandSoft,
            contentColor = colors.brandInk,
            disabledContainerColor = colors.brandSoft.copy(alpha = 0.38f),
            disabledContentColor = colors.brandInk.copy(alpha = 0.38f),
        ),
        modifier = modifier.heightIn(min = CaloSpacing.Space12),
        content = content,
    )
}

@Composable
fun CaloNeutralButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CaloTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CaloShapes.Pill,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = CaloSpacing.Space6, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.surface2,
            contentColor = colors.ink,
            disabledContainerColor = colors.surface2.copy(alpha = 0.38f),
            disabledContentColor = colors.ink.copy(alpha = 0.38f),
        ),
        modifier = modifier.heightIn(min = CaloSpacing.Space12),
        content = content,
    )
}

@Composable
fun CaloTextActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CaloTheme.colors
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = CaloShapes.Pill,
        contentPadding = PaddingValues(horizontal = CaloSpacing.Space3, vertical = 0.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = colors.brandInk,
            disabledContentColor = colors.brandInk.copy(alpha = 0.38f),
        ),
        modifier = modifier.heightIn(min = CaloSpacing.Space12),
        content = content,
    )
}

/**
 * 40.dp circular icon button with 48.dp touch target for "+" / "-" actions inside cards.
 */
@Composable
fun CaloCircleIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CaloTheme.colors.brandSoft,
    contentColor: Color = CaloTheme.colors.brandInk,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(CaloSpacing.Space12)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = if (enabled) containerColor else containerColor.copy(alpha = 0.38f),
            contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
