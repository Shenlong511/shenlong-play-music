package com.fran.shenlongplaymusic

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Visualizaciones 21 a 50 (v2.7): 30 estilos más, con mucho neón y figuras
// geométricas (hexágonos, polígonos, fractales, cubos y esferas en 3D,
// curvas de Lissajous...). Usan los mismos datos del AudioAnalyzer y los
// mismos ayudantes de dibujo que Visualizers.kt.
// ---------------------------------------------------------------------------

private const val X_HEX = "Hexágonos neón"
private const val X_SQUARES = "Cuadrados concéntricos"
private const val X_TRIS = "Mosaico de triángulos"
private const val X_SIERP = "Triángulo fractal"
private const val X_STAR = "Estrellas giratorias"
private const val X_CUBE = "Cubo neón 3D"
private const val X_SPHERE = "Esfera de puntos"
private const val X_TORUS = "Toroide 3D"
private const val X_LISSA = "Lissajous"
private const val X_SPIRO = "Espirógrafo"
private const val X_ROSE = "Rosa polar"
private const val X_DIAMONDS = "Lluvia de diamantes"
private const val X_POLYS = "Polígonos giratorios"
private const val X_LASERS = "Láseres"
private const val X_SYNTH = "Synthwave"
private const val X_LIGHT = "Relámpagos"
private const val X_RAIN = "Lluvia neón"
private const val X_RIPPLE = "Ondas expansivas"
private const val X_ECG = "Electrocardiograma"
private const val X_FIREWORK = "Fuegos artificiales"
private const val X_COMETS = "Cometas"
private const val X_BUBBLES = "Burbujas de luz"
private const val X_SUN = "Sol neón"
private const val X_CURTAINS = "Cortinas aurora"
private const val X_CONSTEL = "Constelación"
private const val X_PILLS = "Píldoras"
private const val X_HELIX = "Doble hélice"
private const val X_RADAR = "Radar"
private const val X_SNOW = "Copo de nieve neón"
private const val X_INFINITY = "Infinito neón"

internal val EXTRA_OPTIONS: List<Pair<String, String>> = listOf(
    X_HEX to "Panal de hexágonos que se encienden con el espectro.",
    X_SQUARES to "Cuadrados neón anidados que giran en sentidos opuestos.",
    X_TRIS to "Mosaico de triángulos que sube como un ecualizador.",
    X_SIERP to "Triángulo de Sierpinski que late con los graves.",
    X_STAR to "Tres estrellas de neón girando una dentro de otra.",
    X_CUBE to "Dos cubos de alambre en 3D que giran y se agrandan con el ritmo.",
    X_SPHERE to "Esfera de puntos en 3D que se deforma con el espectro.",
    X_TORUS to "Anillo 3D de puntos de colores que gira.",
    X_LISSA to "Curvas de Lissajous de neón que bailan.",
    X_SPIRO to "Espirógrafo de neón que cambia con los agudos.",
    X_ROSE to "Rosas polares de neón que laten.",
    X_DIAMONDS to "Diamantes de neón que caen con la música.",
    X_POLYS to "Polígonos de 3 a 10 lados que giran anidados.",
    X_LASERS to "Rayos láser que barren como en un concierto.",
    X_SYNTH to "Sol, montañas y rejilla al estilo synthwave de los 80.",
    X_LIGHT to "Bola de plasma y rayos que caen con cada golpe.",
    X_RAIN to "Lluvia de trazos de neón cuyo largo sigue al espectro.",
    X_RIPPLE to "Ondas que se expanden desde el centro con cada golpe.",
    X_ECG to "Línea de electrocardiograma que late con los graves.",
    X_FIREWORK to "Fuegos artificiales que estallan con cada golpe.",
    X_COMETS to "Cometas con estela orbitando en el centro.",
    X_BUBBLES to "Burbujas luminosas que suben, grandes con los graves.",
    X_SUN to "Sol con rayos largos y cortos que giran.",
    X_CURTAINS to "Cortinas de aurora boreal verdes y violetas.",
    X_CONSTEL to "Estrellas unidas por líneas que se mueven.",
    X_PILLS to "Píldoras de neón con marca de pico flotante.",
    X_HELIX to "Doble hélice con peldaños, como un ADN de luz.",
    X_RADAR to "Radar con barrido y puntos que se encienden.",
    X_SNOW to "Copo de nieve simétrico que crece con los graves.",
    X_INFINITY to "Símbolo de infinito con estela de colores."
)

// ---------------------------------------------------------------------------
// Estado de las animaciones de estos estilos
// ---------------------------------------------------------------------------

class VizExtra {
    var phA = 0f
    var phB = 0f
    var rotA = 0f
    var rotB = 0f

    // Ondas expansivas
    val rN = 8
    val rAge = FloatArray(rN) { -1f }
    val rHue = FloatArray(rN)
    private var rCur = 0

    // Relámpagos
    val bN = 3
    val bLife = FloatArray(bN)
    val bSeed = IntArray(bN)
    private var bCur = 0

    // Fuegos artificiales
    val fN = 160
    val fX = FloatArray(fN)
    val fY = FloatArray(fN)
    val fVX = FloatArray(fN)
    val fVY = FloatArray(fN)
    val fLife = FloatArray(fN)
    val fMax = FloatArray(fN) { 1f }
    val fHue = FloatArray(fN)
    private var fCur = 0

    // Electrocardiograma
    val eN = 150
    val ecg = FloatArray(eN)
    private var eTimer = 0f
    private var eSeq = 99

    private val rnd = java.util.Random(23)
    private var lastBeat = 0

    fun step(dt: Float, style: String, aspect: Float) {
        val a = AudioAnalyzer
        phA += dt * (0.25f + 0.9f * a.energy + 0.6f * a.beat)
        phB += dt * (0.10f + 0.5f * a.bass + 0.3f * a.beat)
        rotA += dt * (0.25f + 0.9f * a.energy)
        rotB += dt * (0.40f + 1.1f * a.bass + 0.5f * a.beat)
        phA %= 1000f
        phB %= 1000f
        rotA %= 6.2831855f * 50f
        rotB %= 6.2831855f * 50f
        val beatNow = a.beatCount != lastBeat
        lastBeat = a.beatCount
        when (style) {
            X_RIPPLE -> {
                for (i in 0 until rN) if (rAge[i] >= 0f) {
                    rAge[i] += dt * 0.9f
                    if (rAge[i] > 1.1f) rAge[i] = -1f
                }
                if (beatNow) {
                    rAge[rCur] = 0f
                    rHue[rCur] = 170f + rnd.nextFloat() * 190f
                    rCur = (rCur + 1) % rN
                }
            }
            X_LIGHT -> {
                for (i in 0 until bN) if (bLife[i] > 0f) bLife[i] -= dt
                if (beatNow) {
                    bLife[bCur] = 0.3f
                    bSeed[bCur] = rnd.nextInt(100000)
                    bCur = (bCur + 1) % bN
                }
            }
            X_FIREWORK -> stepFireworks(dt, beatNow, aspect)
            X_ECG -> stepEcg(dt, beatNow)
        }
    }

    private fun stepFireworks(dt: Float, beatNow: Boolean, aspect: Float) {
        if (beatNow) {
            val bx = (rnd.nextFloat() * 2f - 1f) * aspect * 0.75f
            val by = -0.75f + rnd.nextFloat() * 0.9f
            val hue = rnd.nextFloat() * 360f
            for (n in 0 until 24) {
                val i = fCur
                fCur = (fCur + 1) % fN
                val ang = rnd.nextFloat() * 6.2831855f
                val sp = 0.25f + rnd.nextFloat() * 0.65f
                fX[i] = bx
                fY[i] = by
                fVX[i] = cos(ang) * sp
                fVY[i] = sin(ang) * sp
                fMax[i] = 1.0f + rnd.nextFloat() * 0.7f
                fLife[i] = fMax[i]
                fHue[i] = hue + rnd.nextFloat() * 40f
            }
        }
        val drag = max(0f, 1f - 1.2f * dt)
        for (i in 0 until fN) {
            if (fLife[i] <= 0f) continue
            fVY[i] += 0.55f * dt
            fVX[i] *= drag
            fVY[i] *= drag
            fX[i] += fVX[i] * dt
            fY[i] += fVY[i] * dt
            fLife[i] -= dt
        }
    }

    private fun stepEcg(dt: Float, beatNow: Boolean) {
        if (beatNow) eSeq = 0
        eTimer += dt
        while (eTimer >= 0.02f) {
            eTimer -= 0.02f
            val v = if (eSeq < ECG_TEMPLATE.size) {
                val x = ECG_TEMPLATE[eSeq] * (0.6f + AudioAnalyzer.bass)
                eSeq++
                x
            } else {
                (AudioAnalyzer.wave[(eN + eSeq++) % AudioAnalyzer.WAVE_N]) * 0.08f * AudioAnalyzer.energy
            }
            System.arraycopy(ecg, 1, ecg, 0, eN - 1)
            ecg[eN - 1] = v
            if (eSeq > 100000) eSeq = ECG_TEMPLATE.size
        }
    }
}

private val EXTRA_NAMES: Set<String> by lazy { EXTRA_OPTIONS.map { it.first }.toSet() }

private val ECG_TEMPLATE =floatArrayOf(
    0f, 0.08f, 0.15f, 0.08f, 0f, -0.12f, 1f, -0.55f, 0.1f, 0f, 0.1f, 0.25f, 0.32f, 0.2f, 0.08f, 0f
)

// ---------------------------------------------------------------------------
// Entrada: dibuja el estilo si es uno de estos 30
// ---------------------------------------------------------------------------

internal fun DrawScope.drawExtraStyle(style: String, s: VizState): Boolean {
    // Evita bucles gigantes y gradientes de radio 0 con un lienzo vacío.
    if (size.minDimension < 2f && style in EXTRA_NAMES) return true
    when (style) {
        X_HEX -> drawHex(s)
        X_SQUARES -> drawSquares(s)
        X_TRIS -> drawTriMosaic(s)
        X_SIERP -> drawSierpinski(s)
        X_STAR -> drawStars(s)
        X_CUBE -> drawCube(s)
        X_SPHERE -> drawSphere(s)
        X_TORUS -> drawTorus(s)
        X_LISSA -> drawLissajous(s)
        X_SPIRO -> drawSpiro(s)
        X_ROSE -> drawRose(s)
        X_DIAMONDS -> drawDiamonds(s)
        X_POLYS -> drawPolys(s)
        X_LASERS -> drawLasers(s)
        X_SYNTH -> drawSynth(s)
        X_LIGHT -> drawLightning(s)
        X_RAIN -> drawNeonRain(s)
        X_RIPPLE -> drawRipples(s)
        X_ECG -> drawEcg(s)
        X_FIREWORK -> drawFireworks(s)
        X_COMETS -> drawComets(s)
        X_BUBBLES -> drawBubbles(s)
        X_SUN -> drawSun(s)
        X_CURTAINS -> drawCurtains(s)
        X_CONSTEL -> drawConstellation(s)
        X_PILLS -> drawPills(s)
        X_HELIX -> drawHelix(s)
        X_RADAR -> drawRadar(s)
        X_SNOW -> drawSnowflake(s)
        X_INFINITY -> drawInfinity(s)
        else -> return false
    }
    return true
}

// ---------------------------------------------------------------------------
// Ayudantes
// ---------------------------------------------------------------------------

private const val QPI = 0.7853982f
private const val HPI = 1.5707964f

private fun polyPath(cx: Float, cy: Float, r: Float, sides: Int, rot: Float): Path {
    val p = Path()
    for (i in 0 until sides) {
        val ang = rot + i * TAU / sides
        val x = cx + cos(ang) * r
        val y = cy + sin(ang) * r
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

/** Proyecta un punto 3D: gira en Y (ay) y en X (ax); out = x, y, profundidad. */
private fun proj3(
    x: Float, y: Float, z: Float,
    ax: Float, ay: Float,
    cx: Float, cy: Float, sc: Float,
    out: FloatArray
) {
    val x1 = x * cos(ay) + z * sin(ay)
    val z1 = -x * sin(ay) + z * cos(ay)
    val y2 = y * cos(ax) - z1 * sin(ax)
    val z2 = y * sin(ax) + z1 * cos(ax)
    val f = 3.5f / (3.5f - z2)
    out[0] = cx + x1 * f * sc
    out[1] = cy + y2 * f * sc
    out[2] = z2
}

// ---------------------------------------------------------------------------
// 21. Hexágonos neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawHex(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    val hr = min(w, h) * 0.17f
    val dx = hr * 1.5f
    val dy = hr * 1.7320508f
    val cols = (w / dx).toInt() + 2
    val rows = (h / dy).toInt() + 2
    for (c in -1 until cols) {
        for (r in -1 until rows) {
            val cx = c * dx + hr
            val cy = r * dy + (if ((c and 1) == 0) 0f else dy / 2f)
            val u = (cx / w).coerceIn(0f, 1f)
            val wave = 0.5f + 0.5f * sin(t * 1.4f + cx * 0.012f + cy * 0.01f)
            val lvl = (s.sample(u) * (0.55f + 0.45f * wave) + a.beat * 0.15f).coerceIn(0f, 1f)
            val col = hsv(190f + 170f * u + t * 15f)
            val path = polyPath(cx, cy, hr * 0.9f, 6, 0f)
            if (lvl > 0.35f) {
                neonPath(path, col, 1.4f * dp, 0.4f + 0.6f * lvl)
                glow(Offset(cx, cy), hr * 1.2f, col, lvl * 0.45f)
            } else {
                drawPath(path, col.copy(alpha = 0.18f), style = Stroke(1f * dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 22. Cuadrados concéntricos
// ---------------------------------------------------------------------------

private fun DrawScope.drawSquares(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    val n = 12
    glow(center, r0 * 0.3f * (1f + a.beat), Color(0xFFFF2BD6), 0.4f)
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val lvl = s.sample(u)
        val r = r0 * (0.14f + 0.075f * i) * (1f + 0.30f * lvl)
        val dir = if (i % 2 == 0) 1f else -1f
        val rot = dir * (t * 0.25f * (1f + 0.08f * i) + a.bass * 0.4f) + i * 0.12f
        val path = polyPath(center.x, center.y, r * 1.4142f, 4, rot + QPI)
        neonPath(path, hsv(300f - 220f * u + t * 10f), 1.5f * dp, 0.35f + 0.65f * lvl)
    }
}

// ---------------------------------------------------------------------------
// 23. Mosaico de triángulos
// ---------------------------------------------------------------------------

private fun DrawScope.drawTriMosaic(s: VizState) {
    val w = size.width
    val h = size.height
    val dp = 1.dp.toPx()
    val cols = 12
    val cw = w / cols
    val ch = cw * 0.8660254f
    val rows = ceil(h / ch).toInt().coerceAtLeast(1)
    for (r in 0 until rows) {
        val fromBottom = rows - 1 - r
        val thr = fromBottom / rows.toFloat()
        for (c in 0 until cols) {
            val lvl = s.sample((c + 0.5f) / cols)
            val on = lvl > thr
            val col = hsv(200f + 150f * thr)
            val x0 = c * cw
            val y0 = r * ch
            val up = Path()
            up.moveTo(x0, y0 + ch)
            up.lineTo(x0 + cw, y0 + ch)
            up.lineTo(x0 + cw / 2f, y0)
            up.close()
            val down = Path()
            down.moveTo(x0 + cw / 2f, y0)
            down.lineTo(x0 + cw * 1.5f, y0)
            down.lineTo(x0 + cw, y0 + ch)
            down.close()
            if (on) {
                drawPath(up, col.copy(alpha = 0.55f))
                drawPath(down, col.copy(alpha = 0.30f))
                drawPath(up, col, style = Stroke(1.2f * dp), blendMode = BlendMode.Plus)
                if (lvl - thr < 1.5f / rows) {
                    glow(Offset(x0 + cw / 2f, y0 + ch * 0.6f), cw * 0.9f, col, 0.45f)
                }
            } else {
                drawPath(up, col.copy(alpha = 0.10f), style = Stroke(1f * dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 24. Triángulo fractal (Sierpinski)
// ---------------------------------------------------------------------------

private fun addSierp(
    p: Path,
    ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float,
    depth: Int
) {
    if (depth == 0) {
        p.moveTo(ax, ay)
        p.lineTo(bx, by)
        p.lineTo(cx, cy)
        p.close()
        return
    }
    val abx = (ax + bx) / 2f
    val aby = (ay + by) / 2f
    val bcx = (bx + cx) / 2f
    val bcy = (by + cy) / 2f
    val cax = (cx + ax) / 2f
    val cay = (cy + ay) / 2f
    addSierp(p, ax, ay, abx, aby, cax, cay, depth - 1)
    addSierp(p, abx, aby, bx, by, bcx, bcy, depth - 1)
    addSierp(p, cax, cay, bcx, bcy, cx, cy, depth - 1)
}

private fun DrawScope.drawSierpinski(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    glow(center, r0 * (0.6f + 0.4f * a.bass), Color(0xFF651FFF), 0.35f)
    for (k in 0 until 2) {
        val r = r0 * (if (k == 0) 0.95f else 0.5f) * (1f + 0.08f * a.beat + 0.10f * a.bass)
        val rot = (if (k == 0) 1f else -1.7f) * t * 0.25f - HPI
        val p = Path()
        val vx = FloatArray(3)
        val vy = FloatArray(3)
        for (i in 0 until 3) {
            vx[i] = center.x + cos(rot + i * TAU / 3f) * r
            vy[i] = center.y + sin(rot + i * TAU / 3f) * r
        }
        addSierp(p, vx[0], vy[0], vx[1], vy[1], vx[2], vy[2], if (k == 0) 4 else 3)
        neonPath(p, hsv(a.time * 20f + k * 140f + 180f), 1.3f * dp, 0.9f)
    }
}

// ---------------------------------------------------------------------------
// 25. Estrellas giratorias
// ---------------------------------------------------------------------------

private val STAR_N = intArrayOf(5, 7, 9)
private val STAR_S = intArrayOf(2, 3, 4)

private fun DrawScope.drawStars(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    for (k in 0 until 3) {
        val n = STAR_N[k]
        val step = STAR_S[k]
        val lvl = s.sample(0.15f + k * 0.3f)
        val r = r0 * (0.35f + 0.22f * k) * (1f + 0.25f * lvl + 0.1f * a.beat)
        val rot = t * (0.3f - 0.2f * k) * (if (k % 2 == 0) 1f else -1f)
        val path = Path()
        for (i in 0..n) {
            val idx = (i * step) % n
            val ang = rot + idx * TAU / n - HPI
            val x = center.x + cos(ang) * r
            val y = center.y + sin(ang) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        neonPath(path, hsv(300f - 100f * k + t * 20f), 1.8f * dp, 0.9f)
        glow(center, r * 0.5f, hsv(300f - 100f * k), 0.12f + 0.2f * lvl)
    }
}

// ---------------------------------------------------------------------------
// 26. Cubo neón 3D
// ---------------------------------------------------------------------------

private fun cubePoints(
    k: Float, ax: Float, ay: Float, cx: Float, cy: Float, sc: Float,
    px: FloatArray, py: FloatArray, pz: FloatArray
) {
    val out = FloatArray(3)
    for (i in 0 until 8) {
        val x = (if ((i and 1) == 0) -1f else 1f) * k
        val y = (if ((i and 2) == 0) -1f else 1f) * k
        val z = (if ((i and 4) == 0) -1f else 1f) * k
        proj3(x, y, z, ax, ay, cx, cy, sc, out)
        px[i] = out[0]
        py[i] = out[1]
        pz[i] = out[2]
    }
}

private fun DrawScope.drawCube(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val e = s.extra
    val dp = 1.dp.toPx()
    val sc = r0 * 0.42f * (1f + 0.35f * a.bass + 0.1f * a.beat)
    val ox = FloatArray(8)
    val oy = FloatArray(8)
    val oz = FloatArray(8)
    val ix = FloatArray(8)
    val iy = FloatArray(8)
    val iz = FloatArray(8)
    cubePoints(1f, e.rotA * 0.7f, e.rotB * 0.8f, center.x, center.y, sc, ox, oy, oz)
    cubePoints(0.5f, -e.rotA * 0.9f, -e.rotB * 1.1f, center.x, center.y, sc, ix, iy, iz)
    glow(center, r0 * 0.5f, Color(0xFF7C4DFF), 0.25f + 0.3f * a.bass)
    for (i in 0 until 8) {
        // Aristas
        for (bit in intArrayOf(1, 2, 4)) {
            val j = i or bit
            if (j > i) {
                val d = ((oz[i] + oz[j]) / 2f + 1.5f) / 3f
                neonLine(
                    Offset(ox[i], oy[i]), Offset(ox[j], oy[j]),
                    Color(0xFF00E5FF), 2f * dp, 0.4f + 0.6f * d.coerceIn(0f, 1f)
                )
                neonLine(
                    Offset(ix[i], iy[i]), Offset(ix[j], iy[j]),
                    Color(0xFFFF2BD6), 1.6f * dp, 0.5f
                )
            }
        }
        // Unión entre los dos cubos y vértices con brillo
        drawLine(
            color = Color(0xFFFFEA00).copy(alpha = 0.3f),
            start = Offset(ox[i], oy[i]), end = Offset(ix[i], iy[i]),
            strokeWidth = 1f * dp, blendMode = BlendMode.Plus
        )
        glow(Offset(ox[i], oy[i]), 7f * dp, Color.White, 0.5f)
    }
}

// ---------------------------------------------------------------------------
// 27. Esfera de puntos
// ---------------------------------------------------------------------------

private fun DrawScope.drawSphere(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val e = s.extra
    val dp = 1.dp.toPx()
    val out = FloatArray(3)
    val n = 240
    val sc = r0 * 0.42f
    for (i in 0 until n) {
        val y = 1f - 2f * (i + 0.5f) / n
        val rr = sqrt(max(0f, 1f - y * y))
        val th = 2.3999631f * i
        val u = (y + 1f) / 2f
        val lvl = s.sample(u)
        val k = 1f + 0.45f * lvl + 0.1f * a.beat
        proj3(cos(th) * rr * k, y * k, sin(th) * rr * k, 0.35f, e.rotB * 0.6f, center.x, center.y, sc, out)
        val depth = ((out[2] + 1.6f) / 3.2f).coerceIn(0f, 1f)
        val col = hsv(190f + 140f * u + a.time * 20f)
        val sz = (1.2f + 2.2f * lvl) * dp * (0.6f + 0.8f * depth)
        val pos = Offset(out[0], out[1])
        drawCircle(col.copy(alpha = 0.3f + 0.7f * depth), sz, pos, blendMode = BlendMode.Plus)
        if (lvl > 0.5f && depth > 0.5f) glow(pos, sz * 4f, col, 0.35f)
    }
}

// ---------------------------------------------------------------------------
// 28. Toroide 3D
// ---------------------------------------------------------------------------

private fun DrawScope.drawTorus(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val e = s.extra
    val dp = 1.dp.toPx()
    val out = FloatArray(3)
    val nT = 44
    val nP = 10
    val sc = r0 * 0.36f
    for (i in 0 until nT) {
        val th = i * TAU / nT
        val u = if (i < nT / 2) i * 2f / nT else (nT - i) * 2f / nT
        val lvl = s.sample(u)
        for (j in 0 until nP) {
            val ph = j * TAU / nP + a.time * 0.5f
            val rr = 0.38f * (1f + 0.7f * lvl)
            val ring = 1f + rr * cos(ph)
            proj3(ring * cos(th), rr * sin(ph), ring * sin(th), 0.9f + e.rotA * 0.1f, e.rotB * 0.5f,
                center.x, center.y, sc, out)
            val depth = ((out[2] + 1.8f) / 3.6f).coerceIn(0f, 1f)
            val col = hsv(th * 57.29578f + a.time * 25f)
            val sz = (1.2f + 1.8f * lvl) * dp * (0.6f + 0.8f * depth)
            drawCircle(col.copy(alpha = 0.25f + 0.75f * depth), sz, Offset(out[0], out[1]),
                blendMode = BlendMode.Plus)
        }
    }
    glow(center, r0 * 0.3f, Color(0xFFD500F9), 0.2f + 0.3f * a.beat)
}

// ---------------------------------------------------------------------------
// 29. Lissajous
// ---------------------------------------------------------------------------

private fun DrawScope.drawLissajous(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val n = 360
    val ax = w * 0.4f * (0.75f + 0.25f * a.bass)
    val ay = h * 0.4f * (0.75f + 0.25f * a.mid)
    val d = a.time * 0.5f
    val p1 = Path()
    val p2 = Path()
    for (i in 0..n) {
        val u = i * TAU / n
        val x1 = center.x + ax * sin(3f * u + d)
        val y1 = center.y + ay * sin(2f * u)
        val x2 = center.x + ax * 0.7f * sin(5f * u + d * 0.7f)
        val y2 = center.y + ay * 0.7f * sin(4f * u)
        if (i == 0) {
            p1.moveTo(x1, y1)
            p2.moveTo(x2, y2)
        } else {
            p1.lineTo(x1, y1)
            p2.lineTo(x2, y2)
        }
    }
    neonPath(p2, Color(0xFFFF2BD6), 1.6f * dp, 0.7f)
    neonPath(p1, Color(0xFF00E5FF), 2f * dp, 0.95f)
}

// ---------------------------------------------------------------------------
// 30. Espirógrafo
// ---------------------------------------------------------------------------

private fun DrawScope.drawSpiro(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val rot = a.time * 0.2f
    for (layer in 0 until 2) {
        val big = 5f
        val small = if (layer == 0) 3f else 2f
        val d = 2.5f + 2f * a.treble + (if (layer == 0) 0f else 1f)
        val turns = if (layer == 0) 3f else 2f
        val scale = r0 * 0.9f / (big - small + d)
        val n = 480
        val path = Path()
        for (i in 0..n) {
            val u = i * TAU * turns / n
            val x = (big - small) * cos(u) + d * cos((big - small) / small * u)
            val y = (big - small) * sin(u) - d * sin((big - small) / small * u)
            val rx = x * cos(rot) - y * sin(rot)
            val ry = x * sin(rot) + y * cos(rot)
            if (i == 0) path.moveTo(center.x + rx * scale, center.y + ry * scale)
            else path.lineTo(center.x + rx * scale, center.y + ry * scale)
        }
        neonPath(path, if (layer == 0) Color(0xFF69F0AE) else Color(0xFFFF4081), 1.5f * dp, 0.9f)
    }
}

// ---------------------------------------------------------------------------
// 31. Rosa polar
// ---------------------------------------------------------------------------

private fun DrawScope.drawRose(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val rot = a.time * 0.3f
    val ks = intArrayOf(5, 3)
    for (layer in 0 until 2) {
        val k = ks[layer]
        val amp = r0 * (if (layer == 0) 0.9f else 0.6f) * (0.8f + 0.2f * a.bass + 0.1f * a.beat)
        val n = 400
        val path = Path()
        for (i in 0..n) {
            val th = i * TAU / n
            val rr = cos(k * th) * amp
            val ang = th + rot * (if (layer == 0) 1f else -1.4f)
            val x = center.x + cos(ang) * rr
            val y = center.y + sin(ang) * rr
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        neonPath(path, if (layer == 0) Color(0xFFFF2BD6) else Color(0xFF00E5FF), 1.8f * dp, 0.9f)
    }
}

// ---------------------------------------------------------------------------
// 32. Lluvia de diamantes
// ---------------------------------------------------------------------------

private fun DrawScope.drawDiamonds(s: VizState) {
    val w = size.width
    val h = size.height
    val dp = 1.dp.toPx()
    val fall = s.extra.phA
    for (i in 0 until 30) {
        val u = pseudo(i, 1)
        val x = u * w
        val sp = 0.5f + pseudo(i, 2)
        val yy = (fall * sp * 0.4f + pseudo(i, 3)) % 1f
        val y = yy * (h + 60f * dp) - 30f * dp
        val lvl = s.sample(u)
        val sz = (6f + 14f * lvl) * dp
        val path = Path()
        path.moveTo(x, y - sz)
        path.lineTo(x + sz * 0.6f, y)
        path.lineTo(x, y + sz)
        path.lineTo(x - sz * 0.6f, y)
        path.close()
        neonPath(path, hsv(180f + 200f * u), 1.4f * dp, 0.4f + 0.6f * lvl)
    }
}

// ---------------------------------------------------------------------------
// 33. Polígonos giratorios
// ---------------------------------------------------------------------------

private fun DrawScope.drawPolys(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    for (i in 0 until 8) {
        val u = i / 7f
        val lvl = s.sample(u)
        val r = r0 * (0.18f + 0.1f * i) * (1f + 0.25f * lvl)
        val rot = (if (i % 2 == 0) 1f else -1f) * t * (0.2f + 0.05f * i)
        neonPath(polyPath(center.x, center.y, r, 3 + i, rot), hsv(i * 40f + t * 20f), 1.6f * dp,
            0.4f + 0.6f * lvl)
    }
    glow(center, r0 * 0.25f * (1f + a.beat), Color.White, 0.3f)
}

// ---------------------------------------------------------------------------
// 34. Láseres
// ---------------------------------------------------------------------------

private fun DrawScope.drawLasers(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    val sets = 3
    for (k in 0 until sets) {
        val ox = if (k == 0) w / 2f else if (k == 1) 0f else w
        val oy = if (k == 0) h * 1.02f else -h * 0.02f
        val beams = if (k == 0) 11 else 6
        for (i in 0 until beams) {
            val u = i / (beams - 1f)
            val sweep = sin(t * 0.9f + i * 0.7f + k) * 0.18f * (0.5f + a.mid)
            val ang = if (k == 0) -HPI + (-1.2f + 2.4f * u) * 0.9f + sweep
            else (if (k == 1) 0.15f + 1.1f * u + sweep else 3.0f - 1.1f * u - sweep)
            val len = max(w, h) * 2f
            val end = Offset(ox + cos(ang) * len, oy + sin(ang) * len)
            val lvl = s.sample(u)
            val col = hsv(120f + 200f * u + k * 40f)
            drawLine(
                brush = Brush.linearGradient(
                    listOf(col.copy(alpha = 0.9f * (0.3f + 0.7f * lvl)), Color.Transparent),
                    start = Offset(ox, oy), end = end
                ),
                start = Offset(ox, oy), end = end,
                strokeWidth = (1.5f + 3f * lvl) * dp,
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
        }
        glow(Offset(ox, oy), 30f * dp * (1f + a.beat), Color.White, 0.5f)
    }
}

// ---------------------------------------------------------------------------
// 35. Synthwave
// ---------------------------------------------------------------------------

private fun DrawScope.drawSynth(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val hy = h * 0.55f
    val bg = Color(0xFF0B0221)
    drawRect(
        brush = Brush.verticalGradient(
            listOf(bg, Color(0xFF3A0CA3), Color(0xFFFF2BD6)), startY = 0f, endY = hy
        ),
        size = Size(w, hy)
    )
    // Sol en franjas
    val sr = min(w, h) * 0.32f * (1f + 0.06f * a.bass)
    val scx = w / 2f
    val scy = hy - sr * 0.15f
    val bands = 8
    for (k in 0 until bands) {
        val top = scy - sr + k * (2f * sr / bands)
        val full = 2f * sr / bands
        val hk = if (k < 3) full else full * (1f - (k - 2) * 0.15f)
        clipRect(scx - sr, top, scx + sr, min(top + hk, hy)) {
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFEA00), Color(0xFFFF2BD6)), startY = scy - sr, endY = scy + sr
                ),
                radius = sr, center = Offset(scx, scy)
            )
        }
    }
    glow(Offset(scx, scy), sr * 1.6f, Color(0xFFFF2BD6), 0.3f)
    // Montañas
    val mt = Path()
    mt.moveTo(0f, hy)
    val steps = 36
    for (j in 0..steps) {
        val u = j / steps.toFloat()
        val lvl = s.sample(u)
        mt.lineTo(w * u, hy - (6f * dp + lvl * h * 0.22f) * (0.4f + 0.6f * abs(u - 0.5f) * 2f))
    }
    mt.lineTo(w, hy)
    mt.close()
    drawPath(mt, Color(0xFF1A0B3B))
    // Suelo y rejilla
    drawRect(bg, topLeft = Offset(0f, hy), size = Size(w, h - hy))
    for (i in -8..8) {
        val bx = w / 2f + i * w * 0.14f
        neonLine(Offset(w / 2f + i * w * 0.01f, hy), Offset(bx, h), Color(0xFF00E5FF), 1f * dp, 0.6f)
    }
    for (k in 0 until 9) {
        val z = (k / 9f + s.extra.phB) % 1f
        val y = hy + (h - hy) * z * z
        neonLine(Offset(0f, y), Offset(w, y), Color(0xFFFF2BD6), 1.2f * dp, 0.3f + 0.7f * z)
    }
    neonLine(Offset(0f, hy), Offset(w, hy), Color(0xFF00E5FF), 1.5f * dp, 0.9f)
}

// ---------------------------------------------------------------------------
// 36. Relámpagos
// ---------------------------------------------------------------------------

private fun DrawScope.drawLightning(s: VizState) {
    val w = size.width
    val h = size.height
    val r0 = min(w, h) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val seedT = (a.time * 14f).toInt()
    glow(center, r0 * 0.5f * (1f + a.bass), Color(0xFF7C4DFF), 0.55f)
    // Bola de plasma: rayos del centro hacia afuera
    for (i in 0 until 7) {
        val ang = i * TAU / 7f + a.time * 0.2f
        val dx = cos(ang)
        val dy = sin(ang)
        val len = r0 * (0.5f + 0.5f * s.sample(i / 6f))
        val path = Path()
        path.moveTo(center.x, center.y)
        for (j in 1..10) {
            val f = j / 10f
            val jit = (pseudo(i * 31 + j, seedT) - 0.5f) * r0 * 0.12f * f
            path.lineTo(center.x + dx * len * f - dy * jit, center.y + dy * len * f + dx * jit)
        }
        neonPath(path, hsv(210f + i * 12f), 1.4f * dp, 0.8f)
    }
    // Rayos grandes con cada golpe
    val e = s.extra
    for (b in 0 until e.bN) {
        val life = e.bLife[b]
        if (life <= 0f) continue
        val al = (life / 0.3f).coerceIn(0f, 1f)
        val x0 = w * (0.15f + 0.7f * pseudo(e.bSeed[b], 1))
        val path = Path()
        path.moveTo(x0, 0f)
        var px = x0
        for (j in 1..12) {
            px += (pseudo(e.bSeed[b] + j, 7) - 0.5f) * w * 0.12f
            path.lineTo(px, h * j / 12f)
        }
        neonPath(path, Color(0xFFB3E5FC), 2.5f * dp, al)
        drawRect(Color.White.copy(alpha = 0.10f * al))
    }
}

// ---------------------------------------------------------------------------
// 37. Lluvia neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawNeonRain(s: VizState) {
    val w = size.width
    val h = size.height
    val dp = 1.dp.toPx()
    val fall = s.extra.phA
    val n = 44
    for (i in 0 until n) {
        val u = (i + 0.5f) / n
        val x = u * w
        val lvl = s.sample(u)
        val len = h * (0.12f + 0.45f * lvl)
        val sp = 0.35f + 0.65f * pseudo(i, 1)
        val head = ((fall * sp * 0.6f + pseudo(i, 2)) % 1f) * (h + len)
        val tail = head - len
        val col = hsv(170f + 170f * u)
        drawLine(
            brush = Brush.verticalGradient(listOf(Color.Transparent, col), startY = tail, endY = head),
            start = Offset(x, tail), end = Offset(x, head),
            strokeWidth = 2.6f * dp, cap = StrokeCap.Round, blendMode = BlendMode.Plus
        )
        glow(Offset(x, head), 7f * dp * (0.6f + lvl), col, 0.55f)
    }
}

// ---------------------------------------------------------------------------
// 38. Ondas expansivas
// ---------------------------------------------------------------------------

private fun DrawScope.drawRipples(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val e = s.extra
    val dp = 1.dp.toPx()
    glow(center, r0 * 0.4f * (1f + 0.4f * a.bass), Color(0xFF00E5FF), 0.4f)
    for (k in 0 until e.rN) {
        val age = e.rAge[k]
        if (age < 0f) continue
        val rad = r0 * (0.08f + age * 1.5f)
        val al = (1f - age / 1.1f).coerceIn(0f, 1f)
        val col = hsv(e.rHue[k])
        drawCircle(col.copy(alpha = 0.9f * al), rad, center,
            style = Stroke(width = (2f + 4f * al) * dp), blendMode = BlendMode.Plus)
        drawCircle(col.copy(alpha = 0.25f * al), rad, center,
            style = Stroke(width = 12f * dp * al), blendMode = BlendMode.Plus)
    }
    // Anillo de puntos con el espectro
    for (i in 0 until 48) {
        val u = i / 48f
        val lvl = s.sample(if (u < 0.5f) u * 2f else (1f - u) * 2f)
        val ang = u * TAU
        val rr = r0 * 0.2f
        glow(Offset(center.x + cos(ang) * rr, center.y + sin(ang) * rr),
            (3f + 8f * lvl) * dp, hsv(u * 360f), 0.4f + 0.6f * lvl)
    }
}

// ---------------------------------------------------------------------------
// 39. Electrocardiograma
// ---------------------------------------------------------------------------

private fun DrawScope.drawEcg(s: VizState) {
    val w = size.width
    val h = size.height
    val e = s.extra
    val dp = 1.dp.toPx()
    for (g in 1..3) {
        drawLine(Color(0xFF00E676).copy(alpha = 0.07f), Offset(0f, h * g / 4f), Offset(w, h * g / 4f), 1f)
    }
    for (g in 1..7) {
        drawLine(Color(0xFF00E676).copy(alpha = 0.07f), Offset(w * g / 8f, 0f), Offset(w * g / 8f, h), 1f)
    }
    val path = Path()
    var lx = 0f
    var ly = 0f
    for (i in 0 until e.eN) {
        val x = w * i / (e.eN - 1f)
        val y = h * 0.5f - e.ecg[i] * h * 0.36f
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        lx = x
        ly = y
    }
    neonPath(path, Color(0xFF00E676), 2f * dp, 0.95f)
    glow(Offset(lx, ly), 14f * dp, Color(0xFF69F0AE), 0.8f)
}

// ---------------------------------------------------------------------------
// 40. Fuegos artificiales
// ---------------------------------------------------------------------------

private fun DrawScope.drawFireworks(s: VizState) {
    val e = s.extra
    val sc = size.height / 2f
    val dp = 1.dp.toPx()
    glow(Offset(size.width / 2f, size.height), size.width * 0.5f, Color(0xFF3D5AFE), 0.15f)
    for (i in 0 until e.fN) {
        if (e.fLife[i] <= 0f) continue
        val al = (e.fLife[i] / e.fMax[i]).coerceIn(0f, 1f)
        val head = Offset(center.x + e.fX[i] * sc, center.y + e.fY[i] * sc)
        val tail = Offset(head.x - e.fVX[i] * sc * 0.05f, head.y - e.fVY[i] * sc * 0.05f)
        val col = hsv(e.fHue[i])
        drawLine(col.copy(alpha = 0.8f * al), tail, head, strokeWidth = 1.6f * dp,
            cap = StrokeCap.Round, blendMode = BlendMode.Plus)
        glow(head, (3f + 6f * al) * dp, col, 0.7f * al)
        drawCircle(Color.White.copy(alpha = al), 1.1f * dp, head)
    }
}

// ---------------------------------------------------------------------------
// 41. Cometas
// ---------------------------------------------------------------------------

private fun DrawScope.drawComets(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val ph = s.extra.phB
    glow(center, min(w, h) * 0.3f * (1f + a.beat * 0.5f), Color(0xFFFFE082), 0.35f)
    val n = 6
    for (i in 0 until n) {
        val lvl = s.sample(i / (n - 1f))
        val rx = w * (0.18f + 0.07f * i)
        val ry = h * (0.16f + 0.05f * i) * (1f + 0.2f * lvl)
        val tilt = i * 0.5f + a.time * 0.05f
        val speed = 0.9f + 0.25f * i
        val dir = if (i % 2 == 0) 1f else -1f
        val col = hsv(i * 55f + 180f)
        var hx = 0f
        var hy = 0f
        for (k in 0 until 22) {
            val ang = dir * ph * speed * 2f + i * 1.1f - dir * k * 0.055f
            val ex = cos(ang) * rx
            val ey = sin(ang) * ry
            val x = center.x + ex * cos(tilt) - ey * sin(tilt)
            val y = center.y + ex * sin(tilt) + ey * cos(tilt)
            val fade = 1f - k / 22f
            drawCircle(col.copy(alpha = 0.8f * fade), (4f - 3f * k / 22f) * dp * (1f + lvl),
                Offset(x, y), blendMode = BlendMode.Plus)
            if (k == 0) {
                hx = x
                hy = y
            }
        }
        glow(Offset(hx, hy), 14f * dp * (1f + lvl), col, 0.8f)
    }
}

// ---------------------------------------------------------------------------
// 42. Burbujas de luz
// ---------------------------------------------------------------------------

private fun DrawScope.drawBubbles(s: VizState) {
    val w = size.width
    val h = size.height
    val dp = 1.dp.toPx()
    val fall = s.extra.phA
    for (i in 0 until 26) {
        val u = pseudo(i, 1)
        val lvl = s.sample(pseudo(i, 3))
        val x = u * w + sin(fall * 3f + i) * 12f * dp
        val rise = (fall * 0.5f * (0.5f + pseudo(i, 4)) + pseudo(i, 2)) % 1f
        val y = h - rise * (h + 60f * dp) + 30f * dp
        val r = (6f + 22f * lvl) * dp
        val col = hsv(170f + 190f * u)
        val pos = Offset(x, y)
        glow(pos, r * 1.3f, col, 0.25f)
        drawCircle(col.copy(alpha = 0.85f), r, pos, style = Stroke(1.6f * dp), blendMode = BlendMode.Plus)
        drawCircle(Color.White.copy(alpha = 0.7f), r * 0.14f, Offset(x - r * 0.35f, y - r * 0.35f))
    }
}

// ---------------------------------------------------------------------------
// 43. Sol neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawSun(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val rot = a.time * 0.15f
    val n = 48
    glow(center, r0 * (0.9f + 0.2f * a.bass), Color(0xFFFF6D00), 0.35f)
    for (i in 0 until n) {
        val u = i / n.toFloat()
        val idx = if (u < 0.5f) u * 2f else (1f - u) * 2f
        val lvl = s.sample(idx)
        val ang = rot + u * TAU
        val dir = Offset(cos(ang), sin(ang))
        val long = i % 2 == 0
        val len = r0 * ((if (long) 0.25f else 0.12f) + 0.5f * lvl)
        val from = r0 * 0.32f
        neonLine(center + dir * from, center + dir * (from + len),
            hsv(50f - 70f * idx), (if (long) 2.4f else 1.6f) * dp)
    }
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFFFF2BD6)),
            center = center, radius = r0 * 0.3f
        ),
        radius = r0 * 0.3f * (1f + 0.08f * a.bass), center = center
    )
    drawCircle(Color(0xFFFFEA00), r0 * 0.34f, center, style = Stroke(2f * dp), blendMode = BlendMode.Plus)
}

// ---------------------------------------------------------------------------
// 44. Cortinas aurora
// ---------------------------------------------------------------------------

private fun DrawScope.drawCurtains(s: VizState) {
    val w = size.width
    val h = size.height
    val t = AudioAnalyzer.time
    val step = 4.dp.toPx()
    val n = (w / step).toInt() + 1
    for (i in 0 until 30) {
        val tw = 0.4f + 0.6f * (0.5f + 0.5f * sin(t * 1.3f + i))
        drawCircle(Color.White.copy(alpha = 0.55f * tw), 1.dp.toPx(),
            Offset(pseudo(i, 1) * w, pseudo(i, 2) * h * 0.6f))
    }
    for (i in 0 until n) {
        val x = i * step
        val u = x / w
        val lvl = s.sample(u)
        val topY = h * (0.1f + 0.15f * sin(u * 7f + t * 0.6f))
        val len = h * (0.25f + 0.65f * lvl)
        val col = mix(Color(0xFF00E676), Color(0xFF7C4DFF), 0.5f + 0.5f * sin(u * 5f - t * 0.4f))
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, col.copy(alpha = 0.8f), Color.Transparent),
                startY = topY, endY = topY + len
            ),
            start = Offset(x, topY), end = Offset(x, topY + len),
            strokeWidth = step * 1.2f, blendMode = BlendMode.Plus
        )
    }
}

// ---------------------------------------------------------------------------
// 45. Constelación
// ---------------------------------------------------------------------------

private fun DrawScope.drawConstellation(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val t = a.time
    val dp = 1.dp.toPx()
    val n = 34
    val xs = FloatArray(n)
    val ys = FloatArray(n)
    for (i in 0 until n) {
        xs[i] = w * (0.5f + 0.45f * sin(t * (0.1f + 0.06f * pseudo(i, 1)) + pseudo(i, 2) * 6f))
        ys[i] = h * (0.5f + 0.42f * cos(t * (0.08f + 0.05f * pseudo(i, 3)) + pseudo(i, 4) * 6f))
    }
    val maxD = min(w, h) * 0.7f
    for (i in 0 until n) {
        for (j in i + 1 until n) {
            val d = sqrt((xs[i] - xs[j]) * (xs[i] - xs[j]) + (ys[i] - ys[j]) * (ys[i] - ys[j]))
            if (d < maxD) {
                val lvl = (s.sample(i / n.toFloat()) + s.sample(j / n.toFloat())) / 2f
                drawLine(
                    Color(0xFF80D8FF).copy(alpha = (1f - d / maxD) * (0.2f + 0.6f * lvl)),
                    Offset(xs[i], ys[i]), Offset(xs[j], ys[j]),
                    strokeWidth = 1f * dp, blendMode = BlendMode.Plus
                )
            }
        }
    }
    for (i in 0 until n) {
        val lvl = s.sample(i / n.toFloat())
        val col = hsv(190f + 150f * i / n)
        glow(Offset(xs[i], ys[i]), (5f + 12f * lvl + 8f * a.beat) * dp, col, 0.5f + 0.5f * lvl)
        drawCircle(Color.White, 1.6f * dp, Offset(xs[i], ys[i]))
    }
}

// ---------------------------------------------------------------------------
// 46. Píldoras
// ---------------------------------------------------------------------------

private fun DrawScope.drawPills(s: VizState) {
    val w = size.width
    val h = size.height
    val dp = 1.dp.toPx()
    val n = 20
    val bw = w / n
    val pw = bw * 0.55f
    for (i in 0 until n) {
        val u = i / (n - 1f)
        val lvl = s.sample(u)
        val ph = max(lvl * h * 0.85f, pw)
        val x = (i + 0.5f) * bw
        val top = h - ph
        val col = hsv(180f + 170f * u)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(col, col.copy(alpha = 0.3f)), startY = top, endY = h),
            topLeft = Offset(x - pw / 2f, top), size = Size(pw, ph),
            cornerRadius = CornerRadius(pw / 2f, pw / 2f)
        )
        drawRoundRect(
            color = col, topLeft = Offset(x - pw / 2f, top), size = Size(pw, ph),
            cornerRadius = CornerRadius(pw / 2f, pw / 2f),
            style = Stroke(1.5f * dp), blendMode = BlendMode.Plus
        )
        glow(Offset(x, top), pw * 1.3f, col, 0.5f * lvl)
        val pk = s.peak(u) * h * 0.85f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(x - pw / 2f, h - pk - pw * 1.6f), size = Size(pw, pw * 0.8f),
            cornerRadius = CornerRadius(pw * 0.4f, pw * 0.4f)
        )
    }
}

// ---------------------------------------------------------------------------
// 47. Doble hélice
// ---------------------------------------------------------------------------

private fun DrawScope.drawHelix(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val mid = h / 2f
    val n = 80
    val ph = s.extra.phB * 3f
    val amp = h * 0.28f * (0.6f + 0.4f * a.bass.coerceIn(0f, 1f))
    val p1 = Path()
    val p2 = Path()
    for (j in 0..n) {
        val x = w * j / n
        val ang = j * 0.28f + ph
        val y1 = mid + sin(ang) * amp
        val y2 = mid - sin(ang) * amp
        if (j == 0) {
            p1.moveTo(x, y1)
            p2.moveTo(x, y2)
        } else {
            p1.lineTo(x, y1)
            p2.lineTo(x, y2)
        }
        if (j % 3 == 0) {
            val depth = abs(cos(ang))
            val lvl = s.sample(j / n.toFloat())
            val col = hsv(190f + 150f * j / n)
            drawLine(col.copy(alpha = (0.15f + 0.6f * depth) * (0.4f + 0.6f * lvl)),
                Offset(x, y1), Offset(x, y2), strokeWidth = 1.5f * dp, blendMode = BlendMode.Plus)
            glow(Offset(x, y1), (3f + 5f * lvl) * dp, Color(0xFF00E5FF), 0.6f)
            glow(Offset(x, y2), (3f + 5f * lvl) * dp, Color(0xFFFF2BD6), 0.6f)
        }
    }
    neonPath(p1, Color(0xFF00E5FF), 2f * dp, 0.9f)
    neonPath(p2, Color(0xFFFF2BD6), 2f * dp, 0.9f)
}

// ---------------------------------------------------------------------------
// 48. Radar
// ---------------------------------------------------------------------------

private fun DrawScope.drawRadar(s: VizState) {
    val r0 = min(size.width, size.height) / 2f * 0.95f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val green = Color(0xFF00E676)
    for (k in 1..4) {
        drawCircle(green.copy(alpha = 0.25f), r0 * k / 4f, center, style = Stroke(1f * dp))
    }
    drawLine(green.copy(alpha = 0.2f), Offset(center.x - r0, center.y), Offset(center.x + r0, center.y), 1f)
    drawLine(green.copy(alpha = 0.2f), Offset(center.x, center.y - r0), Offset(center.x, center.y + r0), 1f)
    val sweep = a.time * 1.3f
    for (k in 0 until 36) {
        val ang = sweep - k * 0.035f
        val al = (1f - k / 36f).pow(2) * 0.7f
        drawLine(green.copy(alpha = al), center,
            Offset(center.x + cos(ang) * r0, center.y + sin(ang) * r0),
            strokeWidth = 2.5f * dp, blendMode = BlendMode.Plus)
    }
    for (i in 0 until 26) {
        val ang = pseudo(i, 1) * TAU
        val rad = r0 * (0.2f + 0.75f * pseudo(i, 2))
        val diff = (((sweep - ang) % TAU) + TAU) % TAU
        val bright = exp(-diff * 1.4f)
        val lvl = s.sample(pseudo(i, 3))
        val pos = Offset(center.x + cos(ang) * rad, center.y + sin(ang) * rad)
        glow(pos, (4f + 10f * lvl) * dp, Color(0xFFB9F6CA), bright * (0.4f + 0.6f * lvl))
        drawCircle(Color.White.copy(alpha = 0.3f + 0.7f * bright), 1.6f * dp, pos)
    }
}

// ---------------------------------------------------------------------------
// 49. Copo de nieve neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawSnowflake(s: VizState) {
    val r0 = min(size.width, size.height) / 2f
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val len = r0 * (0.55f + 0.35f * a.bass + 0.1f * a.beat)
    val rot = a.time * 0.12f
    for (k in 0 until 6) {
        val ang = rot + k * TAU / 6f
        val dir = Offset(cos(ang), sin(ang))
        val perp = Offset(-dir.y, dir.x)
        val col = hsv(180f + k * 28f + a.time * 15f)
        val tip = center + dir * len
        neonLine(center, tip, col, 2.2f * dp)
        for (b in 1..3) {
            val base = center + dir * (len * b * 0.28f)
            val bl = len * (0.38f - b * 0.07f) * (0.7f + 0.6f * s.sample(b * 0.25f + k * 0.05f))
            neonLine(base, base + (dir * 0.7f + perp * 0.7f) * bl, col, 1.6f * dp)
            neonLine(base, base + (dir * 0.7f - perp * 0.7f) * bl, col, 1.6f * dp)
        }
        glow(tip, 8f * dp, col, 0.6f)
    }
    neonPath(polyPath(center.x, center.y, len * 0.18f, 6, rot), Color.White, 1.4f * dp, 0.8f)
}

// ---------------------------------------------------------------------------
// 50. Infinito neón
// ---------------------------------------------------------------------------

private fun DrawScope.drawInfinity(s: VizState) {
    val w = size.width
    val h = size.height
    val a = AudioAnalyzer
    val dp = 1.dp.toPx()
    val ax = w * 0.36f * (1f + 0.06f * a.bass)
    val ay = min(h * 0.9f, ax * 1.1f)
    fun px(u: Float): Float = center.x + ax * cos(u) / (1f + sin(u) * sin(u))
    fun py(u: Float): Float = center.y + ay * sin(u) * cos(u) / (1f + sin(u) * sin(u))
    val outline = Path()
    for (i in 0..120) {
        val u = i * TAU / 120f
        if (i == 0) outline.moveTo(px(u), py(u)) else outline.lineTo(px(u), py(u))
    }
    neonPath(outline, Color.White, 1f * dp, 0.18f)
    val head = s.extra.phB * 2.6f
    val seg = 90
    for (k in 0 until seg) {
        val u0 = head - k * 0.045f
        val u1 = head - (k + 1) * 0.045f
        val fade = 1f - k / seg.toFloat()
        neonLine(
            Offset(px(u0), py(u0)), Offset(px(u1), py(u1)),
            hsv(300f - k * 3f + a.time * 30f), (1f + 4f * fade) * dp, fade
        )
    }
    glow(Offset(px(head), py(head)), 18f * dp * (1f + a.beat), Color.White, 0.8f)
}
