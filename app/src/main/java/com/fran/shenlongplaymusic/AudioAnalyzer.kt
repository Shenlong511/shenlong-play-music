package com.fran.shenlongplaymusic

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Analizador de audio (v2.6)
//
// Antes (v2.5) las visualizaciones usaban android.media.audiofx.Visualizer.
// Ese Visualizer exige el permiso RECORD_AUDIO (micrófono); sin él falla y
// la app caía al "modo de respaldo": una animación falsa que NO seguía la
// música. Además, solo entregaba ~10 actualizaciones por segundo.
//
// Ahora el audio se lee DENTRO de ExoPlayer con un AudioProcessor propio
// (AnalyzerAudioProcessor): copia las muestras PCM que van hacia la
// bocina en un buffer circular y no las modifica. No necesita ningún
// permiso. Cada cuadro (60 fps) la pantalla pide AudioAnalyzer.update(),
// que hace una FFT de 2048 puntos y calcula:
//   - bands: 64 bandas en escala logarítmica (40 Hz a 16 kHz), 0..1
//   - peaks: marcas de pico que caen despacio
//   - wave: forma de onda real (256 puntos, -1..1)
//   - bass / mid / treble / energy: niveles generales 0..1
//   - beat: pulso 0..1 que salta en cada golpe de graves y decae solo
// Sirve igual para música y para el audio de los videos.
// ---------------------------------------------------------------------------

/** Procesador que copia las muestras al analizador sin tocar el audio. */
class AnalyzerAudioProcessor : BaseAudioProcessor() {

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        // Solo PCM de 16 bits (lo normal). Con otro formato el procesador
        // queda inactivo y el audio pasa tal cual, sin error.
        val enc = inputAudioFormat.encoding
        if ((enc != C.ENCODING_PCM_16BIT && enc != C.ENCODING_PCM_FLOAT) ||
            inputAudioFormat.channelCount < 1
        ) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        AudioAnalyzer.onFormat(inputAudioFormat.sampleRate, inputAudioFormat.channelCount, enc == C.ENCODING_PCM_FLOAT)
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        AudioAnalyzer.feed(inputBuffer)
        val out = replaceOutputBuffer(size)
        out.put(inputBuffer)
        out.flip()
    }

    override fun onFlush() {
        AudioAnalyzer.onFlush()
    }

    override fun onReset() {
        AudioAnalyzer.onFlush()
    }
}

/** Fábrica de renderizadores: igual que la normal, más el analizador. */
class VizRenderersFactory(context: Context) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ): AudioSink? {
        return DefaultAudioSink.Builder(context)
            .setEnableFloatOutput(enableFloatOutput)
            .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
            .setAudioProcessors(arrayOf<AudioProcessor>(AnalyzerAudioProcessor()))
            .build()
    }
}

object AudioAnalyzer {
    const val BANDS = 64
    const val WAVE_N = 256
    private const val FFT_N = 2048
    private const val FFT_LOG = 11
    private const val RING = 65536
    private const val MASK = RING - 1
    private const val TAU = 6.2831855f

    // ---- Buffer circular de muestras (mono, -1..1) ----
    private val lock = Any()
    private val ring = FloatArray(RING)
    private var written = 0L

    @Volatile private var sampleRate = 44100
    @Volatile private var channels = 2
    @Volatile private var lastFeedNanos = 0L
    @Volatile private var flushCount = 0
    @Volatile private var flushPos = 0L

    // ---- Estado del hilo de la interfaz ----
    private var readPos = 0.0
    private var seenFlush = 0
    private var needResync = true
    private var lastUpdate = 0L
    private var bandSr = 0
    private val bandLo = FloatArray(BANDS)
    private val bandHi = FloatArray(BANDS)
    private val bandTilt = FloatArray(BANDS)
    private var agc = 0.4f
    private var bassAvg = 0f
    private var lastBeatTime = -10f
    private var wasPlaying = false
    private var playStartNanos = 0L
    private var lastAmbientStep = -1

    // ---- FFT ----
    private val win = FloatArray(FFT_N)
    private val re = FloatArray(FFT_N)
    private val im = FloatArray(FFT_N)
    private val mag = FloatArray(FFT_N / 2 + 1)
    private val hann = FloatArray(FFT_N) {
        (0.5 - 0.5 * cos(2.0 * PI * it / (FFT_N - 1))).toFloat()
    }
    private val cosT = FloatArray(FFT_N / 2) { cos(2.0 * PI * it / FFT_N).toFloat() }
    private val sinT = FloatArray(FFT_N / 2) { (-sin(2.0 * PI * it / FFT_N)).toFloat() }
    private val rev = IntArray(FFT_N) { Integer.reverse(it) ushr (32 - FFT_LOG) }
    private val target = FloatArray(BANDS)

    // ---- Resultados (se leen desde la interfaz) ----
    val bands = FloatArray(BANDS)
    val peaks = FloatArray(BANDS)
    val wave = FloatArray(WAVE_N)
    var bass = 0f
        private set
    var mid = 0f
        private set
    var treble = 0f
        private set
    var energy = 0f
        private set
    var beat = 0f
        private set
    var beatCount = 0
        private set
    var time = 0f
        private set
    var dt = 0.016f
        private set
    var playing = false
        private set
    /** true si suena algo pero el analizador no recibe audio (respaldo suave). */
    var ambient = false
        private set

    // ------------------------------------------------------------------
    // Hilo de reproducción
    // ------------------------------------------------------------------

    @Volatile private var floatPcm = false

    fun onFormat(sr: Int, ch: Int, isFloat: Boolean = false) {
        floatPcm = isFloat
        sampleRate = if (sr > 0) sr else 44100
        channels = if (ch > 0) ch else 2
    }

    fun feed(src: ByteBuffer) {
        val bb = src.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val ch = channels
        val isFloat = floatPcm
        val frames = bb.remaining() / ((if (isFloat) 4 else 2) * ch)
        if (frames <= 0) return
        val inv = 1f / (32768f * ch)
        val invF = 1f / ch
        synchronized(lock) {
            var w = written
            for (f in 0 until frames) {
                var acc = 0
                var accF = 0f
                if (isFloat) {
                    for (c in 0 until ch) accF += bb.getFloat()
                } else {
                    for (c in 0 until ch) acc += bb.getShort().toInt()
                }
                ring[(w and MASK.toLong()).toInt()] = if (isFloat) accF * invF else acc * inv
                w++
            }
            written = w
        }
        lastFeedNanos = System.nanoTime()
    }

    /** Seek, cambio de pista o parada: la lectura vuelve a alinearse. */
    fun onFlush() {
        synchronized(lock) {
            flushPos = written
        }
        flushCount++
    }

    // ------------------------------------------------------------------
    // Hilo de la interfaz
    // ------------------------------------------------------------------

    /** Pide realinear la lectura (al volver a mostrar el visualizador). */
    fun resync() {
        needResync = true
        lastUpdate = 0L
    }

    /** Todo a cero (al detener la reproducción). */
    fun clear() {
        for (i in 0 until BANDS) {
            bands[i] = 0f
            peaks[i] = 0f
        }
        for (i in 0 until WAVE_N) wave[i] = 0f
        bass = 0f; mid = 0f; treble = 0f; energy = 0f; beat = 0f
        needResync = true
    }

    private fun ensureBandMap() {
        val sr = sampleRate
        if (sr == bandSr) return
        bandSr = sr
        val fMin = 38f
        val fMax = min(16000f, sr * 0.46f)
        val binW = sr.toFloat() / FFT_N
        for (b in 0 until BANDS) {
            val f0 = fMin * (fMax / fMin).pow(b.toFloat() / BANDS)
            val f1 = fMin * (fMax / fMin).pow((b + 1f) / BANDS)
            bandLo[b] = f0 / binW
            bandHi[b] = f1 / binW
            val fc = sqrt(f0 * f1)
            // Inclinación del espectro: los agudos tienen menos energía
            // natural; se compensan para que se vean igual de vivos.
            bandTilt[b] = max(-3f, 3f * log2(fc / 80f))
        }
    }

    /**
     * Se llama una vez por cuadro. [playing] = ¿está sonando algo?
     * Varias llamadas con el mismo [nowNanos] cuentan como una.
     */
    fun update(nowNanos: Long, isPlaying: Boolean) {
        if (nowNanos == lastUpdate) return
        val gap = if (lastUpdate == 0L) 0.016f else (nowNanos - lastUpdate) / 1_000_000_000f
        lastUpdate = nowNanos
        if (gap > 0.25f) needResync = true
        dt = gap.coerceIn(0.001f, 0.08f)
        time += dt
        ensureBandMap()

        if (isPlaying && !wasPlaying) playStartNanos = System.nanoTime()
        wasPlaying = isPlaying
        playing = isPlaying

        val now = System.nanoTime()
        val lastData = max(lastFeedNanos, playStartNanos)
        ambient = isPlaying && (now - lastData) > 1_500_000_000L

        var haveWindow = false
        if (isPlaying && !ambient) {
            val sr = sampleRate
            val wp = synchronized(lock) { written }
            if (seenFlush != flushCount) {
                seenFlush = flushCount
                readPos = flushPos.toDouble()
                needResync = false
            }
            if (needResync) {
                // El audio ya escrito va ~0.3 s adelante de lo que se oye.
                readPos = max(0.0, wp - 0.30 * sr)
                needResync = false
            } else {
                readPos += dt.toDouble() * sr
            }
            val maxLead = (RING - FFT_N - 4096).toDouble()
            if (readPos > wp) readPos = wp.toDouble()
            if (wp - readPos > maxLead) readPos = wp - maxLead
            val end = readPos.toLong()
            if (end > 0L) {
                synchronized(lock) {
                    val start = end - FFT_N
                    for (i in 0 until FFT_N) {
                        val idx = start + i
                        win[i] = if (idx < 0L) 0f else ring[(idx and MASK.toLong()).toInt()]
                    }
                }
                haveWindow = true
            }
        }

        if (haveWindow) {
            analyze()
        } else if (ambient) {
            ambientTargets()
        } else {
            for (b in 0 until BANDS) target[b] = 0f
        }

        // Suavizado: sube rápido, baja más despacio.
        val up = min(1f, dt * 28f)
        val down = min(1f, dt * 7f)
        for (b in 0 until BANDS) {
            val cur = bands[b]
            val t = target[b]
            bands[b] = if (t > cur) cur + (t - cur) * up else cur + (t - cur) * down
            peaks[b] = max(bands[b], peaks[b] - dt * 0.55f)
        }

        // Forma de onda: decae a cero al pausar.
        if (!haveWindow) {
            val k = exp(-dt * 8f)
            for (i in 0 until WAVE_N) wave[i] *= k
        }

        var sb = 0f; var sm = 0f; var st = 0f; var se = 0f
        for (b in 0 until BANDS) {
            val v = bands[b]
            se += v
            if (b < 10) sb += v else if (b < 38) sm += v else st += v
        }
        bass = sb / 10f
        mid = sm / 28f
        treble = st / 26f
        energy = se / BANDS

        // Golpe (beat): los graves de ahora contra su promedio reciente.
        var rawBass = 0f
        for (b in 0 until 9) rawBass += target[b]
        rawBass /= 9f
        bassAvg += (rawBass - bassAvg) * min(1f, dt * 1.8f)
        if (haveWindow && rawBass > 0.2f && rawBass > bassAvg * 1.22f + 0.06f &&
            time - lastBeatTime > 0.24f
        ) {
            beat = 1f
            beatCount++
            lastBeatTime = time
        }
        beat = max(0f, beat - dt * 4.2f)
    }

    private fun analyze() {
        // Forma de onda (últimas 1024 muestras, de 4 en 4).
        var peakAbs = 0.0001f
        for (i in 0 until WAVE_N) {
            val base = FFT_N - 1024 + i * 4
            val v = (win[base] + win[base + 1] + win[base + 2] + win[base + 3]) * 0.25f
            wave[i] = v
            if (abs(v) > peakAbs) peakAbs = abs(v)
        }
        val wg = (0.7f / max(peakAbs, 0.12f)).coerceAtMost(4f)
        for (i in 0 until WAVE_N) wave[i] = (wave[i] * wg).coerceIn(-1f, 1f)

        for (i in 0 until FFT_N) {
            re[i] = win[i] * hann[i]
            im[i] = 0f
        }
        fft()
        val norm = 4f / FFT_N
        for (k in 0..FFT_N / 2) {
            mag[k] = sqrt(re[k] * re[k] + im[k] * im[k]) * norm
        }

        var curMax = 0f
        val maxBin = FFT_N / 2 - 1
        for (b in 0 until BANDS) {
            val k0 = bandLo[b]
            val k1 = bandHi[b]
            var m: Float
            if (k1 - k0 < 1f) {
                val kc = ((k0 + k1) * 0.5f).coerceIn(0f, maxBin.toFloat())
                val i0 = kc.toInt().coerceAtMost(maxBin - 1)
                val fr = kc - i0
                m = mag[i0] * (1f - fr) + mag[i0 + 1] * fr
            } else {
                val lo = floor(k0).toInt().coerceIn(0, maxBin)
                val hi = ceil(k1).toInt().coerceIn(lo, maxBin)
                m = 0f
                for (k in lo..hi) if (mag[k] > m) m = mag[k]
            }
            val db = 20f * log10(m + 1e-7f) + bandTilt[b]
            val v = ((db + 72f) / 58f).coerceIn(0f, 1f)
            target[b] = v
            if (v > curMax) curMax = v
        }

        // Control automático de ganancia: con música baja las barras
        // siguen viéndose vivas; con música fuerte no se saturan.
        agc = max(curMax, agc * exp(-dt * 0.12f))
        val gain = (0.85f / max(agc, 0.30f)).coerceIn(0.8f, 2.4f)
        for (b in 0 until BANDS) {
            target[b] = (target[b] * gain).coerceIn(0f, 1f).pow(1.2f)
        }
    }

    /** Respaldo suave si el analizador no recibe audio (poco común). */
    private fun ambientTargets() {
        for (b in 0 until BANDS) {
            val x = b / BANDS.toFloat()
            target[b] = (0.22f + 0.18f * sin(time * 2.1f + b * 0.45f) +
                0.10f * sin(time * 3.3f + b * 0.9f)) * (1.1f - 0.5f * x)
        }
        val step = (time * 2f).toInt()
        if (step != lastAmbientStep) {
            lastAmbientStep = step
            beat = 1f
            beatCount++
        }
    }

    private fun fft() {
        for (i in 0 until FFT_N) {
            val j = rev[i]
            if (j > i) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var size = 2
        while (size <= FFT_N) {
            val half = size / 2
            val step = FFT_N / size
            var i = 0
            while (i < FFT_N) {
                var k = 0
                for (j in i until i + half) {
                    val wr = cosT[k]
                    val wi = sinT[k]
                    val xr = re[j + half]
                    val xi = im[j + half]
                    val tr = xr * wr - xi * wi
                    val ti = xr * wi + xi * wr
                    re[j + half] = re[j] - tr
                    im[j + half] = im[j] - ti
                    re[j] += tr
                    im[j] += ti
                    k += step
                }
                i += size
            }
            size = size shl 1
        }
    }
}
