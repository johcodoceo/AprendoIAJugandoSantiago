package cl.triskeledu.aprendoia.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val primaryBlue = Color(0xFF3258E8)
private val strongBlue = Color(0xFF2340B5)

/** Botón principal consistente. La microanimación de presión se comparte entre pantallas. */
@Composable
fun AppPrimaryButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = primaryBlue, contentColor = Color.White,
        disabledContainerColor = Color(0xFFD0DBF9), disabledContentColor = Color(0xFF667695)),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(stiffness = 450f), label = "Pulsación de botón principal")
    Button(onClick = onClick, enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 52.dp).scale(scale),
        shape = RoundedCornerShape(17.dp), colors = colors,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp), content = content)
}

/** Acción secundaria contrastada con microanimación al pulsarla. */
@Composable
fun AppSecondaryButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = Color(0xFFF5F8FF), contentColor = strongBlue,
        disabledContentColor = Color(0xFF8193B2)),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.974f else 1f,
        animationSpec = spring(stiffness = 470f), label = "Pulsación de botón secundario")
    OutlinedButton(onClick = onClick, enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 52.dp).scale(scale),
        shape = RoundedCornerShape(17.dp), colors = colors,
        border = BorderStroke(1.5.dp, if (enabled) Color(0xFFC4D4FC) else Color(0xFFE0E7F4)),
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp), content = content)
}
