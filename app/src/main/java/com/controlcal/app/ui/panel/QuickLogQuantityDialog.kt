package com.controlcal.app.ui.panel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.controlcal.app.R
import com.controlcal.core.nutrition.NumberFormatHelper
import com.controlcal.core.suggest.QuickLogSuggestion
import kotlinx.coroutines.flow.collectLatest
import mi.ui.LocalColores
import mi.ui.LocalTipografia
import mi.ui.MiBoton
import mi.ui.MiCampo
import mi.ui.TipoBoton
import mi.ui.Tokens

@Composable
fun QuickLogQuantityDialog(
    suggestion: QuickLogSuggestion,
    gramsText: String,
    errorText: String?,
    portionKcal: Double,
    portionProtein: Double,
    portionCarbs: Double,
    portionFat: Double,
    isSaving: Boolean = false,
    onGramsChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = LocalColores.current
    val tipografia = LocalTipografia.current
    val campoEstado = rememberTextFieldState(initialText = gramsText)
    val textoActual by rememberUpdatedState(gramsText)
    val alCambiarActual by rememberUpdatedState(onGramsChanged)

    LaunchedEffect(gramsText) {
        if (campoEstado.text.toString() != gramsText) {
            campoEstado.setTextAndPlaceCursorAtEnd(gramsText)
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
                text = stringResource(R.string.daily_panel_edit_quantity_title),
                style = tipografia.tituloDeTarjeta,
                color = colores.texto,
            )
        },
        text = {
            Column(modifier = modifier.fillMaxWidth()) {
                Text(
                    text = suggestion.productName,
                    style = tipografia.fila,
                    color = colores.texto,
                )
                Spacer(modifier = Modifier.height(Tokens.espacioEntreMacros))
                MiCampo(
                    etiqueta = stringResource(R.string.daily_panel_quantity_label),
                    estado = campoEstado,
                    unidad = if (suggestion.isLiquid) "ml" else "g",
                    error = errorText,
                    opcionesDeTeclado = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(Tokens.espacioFila))
                Text(
                    text = stringResource(
                        R.string.confirm_product_portion_preview,
                        NumberFormatHelper.formatDecimal(portionKcal),
                        NumberFormatHelper.formatDecimal(portionProtein),
                        NumberFormatHelper.formatDecimal(portionCarbs),
                        NumberFormatHelper.formatDecimal(portionFat),
                    ),
                    style = tipografia.secundario,
                    color = colores.textoSecundario,
                )
            }
        },
        confirmButton = {
            MiBoton(
                texto = stringResource(R.string.daily_panel_add_action),
                alPulsar = onConfirm,
                tipo = TipoBoton.Principal,
                estaActivo = errorText == null && gramsText.isNotBlank() && !isSaving,
                estaCargando = isSaving,
            )
        },
        dismissButton = {
            MiBoton(
                texto = stringResource(R.string.daily_panel_cancel_action),
                alPulsar = onDismiss,
                tipo = TipoBoton.Texto,
            )
        },
    )
}
