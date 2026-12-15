package com.controlcal.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mi.ui.LocalColores
import mi.ui.LocalMovimientoReducido
import mi.ui.LocalTipografia
import mi.ui.PestanaNavegacion
import mi.ui.Tokens

/**
 * Barra de navegación inferior flotante con píldora deslizante entre pestañas,
 * iconos y etiquetas compactos como MiBarraDeNavegacion, usando tokens de mi:ui.
 */
@Composable
fun AnimatedBottomNavBar(
    pestanas: List<PestanaNavegacion>,
    activaId: String,
    alSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier,
    aplicarMargenSistema: Boolean = true,
) {
    if (pestanas.isEmpty()) return

    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val movimientoReducido = LocalMovimientoReducido.current
    val pillShape = RoundedCornerShape(Tokens.radioPildora)
    val selectedIndex = pestanas.indexOfFirst { it.id == activaId }.coerceAtLeast(0)

    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (movimientoReducido) {
            snap()
        } else {
            spring(
                dampingRatio = 0.80f,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "bottomNavIndicatorIndex",
    )

    val outerModifier = modifier
        .fillMaxWidth()
        .let { if (aplicarMargenSistema) it.navigationBarsPadding() else it }
        .padding(
            start = Tokens.espacioBarraMargen,
            end = Tokens.espacioBarraMargen,
            bottom = Tokens.espacioBarraMargen,
        )

    val innerPadding = 6.dp
    val tabSpacing = 4.dp
    val slotHeight = Tokens.medidaPestana
    val density = LocalDensity.current
    val liftPx = with(density) { 1.dp.toPx() }

    Box(
        modifier = outerModifier,
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 352.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = Tokens.espacioTarjeta,
                    shape = pillShape,
                    ambientColor = Tokens.fondoOscuro.copy(alpha = colores.opacidadVelo),
                    spotColor = Tokens.fondoOscuro.copy(alpha = colores.opacidadVelo),
                )
                .background(color = colores.barra, shape = pillShape)
                .border(width = Tokens.medidaMarcoDeFoco, color = colores.barraBorde, shape = pillShape)
                .padding(innerPadding)
                .selectableGroup(),
        ) {
            val count = pestanas.size
            val tabWidth = ((maxWidth - tabSpacing * (count - 1)) / count).coerceAtLeast(0.dp)
            val stepPx = with(density) { (tabWidth + tabSpacing).toPx() }

            // Píldora activa deslizante (sin línea inferior)
            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .height(slotHeight)
                    .graphicsLayer {
                        translationX = animatedIndex * stepPx
                    }
                    .clip(pillShape)
                    .background(colores.accionSuave),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tabSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pestanas.forEach { pestana ->
                    val estaActiva = pestana.id == activaId
                    val tint by animateColorAsState(
                        targetValue = if (estaActiva) colores.accionSobreSuave else colores.textoSecundario,
                        animationSpec = if (movimientoReducido) snap() else tween(durationMillis = 240),
                        label = "tabTint_${pestana.id}",
                    )
                    val iconProgress by animateFloatAsState(
                        targetValue = if (estaActiva) 1f else 0f,
                        animationSpec = if (movimientoReducido) {
                            snap()
                        } else {
                            spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium,
                            )
                        },
                        label = "tabIconScale_${pestana.id}",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(slotHeight)
                            .clip(pillShape)
                            .selectable(
                                selected = estaActiva,
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { alSeleccionar(pestana.id) },
                            )
                            .semantics { contentDescription = pestana.etiqueta }
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                val scale = 1f + 0.08f * iconProgress
                                scaleX = scale
                                scaleY = scale
                                translationY = -liftPx * iconProgress
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            pestana.icono(tint)
                        }
                        Text(
                            text = pestana.etiqueta,
                            style = tipografia.pestana,
                            color = tint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
