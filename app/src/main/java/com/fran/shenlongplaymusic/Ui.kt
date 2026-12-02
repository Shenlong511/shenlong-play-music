package com.fran.shenlongplaymusic

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs

// ---------------------------------------------------------------------------
// Ayudantes de interfaz (v2.8): opción "Multicolor" para los colores de
// tarjetas, fondo, letras y carpetas, y la sombra suave de las tarjetas.
// ---------------------------------------------------------------------------

/**
 * Color "marcador" de la opción Multicolor: no se dibuja tal cual, se
 * detecta con [isMulti] y se cambia por un arcoíris. Se guarda por nombre,
 * como los demás colores.
 */
val MultiColor: Color = Color(1, 2, 3)

fun isMulti(c: Color): Boolean =
    abs(c.red - MultiColor.red) < 0.002f &&
        abs(c.green - MultiColor.green) < 0.002f &&
        abs(c.blue - MultiColor.blue) < 0.002f

private val RainbowStops = listOf(
    Color(0xFFFF1744), Color(0xFFFF9100), Color(0xFFFFEA00),
    Color(0xFF00E676), Color(0xFF00B0FF), Color(0xFF651FFF), Color(0xFFF50057)
)

/** Fondo del color dado; si es Multicolor, un arcoíris con la misma transparencia. */
fun Modifier.fillBg(color: Color, shape: Shape): Modifier =
    if (isMulti(color)) {
        this.background(
            Brush.horizontalGradient(RainbowStops.map { it.copy(alpha = color.alpha) }),
            shape
        )
    } else {
        this.background(color, shape)
    }

/** Tarjeta moderna: esquinas redondeadas, sombra suave y el color elegido. */
fun Modifier.cardSurface(color: Color, shape: Shape = CardShape): Modifier {
    val base = if (color.alpha >= 0.9f) {
        this.shadow(2.dp, shape, clip = false)
    } else {
        this
    }
    return base.fillBg(color, shape)
}

/** Color sólido para iconos: si el color es Multicolor, un morado fijo. */
fun solidTint(c: Color): Color = if (isMulti(c)) Color(0xFF6A1B9A) else c

/** Cambia de tono poco a poco (para letras Multicolor); no hace nada si [active] es false. */
@Composable
fun rememberMultiHue(active: Boolean): Color {
    var hue by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        while (active) {
            delay(140)
            hue = (hue + 5f) % 360f
        }
    }
    return Color.hsv(hue, 0.85f, 0.85f)
}

val CardShape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
