package com.fran.shenlongplaymusic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Visualizaciones (v2.6): 20 estilos, todos dibujados con Canvas a 60 fps
// sobre los datos reales de AudioAnalyzer (FFT del audio que sale por la
// bocina). Los primeros cinco siguen el look del reproductor de Windows:
// brillo neón con mezcla aditiva (BlendMode.Plus) sobre fondo oscuro.
// ---------------------------------------------------------------------------

const val DefaultVisualizerStyle = "Espectro de onda"

private const val S_WAVE = DefaultVisualizerStyle
private const val S_LIQUID = "Gradiente líquido"
private const val S_PARTICLES = "Acelerador de partículas"
private const val S_KALEIDO = "Caleidoscopio geométrico"
private const val S_NEBULA = "Flujo de nebulosa"
private const val S_BARS = "Barras neón"
private const val S_SCOPE = "Osciloscopio"
private const val S_CIRCLE = "Círculo pulso"
private const val S_MIRROR = "Espejo"
private const val S_AURORA = "Anillos aurora"
private const val S_VINYL = "Vinilo neón"
private const val S_EQ = "Ecualizador analógico"
private const val S_FIRE = "Fuego"
private const val S_SPECTRO = "Espectrograma"
private const val S_MOUNT = "Montañas"
private const val S_WAVES = "Olas"
private const val S_GALAXY = "Galaxia espiral"
private const val S_WARP = "Viaje estelar"
private const val S_TUNNEL = "Túnel neón"
private const val S_BLOCKS = "Bloques"

val VisualizerStyleOptions: List<Pair<String, String>> = listOf(
    S_WAVE to "Barras de espectro en espejo con degradado azul-naranja y brillo, como en Windows.",
    S_LIQUID to "Manchas y cintas de color fluidas que se mezclan al ritmo.",
    S_PARTICLES to "Partículas que estallan con los graves y se conectan entre sí.",
    S_KALEIDO to "Triángulos neón que giran en simetría de caleidoscopio.",
    S_NEBULA to "Nebulosa de colores a la deriva con estrellas que titilan.",
    S_BARS to "Barras neón con degradado, brillo y marcas de pico.",
    S_SCOPE to "Osciloscopio: la onda real del audio con brillo neón.",
    S_CIRCLE to "Barras en círculo que laten con los graves.",
    S_MIRROR to "Barras espejo, arriba y abajo, con reflejo.",
    S_AURORA to "Anillos de luz que ondulan como una aurora.",
    S_VINYL to "Disco de vinilo que gira con un halo de espectro.",
    S_EQ to "Segmentos verde, amarillo y rojo, como un ecualizador de estudio.",
    S_FIRE to "Llamas que suben con la música, con chispas.",
    S_SPECTRO to "Mapa de calor que baja con el tiempo.",
    S_MOUNT to "Cordilleras en capas que suben y bajan.",
    S_WAVES to "Olas de colores que se mueven con la música.",
    S_GALAXY to "Galaxia de cuatro brazos que gira y late.",
    S_WARP to "Viaje a velocidad luz entre las estrellas.",
    S_TUNNEL to "Túnel de hexágonos que avanza con el ritmo.",
    S_BLOCKS to "Cuadrícula de bloques que se encienden."
) + EXTRA_OPTIONS

internal const val TAU = 6.2831855f

// ---------------------------------------------------------------------------
// Estado de las animaciones (partículas, estrellas, historial...)
// ---------------------------------------------------------------------------

class VizState {
    var aspect = 1.8f
    val extra = VizExtra()

    // Acelerador de partículas (coordenadas: y de -1 a 1, x de -aspect a aspect)
    val pN = 170
    val pX = FloatArray(pN)
    val pY = FloatArray(pN)
    val pVX = FloatArray(pN)
    val pVY = FloatArray(pN)
    val pPX = FloatArray(pN)
    val pPY = FloatArray(pN)
    val pLife = FloatArray(pN)
    val pMax = FloatArray(pN) { 1f }
    val pType = IntArray(pN)
    private var pCur = 0
    private var emitAcc = 0f

    // Viaje estelar
    val wN = 150
    val wX = FloatArray(wN)
    val wY = FloatArray(wN)
    val wZ = FloatArray(wN)
    val wPZ = FloatArray(wN)
    val wType = IntArray(wN)

    // Caleidoscopio
    val kN = 10
    val kA = FloatArray(kN)
    val kR = FloatArray(kN)
    val kS = FloatArray(kN)
    val kSpin = FloatArray(kN)
    val kType = IntArray(kN)

    // Espectrograma
    val hRows = 40
    val hCols = 32
    val hist = Array(hRows) { FloatArray(hCols) }
    private var hTimer = 0f

    var disc = 0f
    var phase = 0f

    private val rnd = java.util.Random(11)
    private var lastBeatCount = 0

    init {
        for (i in 0 until wN) {
            respawnStar(i)
            wZ[i] = 0.1f + rnd.nextFloat() * 0.9f
            wPZ[i] = wZ[i]
        }
        for (i in 0 until kN) {
            kA[i] = pseudo(i, 1) * TAU
            kR[i] = 0.15f + 0.75f * pseudo(i, 2)
            kS[i] = 0.07f + 0.14f * pseudo(i, 3)
            kSpin[i] = pseudo(i, 4) * TAU
            kType[i] = i % 4
        }
    }

    fun sample(x: Float): Float {
        val f = x.coerceIn(0f, 1f) * (AudioAnalyzer.BANDS - 1)
        val i = f.toInt().coerceAtMost(AudioAnalyzer.BANDS - 2)
        val fr = f - i
        return AudioAnalyzer.bands[i] * (1f - fr) + AudioAnalyzer.bands[i + 1] * fr
    }

    fun peak(x: Float): Float {
        val f = x.coerceIn(0f, 1f) * (AudioAnalyzer.BANDS - 1)
        val i = f.toInt().coerceAtMost(AudioAnalyzer.BANDS - 2)
        val fr = f - i
        return AudioAnalyzer.peaks[i] * (1f - fr) + AudioAnalyzer.peaks[i + 1] * fr
    }

    /** Avanza solo la simulación que necesita el estilo elegido. */
    fun step(dt: Float, style: String) {
        val a = AudioAnalyzer
        extra.step(dt, style, aspect)
        when (style) {
            S_PARTICLES -> stepParticles(dt)
            S_WARP -> stepWarp(dt)
            S_KALEIDO -> stepKaleido(dt)
            S_SPECTRO -> stepSpectro(dt)
            S_VINYL -> disc += dt * (if (a.playing) 1.6f + a.energy * 2.2f else 0f)
            S_TUNNEL -> {
                phase += dt * (0.08f + a.energy * 0.5f + a.beat * 0.5f)
                phase %= 1f
            }
        }
        lastBeatCount = a.beatCount
    }

    private fun spawn(speed: Float) {
        val i = pCur
        pCur = (pCur + 1) % pN
        val ang = rnd.nextFloat() * TAU
        val r0 = rnd.nextFloat() * 0.04f
        pX[i] = cos(ang) * r0
        pY[i] = sin(ang) * r0
        pPX[i] = pX[i]
        pPY[i] = pY[i]
        pVX[i] = cos(ang) * speed
        pVY[i] = sin(ang) * speed
        pMax[i] = 1.1f + rnd.nextFloat() * 1.4f
        pLife[i] = pMax[i]
        pType[i] = rnd.nextInt(4)
    }

    private fun stepParticles(dt: Float) {
        val a = AudioAnalyzer
        emitAcc += dt * (18f + 200f * a.energy) * (if (a.playing) 1f else 0.15f)
        while (emitAcc >= 1f) {
            emitAcc -= 1f
            spawn(0.35f + rnd.nextFloat() * 0.9f * (0.6f + a.bass))
        }
        if (a.beatCount != lastBeatCount) {
            for (n in 0 until 26) spawn(0.5f + rnd.nextFloat() * 1.5f)
        }
        val swirl = 0.9f * dt
        val drag = max(0f, 1f - 0.35f * dt)
        for (i in 0 until pN) {
            if (pLife[i] <= 0f) continue
            pPX[i] = pX[i]
            pPY[i] = pY[i]
            val vx = pVX[i]
            val vy = pVY[i]
            pVX[i] = (vx - vy * swirl) * drag
            pVY[i] = (vy + vx * swirl) * drag
            pX[i] += pVX[i] * dt
            pY[i] += pVY[i] * dt
            pLife[i] -= dt
            if (abs(pX[i]) > 3.2f || abs(pY[i]) > 2.2f) pLife[i] = 0f
        }
    }

    private fun respawnStar(i: Int) {
        val ang = rnd.nextFloat() * TAU
        val r = 0.05f + rnd.nextFloat() * 0.6f
        wX[i] = cos(ang) * r
        wY[i] = sin(ang) * r
        wZ[i] = 1f
        wPZ[i] = 1f
        wType[i] = rnd.nextInt(4)
    }

    private fun stepWarp(dt: Float) {
        val a = AudioAnalyzer
        val speed = 0.12f + a.energy * 0.9f + a.beat * 0.7f
        for (i in 0 until wN) {
            wPZ[i] = wZ[i]
            wZ[i] -= speed * dt
            if (wZ[i] < 0.08f) respawnStar(i)
        }
    }

    private fun stepKaleido(dt: Float) {
        val a = AudioAnalyzer
        val boost = 0.4f + a.energy * 2.2f + a.beat * 1.5f
        for (i in 0 until kN) {
            val dir = if (i % 2 == 0) 1f else -1f
            kA[i] += dt * (0.12f + 0.25f * pseudo(i, 5)) * boost * dir
            kSpin[i] += dt * (0.6f + 0.8f * pseudo(i, 6)) * boost * -dir
        }
    }

    private fun stepSpectro(dt: Float) {
        hTimer += dt
        if (hTimer < 0.045f) return
        hTimer = 0f
        val first = hist[0]
        for (i in 0 until hRows - 1) hist[i] = hist[i + 1]
        hist[hRows - 1] = first
        for (c in 0 until hCols) {
            first[c] = (AudioAnalyzer.bands[c * 2] + AudioAnalyzer.bands[c * 2 + 1]) * 0.5f
        }
    }
}

internal fun pseudo(i: Int, salt: Int): Float {
    val r = sin(i * 12.9898f + salt * 78.233f) * 43758.5453f
    return r - floor(r)
}

// ---------------------------------------------------------------------------
// Pantalla: cuadro a cuadro (60 fps)
// ---------------------------------------------------------------------------

@Composable
fun VisualizerBars(
    isPlaying: Boolean,
    style: String = DefaultVisualizerStyle,
    fullscreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val state = remember { VizState() }
    var tick by remember { mutableLongStateOf(0L) }
    val playingNow by rememberUpdatedState(isPlaying)
    val styleNow by rememberUpdatedState(style)

    LaunchedEffect(Unit) {
        AudioAnalyzer.resync()
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                AudioAnalyzer.update(now, playingNow)
                state.step(AudioAnalyzer.dt, styleNow)
                tick = now
            }
        }
    }

    val shape = RoundedCornerShape(if (fullscreen) 0.dp else 12.dp)
    val base = if (fullscreen) modifier.fillMaxSize() else modifier.fillMaxWidth().height(170.dp)
    Canvas(
        modifier = base
            .clip(shape)
            .background(Color(0xFF05050C))
    ) {
        @Suppress("UNUSED_VARIABLE")
        val redraw = tick
        state.aspect = if (size.height > 0f) size.width / size.height else 1.8f
        when (style) {
            S_WAVE -> drawWaveSpectrum(state)
            S_LIQUID -> drawLiquid(state)
            S_PARTICLES -> drawParticles(state)
            S_KALEIDO -> drawKaleido(state)
            S_NEBULA -> drawNebula(state)
            S_BARS -> drawNeonBars(state)
            S_SCOPE -> drawOscilloscope(state)
            S_CIRCLE -> drawCirclePulse(state)
            S_MIRROR -> drawMirror(state)
            S_AURORA -> drawAurora(state)
            S_VINYL -> drawVinyl(state)
            S_EQ -> drawAnalogEq(state)
            S_FIRE -> drawFire(state)
            S_SPECTRO -> drawSpectro(state)
            S_MOUNT -> drawMountains(state)
            S_WAVES -> drawWaves(state)
            S_GALAXY -> drawGalaxy(state)
            S_WARP -> drawWarp(state)
            S_TUNNEL -> drawTunnel(state)
            S_BLOCKS -> drawBlocks(state)
            else -> if (!drawExtraStyle(style, state)) drawWaveSpectrum(state)
        }
    }
}

/**
 * Barra de progreso (v2.6): mientras se arrastra solo se mueve el dedo y
 * el salto se hace UNA vez al soltar. Antes se hacía seekTo en cada pixel
 * del arrastre, y en los videos eso trababa la imagen.
 */
@Composable
fun SeekSlider(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    var settleJob by remember { mutableStateOf<Job?>(null) }
    val frac = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    Slider(
        value = if (dragging) dragValue else frac,
        onValueChange = {
            settleJob?.cancel()
            dragging = true
            dragValue = it
        },
        onValueChangeFinished = {
            if (durationMs > 0) onSeek((dragValue * durationMs).toLong())
            // Se deja el dedo en su lugar un instante, hasta que la
            // posición real llegue, para que la barra no salte atrás.
            settleJob = scope.launch {
                delay(450)
                dragging = false
            }
        },
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Utilidades de dibujo
// ---------------------------------------------------------------------------

internal fun hsv(h: Float, s: Float = 0.85f, v: Float = 1f): Color {
    val hh = ((h % 360f) + 360f) % 360f
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(hh, s, v)))
}

internal fun mix(a: Color, b: Color, t: Float): Color = lerp(a, b, t.coerceIn(0f, 1f))

/** Resplandor suave (mezcla aditiva). */
internal fun DrawScope.glow(c: Offset, r: Float, color: Color, a: Float = 1f) {
    if (r < 1f || a <= 0.01f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = a.coerceIn(0f, 1f)), Color.Transparent),
            center = c,
            radius = r
        ),
        radius = r,
        center = c,
        blendMode = BlendMode.Plus
    )
}

internal fun DrawScope.neonLine(a: Offset, b: Offset, color: Color, width: Float, alpha: Float = 1f) {
    drawLine(
        color = color.copy(alpha = 0.16f * alpha),
        start = a, end = b,
        strokeWidth = width * 4f,
        cap = StrokeCap.Round,
        blendMode = BlendMode.Plus
    )
    drawLine(
        color = color.copy(alpha = 0.85f * alpha),
        start = a, end = b,
        strokeWidth = width,
        cap = StrokeCap.Round,
        blendMode = BlendMode.Plus
    )
}

internal fun DrawScope.neonPath(path: Path, color: Color, width: Float, alpha: Float = 1f) {
    drawPath(
        path = path,
        color = color.copy(alpha = 0.14f * alpha),
        style = Stroke(width = width * 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
    drawPath(
        path = path,
        color = color.copy(alpha = 0.35f * alpha),
        style = Stroke(width = width * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
    drawPath(
        path = path,
        color = color.copy(alpha = 0.95f * alpha),
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
}

// ---------------------------------------------------------------------------
// 1. Espectro de onda (Waveform Spectrum)
// ---------------------------------------------------------------------------

private fun DrawScope.drawWaveSpectrum(s: VizState) {
    val w = size.width
    val h = size.height
    val midY = h / 2f
    val n = 72
    val gap = w * 0.04f
    val span = w - gap * 2f
    val sw = (span / n * 0.42f).coerceAtLeast(2f)
    val colEdge = Color(0xFF2979FF)
    val colMid = Color(0xFFD500F9)
    val colCenter = Color(0xFFFF9100)
    val t = AudioAnalyzer.time

    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, colEdge.copy(alpha = 0.8f), colCenter.copy(alpha = 0.9f),
                colEdge.copy(alpha = 0.8f), Color.Transparent)
        ),
        start = Offset(0f, midY), end = Offset(w, midY),
        strokeWidth = 2.dp.toPx(),
        blendMode = BlendMode.Plus
    )

    val tops = FloatArray(n)
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val d = abs(u - 0.5f) * 2f
        val lvl = s.sample(d.pow(0.9f) * 0.85f)
        val env = 0.35f + 0.65f * (1f - d * 0.75f)
        val hh = (0.03f + lvl * 0.95f * env) * h * 0.46f
        tops[i] = hh
        val x = gap + span * u
        val c = if (d < 0.5f) mix(colCenter, colMid, d * 2f) else mix(colMid, colEdge, (d - 0.5f) * 2f)
        neonLine(Offset(x, midY - hh), Offset(x, midY + hh), c, sw)
        glow(Offset(x, midY - hh), sw * 3f, Color.White, 0.45f * lvl)
        glow(Offset(x, midY + hh), sw * 3f, Color.White, 0.45f * lvl)
    }
    // Curvas envolventes finas
    val up = Path()
    val down = Path()
    for (i in 0 until n) {
        val x = gap + span * i / (n - 1f)
        val y1 = midY - tops[i] * 0.9f
        val y2 = midY + tops[i] * 0.9f
        if (i == 0) {
            up.moveTo(x, y1); down.moveTo(x, y2)
        } else {
            up.lineTo(x, y1); down.lineTo(x, y2)
        }
    }
    neonPath(up, Color(0xFF00E5FF), 1.2.dp.toPx(), 0.55f)
    neonPath(down, colCenter, 1.2.dp.toPx(), 0.45f)
    // Onda suave que cruza el centro
    val wv = Path()
    for (j in 0..60) {
        val u = j / 60f
        val y = midY + sin(u * TAU * 2.2f + t * 2f) * h * 0.05f * (0.4f + AudioAnalyzer.bass * 2f)
        if (j == 0) wv.moveTo(w * u, y) else wv.lineTo(w * u, y)
    }
    neonPath(wv, Color(0xFFE040FB), 1.dp.toPx(), 0.5f)
}

// ---------------------------------------------------------------------------
// 2. Gradiente líquido (Liquid Gradient)
// ---------------------------------------------------------------------------

private val LIQ = listOf(
    Color(0xFFFF2BD6), Color(0xFF00E5FF), Color(0xFFFFE600), Color(0xFF7C4DFF),
    Color(0xFF2979FF), Color(0xFFFF6D00), Color(0xFF00E676)
)

private fun DrawScope.drawLiquid(s: VizState) {
    val w = size.width
    val h = size.height
    val m = min(w, h)
    val t = AudioAnalyzer.time
    drawRect(
        brush = Brush.radialGradient(
            listOf(Color(0xFF1B0A3A), Color(0xFF05020F)),
            center = center,
            radius = max(w, h) * 0.8f
        )
    )
    for (i in LIQ.indices) {
        val lvl = s.sample(i / (LIQ.size - 1f))
        val cx = w * (0.5f + 0.40f * sin(t * (0.31f + 0.07f * i) + i * 1.9f))
        val cy = h * (0.5f + 0.38f * cos(t * (0.27f + 0.05f * i) + i * 2.4f))
        val r = m * (0.42f + 0.30f * lvl + 0.12f * AudioAnalyzer.beat)
        glow(Offset(cx, cy), r, LIQ[i], 0.55f + 0.35f * lvl)
    }
    // Cintas que fluyen
    for (k in 0 until 4) {
        val path = Path()
        val steps = 28
        for (j in 0..steps) {
            val u = j / steps.toFloat()
            val y = h * (0.18f + 0.22f * k) +
                sin(u * TAU * (1.1f + 0.35f * k) + t * (0.9f + 0.25f * k) + k * 1.7f) *
                h * (0.10f + 0.22f * AudioAnalyzer.mid) +
                sin(u * TAU * 2.7f - t * 1.3f) * h * 0.04f
            if (j == 0) path.moveTo(w * u, y) else path.lineTo(w * u, y)
        }
        val col = LIQ[(k * 2 + 1) % LIQ.size]
        drawPath(
            path = path,
            color = col.copy(alpha = 0.28f),
            style = Stroke(width = m * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            blendMode = BlendMode.Plus
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.30f),
            style = Stroke(width = m * 0.012f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            blendMode = BlendMode.Plus
        )
    }
    // Chispas
    for (i in 0 until 36) {
        val px = (pseudo(i, 1) * w + sin(t * 0.4f + i) * 18.dp.toPx())
        val py = (pseudo(i, 2) * h + cos(t * 0.35f + i * 1.3f) * 18.dp.toPx())
        val lvl = s.sample(pseudo(i, 3))
        glow(Offset(px, py), (3f + 7f * lvl).dp.toPx(), Color.White, 0.35f + 0.5f * lvl)
    }
}

// ---------------------------------------------------------------------------
// 3. Acelerador de partículas (Particle Accelerator)
// ---------------------------------------------------------------------------

private val PART = listOf(Color(0xFFFF3D3D), Color(0xFFFFFFFF), Color(0xFF4FC3F7), Color(0xFFFF8A65))

private fun DrawScope.drawParticles(s: VizState) {
    val sc = size.height / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    glow(center, sc * (0.5f + 0.4f * a.bass + 0.3f * a.beat), Color(0xFF3D5AFE), 0.5f)
    glow(center, sc * 0.25f * (1f + a.beat), Color(0xFFFF1744), 0.55f)

    // Líneas entre partículas cercanas
    val live = IntArray(56)
    var nLive = 0
    for (i in 0 until s.pN) {
        if (s.pLife[i] > 0f && nLive < live.size) {
            live[nLive++] = i
        }
    }
    for (x in 0 until nLive) {
        for (y in x + 1 until nLive) {
            val i = live[x]
            val j = live[y]
            val dx = s.pX[i] - s.pX[j]
            val dy = s.pY[i] - s.pY[j]
            val d2 = dx * dx + dy * dy
            if (d2 < 0.12f) {
                val al = (1f - d2 / 0.12f) * 0.55f *
                    min(s.pLife[i] / s.pMax[i], s.pLife[j] / s.pMax[j])
                drawLine(
                    color = Color(0xFFFF8A80).copy(alpha = al),
                    start = Offset(cx + s.pX[i] * sc, cy + s.pY[i] * sc),
                    end = Offset(cx + s.pX[j] * sc, cy + s.pY[j] * sc),
                    strokeWidth = 1f * dp,
                    blendMode = BlendMode.Plus
                )
            }
        }
    }
    // Partículas con estela
    for (i in 0 until s.pN) {
        if (s.pLife[i] <= 0f) continue
        val al = (s.pLife[i] / s.pMax[i]).coerceIn(0f, 1f)
        val col = PART[s.pType[i]]
        val head = Offset(cx + s.pX[i] * sc, cy + s.pY[i] * sc)
        val tail = Offset(cx + s.pPX[i] * sc, cy + s.pPY[i] * sc)
        drawLine(
            color = col.copy(alpha = 0.75f * al),
            start = tail, end = head,
            strokeWidth = 1.4f * dp,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        glow(head, (4f + 8f * a.energy) * dp, col, 0.7f * al)
        drawCircle(Color.White.copy(alpha = al), 1.2f * dp, head)
    }
}

// ---------------------------------------------------------------------------
// 4. Caleidoscopio geométrico (Geometric Kaleidoscope)
// ---------------------------------------------------------------------------

private val KAL = listOf(Color(0xFF39FF14), Color(0xFFFFEA00), Color(0xFFFF2BD6), Color(0xFF00E5FF))

private fun DrawScope.drawKaleido(s: VizState) {
    val sc = size.height / 2f
    val t = AudioAnalyzer.time
    val a = AudioAnalyzer
    glow(center, sc * (0.4f + 0.3f * a.bass), Color(0xFF7C4DFF), 0.25f)
    val sectors = 6
    for (k in 0 until sectors) {
        rotate(degrees = k * (360f / sectors) + t * 6f, pivot = center) {
            for (i in 0 until s.kN) {
                val lvl = s.sample(i / (s.kN - 1f))
                val r = (s.kR[i] + 0.08f * sin(t * 0.7f + i)) * sc
                val ang = s.kA[i]
                val p = Offset(center.x + cos(ang) * r, center.y + sin(ang) * r)
                val tri = s.kS[i] * sc * (1f + 0.8f * lvl + 0.6f * a.beat)
                val path = Path()
                for (j in 0 until 3) {
                    val va = s.kSpin[i] + j * TAU / 3f
                    val vx = p.x + cos(va) * tri
                    val vy = p.y + sin(va) * tri
                    if (j == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
                }
                path.close()
                neonPath(path, KAL[s.kType[i]], 1.6.dp.toPx(), 0.6f + 0.4f * lvl)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Flujo de nebulosa (Nebula Flow)
// ---------------------------------------------------------------------------

private fun DrawScope.drawNebula(s: VizState) {
    val w = size.width
    val h = size.height
    val t = AudioAnalyzer.time
    val dp = 1.dp.toPx()
    drawRect(
        brush = Brush.radialGradient(
            listOf(Color(0xFF160A33), Color(0xFF03030A)),
            center = center,
            radius = max(w, h) * 0.75f
        )
    )
    val cPurple = Color(0xFF7C4DFF)
    val cBlue = Color(0xFF2979FF)
    val cOrange = Color(0xFFFF8F00)
    val puffs = 70
    for (i in 0 until puffs) {
        val u = i / (puffs - 1f)
        val x = w * (u * 1.2f - 0.1f + 0.03f * sin(t * 0.2f + i))
        val y = h * (0.55f + 0.22f * sin(u * TAU * 1.1f + t * 0.15f + 1f) +
            (pseudo(i, 1) - 0.5f) * 0.35f)
        val lvl = s.sample(u)
        val r = h * (0.18f + 0.22f * pseudo(i, 2)) * (1f + 0.25f * AudioAnalyzer.bass + 0.3f * lvl)
        val col = if (u < 0.5f) mix(cPurple, cBlue, u * 2f) else mix(cBlue, cOrange, (u - 0.5f) * 2f)
        glow(Offset(x, y), r, col, 0.10f + 0.12f * lvl)
    }
    // Estrellas
    for (i in 0 until 120) {
        val x = (pseudo(i, 3) * w + t * (2f + 3f * pseudo(i, 4)) * dp) % w
        val y = h * pseudo(i, 5)
        val tw = 0.5f + 0.5f * sin(t * (1f + 3f * pseudo(i, 7)) + i)
        val r = (0.6f + 1.4f * pseudo(i, 6)) * dp * (1f + AudioAnalyzer.treble * 0.8f)
        drawCircle(Color.White.copy(alpha = 0.15f + tw * 0.65f), r, Offset(x, y))
    }
    for (i in 0 until 8) {
        val x = pseudo(i + 200, 3) * w
        val y = pseudo(i + 200, 5) * h
        val tw = 0.5f + 0.5f * sin(t * 1.5f + i * 2f)
        glow(Offset(x, y), (8f + 10f * tw + 14f * AudioAnalyzer.treble) * dp, Color(0xFFB3E5FC), 0.6f)
    }
}

// ---------------------------------------------------------------------------
// 6. Barras neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawNeonBars(s: VizState) {
    val w = size.width
    val h = size.height
    val n = 40
    val bw = w / n
    val dp = 1.dp.toPx()
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val lvl = s.sample(u)
        val bh = max(lvl * h * 0.88f, 3f * dp)
        val x = i * bw + bw * 0.12f
        val top = hsv(200f + 160f * u)
        val bottom = hsv(200f + 160f * u, 0.9f, 0.45f)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(top, bottom), startY = h - bh, endY = h),
            topLeft = Offset(x, h - bh),
            size = Size(bw * 0.76f, bh),
            cornerRadius = CornerRadius(bw * 0.2f, bw * 0.2f)
        )
        glow(Offset(x + bw * 0.38f, h - bh), bw * 1.3f, top, 0.5f * lvl)
        val ph = s.peak(u) * h * 0.88f
        drawRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(x, h - ph - 3f * dp),
            size = Size(bw * 0.76f, 2f * dp)
        )
    }
}

// ---------------------------------------------------------------------------
// 7. Osciloscopio
// ---------------------------------------------------------------------------

private fun DrawScope.drawOscilloscope(s: VizState) {
    val w = size.width
    val h = size.height
    val mid = h / 2f
    val amp = h * 0.42f
    val m = AudioAnalyzer.WAVE_N
    for (g in 1..3) {
        val y = h * g / 4f
        drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, y), Offset(w, y), 1f)
    }
    val p1 = Path()
    val p2 = Path()
    for (j in 0 until m) {
        val x = w * j / (m - 1f)
        val y1 = mid - AudioAnalyzer.wave[j] * amp
        val y2 = mid - AudioAnalyzer.wave[(j + m / 4) % m] * amp * 0.6f
        if (j == 0) {
            p1.moveTo(x, y1); p2.moveTo(x, y2)
        } else {
            p1.lineTo(x, y1); p2.lineTo(x, y2)
        }
    }
    neonPath(p2, Color(0xFFE040FB), 1.5.dp.toPx(), 0.5f)
    neonPath(p1, mix(Color(0xFF00E5FF), Color(0xFF69F0AE), AudioAnalyzer.bass), 2.dp.toPx())
}

// ---------------------------------------------------------------------------
// 8. Círculo pulso
// ---------------------------------------------------------------------------

private fun DrawScope.drawCirclePulse(s: VizState) {
    val r = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val base = r * 0.30f + r * 0.06f * a.beat
    val maxLen = r * 0.62f
    val n = 96
    val rot = a.time * 0.25f
    glow(center, base * 1.8f, Color(0xFF651FFF), 0.35f + 0.3f * a.bass)
    for (i in 0 until n) {
        val u = i / n.toFloat()
        val idx = if (u < 0.5f) u * 2f else (1f - u) * 2f
        val lvl = s.sample(idx)
        val ang = rot + u * TAU - PI.toFloat() / 2f
        val dir = Offset(cos(ang), sin(ang))
        val len = lvl * maxLen + 2.dp.toPx()
        neonLine(
            center + dir * base,
            center + dir * (base + len),
            hsv(idx * 300f + a.time * 20f),
            r * 0.022f
        )
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = base,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )
}

// ---------------------------------------------------------------------------
// 9. Espejo
// ---------------------------------------------------------------------------

private fun DrawScope.drawMirror(s: VizState) {
    val w = size.width
    val h = size.height
    val midY = h / 2f
    val n = 48
    val bw = w / n
    val dp = 1.dp.toPx()
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val lvl = s.sample(u)
        val hh = max(lvl * h * 0.46f, 2f * dp)
        val x = i * bw + bw * 0.14f
        val c = hsv(180f + 170f * u)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(c, c.copy(alpha = 0.15f)), startY = midY - hh, endY = midY),
            topLeft = Offset(x, midY - hh),
            size = Size(bw * 0.72f, hh),
            cornerRadius = CornerRadius(2f * dp, 2f * dp)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(c.copy(alpha = 0.45f), Color.Transparent), startY = midY, endY = midY + hh),
            topLeft = Offset(x, midY),
            size = Size(bw * 0.72f, hh),
            cornerRadius = CornerRadius(2f * dp, 2f * dp)
        )
        drawCircle(c, 2.5f * dp, Offset(x + bw * 0.36f, midY - hh))
        glow(Offset(x + bw * 0.36f, midY - hh), bw * 1.2f, c, 0.5f * lvl)
    }
    drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, midY), Offset(w, midY), 1.dp.toPx())
}

// ---------------------------------------------------------------------------
// 10. Anillos aurora
// ---------------------------------------------------------------------------

private fun DrawScope.drawAurora(s: VizState) {
    val r = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val m = 120
    for (k in 0 until 5) {
        val r0 = r * (0.22f + 0.13f * k)
        val amp = r * 0.10f * (1f + 0.4f * a.beat)
        val path = Path()
        for (j in 0..m) {
            val th = j / m.toFloat() * TAU
            var frac = (j / m.toFloat() + k * 0.17f + a.time * 0.03f) % 1f
            if (frac < 0f) frac += 1f
            val v = abs(2f * frac - 1f)
            val rr = r0 + s.sample(v) * amp + sin(th * 3f + a.time * (0.6f + 0.2f * k)) * r * 0.01f
            val x = center.x + cos(th) * rr
            val y = center.y + sin(th) * rr
            if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        neonPath(path, hsv(140f + k * 38f + a.time * 8f), 2.2.dp.toPx(), 0.9f)
    }
    glow(center, r * 0.25f, Color(0xFF00E5FF), 0.3f + 0.4f * a.bass)
}

// ---------------------------------------------------------------------------
// 11. Vinilo neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawVinyl(s: VizState) {
    val r = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dr = r * 0.46f
    val dp = 1.dp.toPx()
    // Halo de espectro alrededor
    val n = 64
    for (i in 0 until n) {
        val u = i / n.toFloat()
        val idx = if (u < 0.5f) u * 2f else (1f - u) * 2f
        val lvl = s.sample(idx)
        val ang = u * TAU - PI.toFloat() / 2f
        val dir = Offset(cos(ang), sin(ang))
        neonLine(
            center + dir * (dr * 1.14f),
            center + dir * (dr * 1.14f + lvl * r * 0.36f + 1.5f * dp),
            hsv(280f + idx * 120f),
            r * 0.018f,
            0.9f
        )
    }
    drawCircle(Color(0xFF111118), dr, center)
    for (g in 1..4) {
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = dr * g / 5f + dr * 0.1f,
            center = center,
            style = Stroke(width = 1f * dp)
        )
    }
    rotate(degrees = s.disc * 57.29578f, pivot = center) {
        drawArc(
            color = Color.White.copy(alpha = 0.10f),
            startAngle = -20f, sweepAngle = 40f, useCenter = true,
            topLeft = Offset(center.x - dr, center.y - dr),
            size = Size(dr * 2f, dr * 2f)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.10f),
            startAngle = 160f, sweepAngle = 40f, useCenter = true,
            topLeft = Offset(center.x - dr, center.y - dr),
            size = Size(dr * 2f, dr * 2f)
        )
        drawCircle(Color.White, 2.5f * dp, Offset(center.x + dr * 0.13f, center.y))
    }
    val ring = hsv(a.time * 30f + 280f)
    drawCircle(
        color = ring,
        radius = dr * (1.03f + 0.05f * a.bass),
        center = center,
        style = Stroke(width = 4f * dp),
        blendMode = BlendMode.Plus
    )
    glow(center, dr * 1.4f, ring, 0.25f + 0.3f * a.beat)
    drawCircle(hsv(a.time * 30f + 330f, 0.8f, 0.95f), dr * 0.26f, center)
    drawCircle(Color(0xFF05050C), 3f * dp, center)
}

// ---------------------------------------------------------------------------
// 12. Ecualizador analógico
// ---------------------------------------------------------------------------

private fun DrawScope.drawAnalogEq(s: VizState) {
    val w = size.width
    val h = size.height
    val cols = 24
    val rows = 16
    val cw = w / cols
    val ch = h / rows
    val gap = 2.dp.toPx()
    for (c in 0 until cols) {
        val u = c / (cols - 1f)
        val lit = (s.sample(u) * rows).toInt().coerceIn(0, rows)
        val pk = (s.peak(u) * rows).toInt().coerceIn(0, rows - 1)
        for (r in 0 until rows) {
            val col = if (r < rows * 0.6f) Color(0xFF00E676)
            else if (r < rows * 0.85f) Color(0xFFFFEA00)
            else Color(0xFFFF1744)
            val on = r < lit || r == pk
            drawRoundRect(
                color = col.copy(alpha = if (on) 1f else 0.10f),
                topLeft = Offset(c * cw + gap / 2f, h - (r + 1) * ch + gap / 2f),
                size = Size(cw - gap, ch - gap),
                cornerRadius = CornerRadius(1.5f, 1.5f)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 13. Fuego
// ---------------------------------------------------------------------------

private fun DrawScope.drawFire(s: VizState) {
    val w = size.width
    val h = size.height
    val t = AudioAnalyzer.time
    val n = 56
    val bw = w / n
    glow(Offset(w / 2f, h), w * 0.6f, Color(0xFFFF3D00), 0.25f + 0.35f * AudioAnalyzer.energy)
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val lvl = s.sample(u)
        val flick = 0.88f + 0.12f * sin(t * 11f + i * 1.7f)
        val bh = max(lvl * h * 0.92f * flick, 4f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFFD50000)),
                startY = h - bh, endY = h
            ),
            topLeft = Offset(i * bw - bw * 0.1f, h - bh),
            size = Size(bw * 1.2f, bh),
            cornerRadius = CornerRadius(bw * 0.5f, bw * 0.5f),
            blendMode = BlendMode.Plus
        )
    }
    // Chispas
    for (i in 0 until 24) {
        val sp = 0.4f + 0.8f * pseudo(i, 1)
        val rise = (t * 0.25f * sp + pseudo(i, 2)) % 1f
        val x = w * pseudo(i, 3) + sin(t + i) * 10.dp.toPx()
        val y = h - rise * h
        glow(Offset(x, y), (2f + 4f * pseudo(i, 4)).dp.toPx() * 2f, Color(0xFFFFAB40),
            (1f - rise) * (0.3f + AudioAnalyzer.energy))
    }
}

// ---------------------------------------------------------------------------
// 14. Espectrograma
// ---------------------------------------------------------------------------

private val HEAT = listOf(
    Color(0xFF05051A), Color(0xFF1A237E), Color(0xFF7B1FA2), Color(0xFFFF6D00), Color(0xFFFFF59D)
)

private fun heat(v: Float): Color {
    val x = v.coerceIn(0f, 1f) * (HEAT.size - 1)
    val i = x.toInt().coerceAtMost(HEAT.size - 2)
    return mix(HEAT[i], HEAT[i + 1], x - i)
}

private fun DrawScope.drawSpectro(s: VizState) {
    val cw = size.width / s.hCols
    val ch = size.height / s.hRows
    for (r in 0 until s.hRows) {
        val row = s.hist[r]
        for (c in 0 until s.hCols) {
            drawRect(
                color = heat(row[c]),
                topLeft = Offset(c * cw, r * ch),
                size = Size(cw + 0.8f, ch + 0.8f)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 15. Montañas
// ---------------------------------------------------------------------------

private fun DrawScope.drawMountains(s: VizState) {
    val w = size.width
    val h = size.height
    val t = AudioAnalyzer.time
    glow(Offset(w * 0.5f, h * 0.45f), h * (0.9f + 0.2f * AudioAnalyzer.bass), Color(0xFFFF4081), 0.45f)
    for (i in 0 until 30) {
        val tw = 0.4f + 0.6f * (0.5f + 0.5f * sin(t * 1.3f + i))
        drawCircle(Color.White.copy(alpha = 0.6f * tw), 1.dp.toPx(),
            Offset(pseudo(i, 1) * w, pseudo(i, 2) * h * 0.5f))
    }
    val colors = listOf(Color(0xFF3949AB), Color(0xFF7E57C2), Color(0xFFD81B60))
    for (k in 0 until 3) {
        val baseY = h * (0.52f + 0.17f * k)
        val amp = h * (0.40f - 0.07f * k)
        val path = Path()
        path.moveTo(0f, h)
        val steps = 40
        for (j in 0..steps) {
            val u = j / steps.toFloat()
            val lvl = s.sample(((u + k * 0.31f) % 1f))
            val y = baseY - (0.18f + lvl * 0.82f) * amp + sin(u * (5f + 2f * k) + k) * h * 0.03f
            path.lineTo(w * u, y)
        }
        path.lineTo(w, h)
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(colors[k].copy(alpha = 0.95f), colors[k].copy(alpha = 0.25f)),
                startY = baseY - amp, endY = h
            )
        )
        val edge = Path()
        for (j in 0..steps) {
            val u = j / steps.toFloat()
            val lvl = s.sample(((u + k * 0.31f) % 1f))
            val y = baseY - (0.18f + lvl * 0.82f) * amp + sin(u * (5f + 2f * k) + k) * h * 0.03f
            if (j == 0) edge.moveTo(w * u, y) else edge.lineTo(w * u, y)
        }
        neonPath(edge, colors[k].copy(alpha = 1f), 1.2.dp.toPx(), 0.7f)
    }
}

// ---------------------------------------------------------------------------
// 16. Olas
// ---------------------------------------------------------------------------

private fun DrawScope.drawWaves(s: VizState) {
    val w = size.width
    val h = size.height
    val t = AudioAnalyzer.time
    val colors = listOf(
        Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFF7C4DFF), Color(0xFFD500F9), Color(0xFFFF4081)
    )
    for (k in 0 until 5) {
        val lvl = s.sample(k / 4f * 0.8f)
        val baseY = h * (0.35f + 0.12f * k)
        val amp = h * (0.05f + 0.18f * lvl)
        val top = Path()
        val fill = Path()
        fill.moveTo(0f, h)
        val steps = 40
        for (j in 0..steps) {
            val u = j / steps.toFloat()
            val y = baseY +
                sin(u * TAU * (1.2f + 0.4f * k) + t * (0.8f + 0.3f * k) + k) * amp +
                sin(u * TAU * 3.1f + t * 1.7f) * amp * 0.35f
            fill.lineTo(w * u, y)
            if (j == 0) top.moveTo(0f, y) else top.lineTo(w * u, y)
        }
        fill.lineTo(w, h)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(colors[k].copy(alpha = 0.40f), colors[k].copy(alpha = 0.05f)),
                startY = baseY - amp, endY = h
            ),
            blendMode = BlendMode.Plus
        )
        neonPath(top, colors[k], 1.5.dp.toPx(), 0.8f)
    }
}

// ---------------------------------------------------------------------------
// 17. Galaxia espiral
// ---------------------------------------------------------------------------

private fun DrawScope.drawGalaxy(s: VizState) {
    val r = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val xs = (size.width / size.height).coerceAtMost(2.2f) * 0.75f + 0.25f
    val n = 240
    val maxR = r * 0.95f
    for (i in 0 until n) {
        val arm = i % 4
        val frac = ((i / 4) + 1) / (n / 4f)
        val rad = maxR * frac * (0.75f + 0.25f * a.bass) + (pseudo(i, 2) - 0.5f) * maxR * 0.05f
        val th = arm * TAU / 4f + frac * 4.5f + a.time * 0.12f * (1.6f - frac) +
            (pseudo(i, 1) - 0.5f) * 0.35f
        val pos = Offset(center.x + cos(th) * rad * xs, center.y + sin(th) * rad * 0.62f)
        val lvl = s.sample(frac)
        val col = if (frac < 0.5f) mix(Color(0xFFFFE082), Color(0xFFFF2BD6), frac * 2f)
        else mix(Color(0xFFFF2BD6), Color(0xFF40C4FF), (frac - 0.5f) * 2f)
        val sz = (0.8f + 2.2f * pseudo(i, 3)) * dp * (1f + lvl)
        drawCircle(col.copy(alpha = 0.5f + 0.5f * lvl), sz, pos, blendMode = BlendMode.Plus)
        if (i % 5 == 0) glow(pos, sz * 5f, col, 0.35f)
    }
    glow(center, r * (0.25f + 0.2f * a.bass + 0.15f * a.beat), Color(0xFFFFE0B2), 0.8f)
}

// ---------------------------------------------------------------------------
// 18. Viaje estelar
// ---------------------------------------------------------------------------

private val WARP = listOf(Color(0xFFFFFFFF), Color(0xFF80D8FF), Color(0xFFFF80AB), Color(0xFFB388FF))

private fun DrawScope.drawWarp(s: VizState) {
    val sc = size.height / 2f * 0.55f
    val dp = 1.dp.toPx()
    glow(center, sc * (0.5f + 0.5f * AudioAnalyzer.beat), Color(0xFF3D5AFE), 0.25f)
    for (i in 0 until s.wN) {
        val z = s.wZ[i]
        val pz = s.wPZ[i]
        val head = Offset(center.x + s.wX[i] / z * sc, center.y + s.wY[i] / z * sc)
        val tail = Offset(center.x + s.wX[i] / pz * sc, center.y + s.wY[i] / pz * sc)
        val al = (1f - z).coerceIn(0f, 1f).pow(0.8f)
        val col = WARP[s.wType[i]]
        drawLine(
            color = col.copy(alpha = al),
            start = tail, end = head,
            strokeWidth = (0.8f + (1f - z) * 3f) * dp,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        if (z < 0.4f) glow(head, (3f + 6f * (1f - z)) * dp, col, 0.5f * al)
    }
}

// ---------------------------------------------------------------------------
// 19. Túnel neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawTunnel(s: VizState) {
    val r = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val rings = 16
    glow(center, r * (0.3f + 0.3f * a.beat), Color(0xFFD500F9), 0.4f)
    for (i in 0 until rings) {
        val z = (i / rings.toFloat() + s.phase) % 1f
        val scale = z * z * 1.6f
        val rad = r * 0.05f + scale * r * 1.1f
        val rot = z * 1.2f + a.time * 0.3f
        val lvl = s.sample(i / rings.toFloat())
        val path = Path()
        for (j in 0..6) {
            val ang = rot + j * TAU / 6f
            val x = center.x + cos(ang) * rad * (1f + 0.12f * lvl)
            val y = center.y + sin(ang) * rad * (1f + 0.12f * lvl)
            if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val alpha = sin(z * PI.toFloat()).coerceIn(0f, 1f)
        neonPath(path, hsv(a.time * 25f + z * 220f), (1f + z * 5f).dp.toPx() * 0.6f, alpha)
    }
}

// ---------------------------------------------------------------------------
// 20. Bloques
// ---------------------------------------------------------------------------

private fun DrawScope.drawBlocks(s: VizState) {
    val w = size.width
    val h = size.height
    val cols = 16
    val rows = 9
    val cw = w / cols
    val ch = h / rows
    val gap = 3.dp.toPx()
    for (c in 0 until cols) {
        val lvl = s.sample(c / (cols - 1f))
        val lit = (lvl * rows).toInt().coerceIn(0, rows)
        for (r in 0 until rows) {
            val on = r < lit
            val col = mix(Color(0xFF00E5FF), Color(0xFFFF2BD6), r / (rows - 1f))
            val tl = Offset(c * cw + gap, h - (r + 1) * ch + gap)
            val sz = Size(cw - gap * 2f, ch - gap * 2f)
            drawRoundRect(
                color = if (on) col else Color.White.copy(alpha = 0.07f),
                topLeft = tl,
                size = sz,
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            if (on) glow(Offset(tl.x + sz.width / 2f, tl.y + sz.height / 2f), cw * 0.8f, col, 0.25f)
        }
    }
}
