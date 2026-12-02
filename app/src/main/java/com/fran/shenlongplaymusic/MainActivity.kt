package com.fran.shenlongplaymusic

import android.Manifest
import android.graphics.Bitmap
import android.widget.Toast
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.content.ContentUris
import android.content.Context
import android.app.Activity
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Intent
import android.graphics.drawable.Icon
import android.util.Rational
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.AspectRatio
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Modelo
// ---------------------------------------------------------------------------

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val folder: String,
    val uri: Uri,
    val durationMs: Long
) {
    val folderName: String
        get() = File(folder).name.ifBlank { "Sin carpeta" }
}

fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    return "${totalSec / 60}:${(totalSec % 60).toString().padStart(2, '0')}"
}

// ---------------------------------------------------------------------------
// Colores: fondo claro + acentos neón
// ---------------------------------------------------------------------------

val NeonBlue = Color(0xFF2196F3)
val NeonPink = Color(0xFFE91E63)
val NeonRed = Color(0xFFF44336)
val NeonGreen = Color(0xFF4CAF50)
val NeonOrange = Color(0xFFFF9800)
val NeonYellow = Color(0xFFFFC107)
val NeonPurple = Color(0xFF9C27B0)
val LightBg = Color(0xFFF7F7FF)
val NeonColors = listOf(NeonBlue, NeonPink, NeonRed, NeonGreen, NeonOrange, NeonYellow, NeonPurple)

// ---------------------------------------------------------------------------
// Ecualizador: presets (niveles en milibelios, -1500 a +1500, 5 bandas)
// ---------------------------------------------------------------------------

val EqPresets: Map<String, List<Short>> = mapOf(
    "Normal" to listOf(0, 0, 0, 0, 0),
    "Rock" to listOf(900, 500, -200, 600, 1000),
    "Pop" to listOf(-300, 400, 800, 500, -200),
    "Jazz" to listOf(500, 300, 0, 400, 700),
    "Clásica" to listOf(400, 200, 0, 300, 800),
    "Graves fuertes" to listOf(1500, 1000, 300, 0, -300),
    // Altavoces/Bocinas: baja graves (el teléfono se distorsiona) y sube
    // medios y agudos para que se escuche claro.
    "Altavoces" to listOf(-1200, -400, 600, 900, 1200)
)
val EqBandNames = listOf("Graves", "Medios-bajos", "Medios", "Medios-altos", "Agudos")

// ---------------------------------------------------------------------------
// Ajustes guardados (DataStore, en el teléfono, sin internet)
// ---------------------------------------------------------------------------

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shenlong_play_music")

class EqSettings(private val context: Context) {
    private val enabledKey = booleanPreferencesKey("eq_enabled")
    private val presetKey = stringPreferencesKey("eq_preset")
    private val bandsKey = stringPreferencesKey("eq_bands")
    private val bassKey = intPreferencesKey("eq_bass")

    val enabledFlow: Flow<Boolean> =
        context.dataStore.data.map { it[enabledKey] ?: false }
    val presetFlow: Flow<String> =
        context.dataStore.data.map { it[presetKey] ?: "Normal" }
    val bandsFlow: Flow<List<Short>> =
        context.dataStore.data.map { prefs ->
            val raw = prefs[bandsKey] ?: return@map listOf(0, 0, 0, 0, 0)
            raw.split(",").mapNotNull { it.toShortOrNull() }
                .let { if (it.size == 5) it else listOf(0, 0, 0, 0, 0) }
        }
    val bassFlow: Flow<Int> =
        context.dataStore.data.map { it[bassKey] ?: 0 }

    suspend fun save(enabled: Boolean, preset: String, bands: List<Short>, bass: Int) {
        context.dataStore.edit { prefs ->
            prefs[enabledKey] = enabled
            prefs[presetKey] = preset
            prefs[bandsKey] = bands.joinToString(",")
            prefs[bassKey] = bass.coerceIn(0, 1000)
        }
    }
}

// ---------------------------------------------------------------------------
// Listas de reproducción y carpetas ocultas (DataStore, v1.2)
// ---------------------------------------------------------------------------

data class Playlist(val name: String, val songIds: List<Long>)

class PlaylistStore(private val context: Context) {
    private val playlistsKey = stringPreferencesKey("playlists_v1")
    private val hiddenKey = stringSetPreferencesKey("hidden_folders")

    val playlistsFlow: Flow<List<Playlist>> =
        context.dataStore.data.map { prefs ->
            val raw = prefs[playlistsKey] ?: return@map emptyList()
            if (raw.isBlank()) return@map emptyList()
            raw.split("\u001E").mapNotNull { entry ->
                val parts = entry.split("\u001F", limit = 2)
                if (parts.isEmpty() || parts[0].isBlank()) null
                else Playlist(
                    parts[0],
                    if (parts.size > 1 && parts[1].isNotBlank())
                        parts[1].split(",").mapNotNull { it.toLongOrNull() }
                    else emptyList()
                )
            }
        }
    val hiddenFoldersFlow: Flow<Set<String>> =
        context.dataStore.data.map { it[hiddenKey] ?: emptySet() }

    suspend fun savePlaylists(list: List<Playlist>) {
        context.dataStore.edit { prefs ->
            prefs[playlistsKey] = list.joinToString("\u001E") { pl ->
                pl.name.replace("\u001E", "").replace("\u001F", "") +
                    "\u001F" + pl.songIds.joinToString(",")
            }
        }
    }

    suspend fun saveHiddenFolders(set: Set<String>) {
        context.dataStore.edit { prefs -> prefs[hiddenKey] = set }
    }
}

// ---------------------------------------------------------------------------
// Color de las tarjetas (DataStore, v1.2): color fijo + transparencia.
// El usuario elige un color fijo de la lista y mueve un deslizador de
// transparencia de 0% (opaco) a 100% (casi transparente). Se guarda el
// nombre del color y la transparencia, y se aplica a todas las tarjetas.
// ---------------------------------------------------------------------------

val CardColorOptions: List<Pair<String, Color>> = listOf(
    "Multicolor" to MultiColor,
    "Blanco" to Color.White,
    "Claro" to LightBg,
    "Azul" to Color(0xFF1565FF),
    "Índigo" to Color(0xFF3F51B5),
    "Azul marino" to Color(0xFF000080),
    "Celeste" to Color(0xFF87CEFA),
    "Turquesa" to Color(0xFF40E0D0),
    "Verde" to NeonGreen,
    "Esmeralda" to Color(0xFF50C878),
    "Lima" to Color(0xFF8FD400),
    "Amarillo neón" to Color(0xFFDFFF00),
    "Amarillo" to Color(0xFFFFEE00),
    "Dorado" to Color(0xFFFFC700),
    "Naranja" to Color(0xFFFF8000),
    "Coral" to Color(0xFFFF6F61),
    "Rojo" to Color(0xFFE60000),
    "Vino" to Color(0xFF800020),
    "Rosa" to Color(0xFFFF8FB8),
    "Rosa neón" to Color(0xFFFF2E9A),
    "Fucsia" to Color(0xFFFF00FF),
    "Lavanda" to Color(0xFFB57EDC),
    "Morado" to Color(0xFF8E24AA),
    "Marrón" to Color(0xFF8B5A2B),
    "Gris" to Color(0xFF9E9E9E),
    "Negro" to Color.Black
)

class CardColorSettings(private val context: Context) {
    private val colorKey = stringPreferencesKey("card_color_name")
    private val transparencyKey = floatPreferencesKey("card_transparency")

    val colorNameFlow: Flow<String> =
        context.dataStore.data.map { it[colorKey] ?: "Blanco" }
    val transparencyFlow: Flow<Float> =
        context.dataStore.data.map { (it[transparencyKey] ?: 0f).coerceIn(0f, 1f) }

    suspend fun save(colorName: String, transparency: Float) {
        context.dataStore.edit { prefs ->
            prefs[colorKey] = colorName
            prefs[transparencyKey] = transparency.coerceIn(0f, 1f)
        }
    }
}

// ---------------------------------------------------------------------------
// Color de fondo de la app (DataStore, v1.3): igual que el de tarjetas,
// color fijo + transparencia, aplicado al fondo general de la app.
// Por defecto "Claro" (= LightBg), el fondo que ya tenía la app.
// ---------------------------------------------------------------------------

class BackgroundColorSettings(private val context: Context) {
    private val colorKey = stringPreferencesKey("bg_color_name")
    private val transparencyKey = floatPreferencesKey("bg_transparency")

    val colorNameFlow: Flow<String> =
        context.dataStore.data.map { it[colorKey] ?: "Claro" }
    val transparencyFlow: Flow<Float> =
        context.dataStore.data.map { (it[transparencyKey] ?: 0f).coerceIn(0f, 1f) }

    suspend fun save(colorName: String, transparency: Float) {
        context.dataStore.edit { prefs ->
            prefs[colorKey] = colorName
            prefs[transparencyKey] = transparency.coerceIn(0f, 1f)
        }
    }
}

// ---------------------------------------------------------------------------
// Color de las letras (DataStore, v1.7): igual que el de tarjetas y el
// de fondo, color fijo + transparencia, aplicado como color de texto
// principal de la app. Por defecto "Negro", el color de texto que ya
// tenía la app, así que si no se toca nada no cambia nada.
// ---------------------------------------------------------------------------

class TextColorSettings(private val context: Context) {
    private val colorKey = stringPreferencesKey("text_color_name")
    private val transparencyKey = floatPreferencesKey("text_transparency")

    val colorNameFlow: Flow<String> =
        context.dataStore.data.map { it[colorKey] ?: "Negro" }
    val transparencyFlow: Flow<Float> =
        context.dataStore.data.map { (it[transparencyKey] ?: 0f).coerceIn(0f, 1f) }

    suspend fun save(colorName: String, transparency: Float) {
        context.dataStore.edit { prefs ->
            prefs[colorKey] = colorName
            prefs[transparencyKey] = transparency.coerceIn(0f, 1f)
        }
    }
}

// ---------------------------------------------------------------------------
// Color de las carpetas (DataStore, v1.8): igual que el de tarjetas, el
// de fondo y el de letras, color fijo + transparencia, aplicado al icono
// de las carpetas de música y de video. Por defecto "Verde", el color
// que ya tenían las carpetas de música, así que si no se toca nada no
// cambia nada (las de video eran rosas y pasan a verde, igual que las
// de música; si Fran quiere el rosa de antes, lo elige en el diálogo).
// ---------------------------------------------------------------------------

class FolderColorSettings(private val context: Context) {
    private val colorKey = stringPreferencesKey("folder_color_name")
    private val transparencyKey = floatPreferencesKey("folder_transparency")

    val colorNameFlow: Flow<String> =
        context.dataStore.data.map { it[colorKey] ?: "Verde" }
    val transparencyFlow: Flow<Float> =
        context.dataStore.data.map { (it[transparencyKey] ?: 0f).coerceIn(0f, 1f) }

    suspend fun save(colorName: String, transparency: Float) {
        context.dataStore.edit { prefs ->
            prefs[colorKey] = colorName
            prefs[transparencyKey] = transparency.coerceIn(0f, 1f)
        }
    }
}

// ---------------------------------------------------------------------------
// Giro de pantalla (DataStore, v1.3): si está apagado, la app queda fija
// en vertical y el botón de giro no hace nada.
// ---------------------------------------------------------------------------

class RotationSettings(private val context: Context) {
    private val allowedKey = booleanPreferencesKey("rotation_allowed")

    val allowedFlow: Flow<Boolean> =
        context.dataStore.data.map { it[allowedKey] ?: true }

    suspend fun save(allowed: Boolean) {
        context.dataStore.edit { prefs -> prefs[allowedKey] = allowed }
    }
}

// ---------------------------------------------------------------------------
// Último elemento reproducido (DataStore, v2.0): lo que sonaba por última
// vez (canción o video, con su id, título, artista y la dirección del
// archivo). Se guarda cada vez que empieza algo y se borra con el STOP
// de verdad. Sirve para que la carátula no se pierda al cerrar la app
// por completo: la corrección de la 1.9 (última canción/video en
// memoria) se pierde cuando Android mata el proceso; con esto guardado,
// al recrearse el servicio la notificación y el bloqueo vuelven a
// mostrar el paisaje y el título de lo último que sonó, y el botón de
// reproducir lo retoma desde el principio.
// ---------------------------------------------------------------------------

data class LastPlayedItem(
    val type: String, // "song" o "video"
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val uriString: String,
    val durationMs: Long
)

class LastPlayedSettings(private val context: Context) {
    private val typeKey = stringPreferencesKey("last_played_type")
    private val idKey = longPreferencesKey("last_played_id")
    private val titleKey = stringPreferencesKey("last_played_title")
    private val artistKey = stringPreferencesKey("last_played_artist")
    private val albumKey = stringPreferencesKey("last_played_album")
    private val uriKey = stringPreferencesKey("last_played_uri")
    private val durationKey = longPreferencesKey("last_played_duration")

    val lastPlayedFlow: Flow<LastPlayedItem?> =
        context.dataStore.data.map { prefs ->
            val type = prefs[typeKey] ?: return@map null
            val uriString = prefs[uriKey] ?: return@map null
            LastPlayedItem(
                type = type,
                id = prefs[idKey] ?: -1L,
                title = prefs[titleKey] ?: "",
                artist = prefs[artistKey] ?: "",
                album = prefs[albumKey] ?: "",
                uriString = uriString,
                durationMs = prefs[durationKey] ?: 0L
            )
        }

    suspend fun saveSong(song: Song) {
        context.dataStore.edit { prefs ->
            prefs[typeKey] = "song"
            prefs[idKey] = song.id
            prefs[titleKey] = song.title
            prefs[artistKey] = song.artist
            prefs[albumKey] = song.album
            prefs[uriKey] = song.uri.toString()
            prefs[durationKey] = song.durationMs
        }
    }

    suspend fun saveVideo(video: VideoItem) {
        context.dataStore.edit { prefs ->
            prefs[typeKey] = "video"
            prefs[idKey] = video.id
            prefs[titleKey] = video.title
            prefs[artistKey] = "Video"
            prefs[albumKey] = ""
            prefs[uriKey] = video.uri.toString()
            prefs[durationKey] = video.durationMs
        }
    }

    suspend fun clear() {
        context.dataStore.edit { prefs ->
            prefs.remove(typeKey)
            prefs.remove(idKey)
            prefs.remove(titleKey)
            prefs.remove(artistKey)
            prefs.remove(albumKey)
            prefs.remove(uriKey)
            prefs.remove(durationKey)
        }
    }
}

// ---------------------------------------------------------------------------
// Estilo de visualización (DataStore, v1.2): 20 estilos (v2.6, ver
// Visualizers.kt) sobre los datos del AudioAnalyzer. Se guarda el nombre
// elegido y se aplica tanto en la tarjeta "Sonando ahora" como a pantalla
// completa.
// ---------------------------------------------------------------------------

class VisualizerSettings(private val context: Context) {
    private val styleKey = stringPreferencesKey("visualizer_style")

    val styleFlow: Flow<String> =
        context.dataStore.data.map { it[styleKey] ?: DefaultVisualizerStyle }

    suspend fun save(style: String) {
        context.dataStore.edit { prefs -> prefs[styleKey] = style }
    }
}

// ---------------------------------------------------------------------------
// Ecualizador real (android.media.audiofx) sobre el audioSessionId de ExoPlayer
// ---------------------------------------------------------------------------

object EqManager {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    var bandCount: Int = 5
        private set
    var minLevel: Short = -1500
        private set
    var maxLevel: Short = 1500
        private set
    // Últimos ajustes pedidos: se reaplican al conectar el ecualizador a
    // un audioSessionId nuevo (al arrancar el reproductor), porque el
    // Equalizer nuevo nace apagado y con niveles en 0.
    private var lastEnabled: Boolean = false
    private var lastLevels: List<Short> = listOf(0, 0, 0, 0, 0)
    private var lastBass: Int = 0

    fun attach(audioSessionId: Int) {
        release()
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        try {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = false
                bandCount = numberOfBands.toInt()
                val range = bandLevelRange
                if (range.size >= 2) {
                    minLevel = range[0]
                    maxLevel = range[1]
                }
            }
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = false }
            applyLevels(lastLevels)
            setBass(lastBass)
            setEnabled(lastEnabled)
        } catch (e: Exception) {
            release()
        }
    }

    fun release() {
        try { equalizer?.release() } catch (e: Exception) { }
        try { bassBoost?.release() } catch (e: Exception) { }
        equalizer = null
        bassBoost = null
    }

    /** Aplica niveles (5 valores); si el equipo tiene otro número de bandas,
     *  se reparten proporcionalmente. */
    fun applyLevels(levels: List<Short>) {
        lastLevels = levels
        val eq = equalizer ?: return
        try {
            val n = eq.numberOfBands.toInt()
            for (i in 0 until n) {
                val src = levels[(i * levels.size / n).coerceIn(0, levels.size - 1)]
                eq.setBandLevel(i.toShort(), src.coerceIn(minLevel, maxLevel))
            }
        } catch (e: Exception) { }
    }

    fun setEnabled(enabled: Boolean) {
        lastEnabled = enabled
        try { equalizer?.enabled = enabled } catch (e: Exception) { }
        try { bassBoost?.enabled = enabled } catch (e: Exception) { }
    }

    /** Fuerza del refuerzo de bajos: 0 a 1000. */
    fun setBass(strength: Int) {
        lastBass = strength.coerceIn(0, 1000)
        try { bassBoost?.setStrength(lastBass.toShort()) } catch (e: Exception) { }
    }
}

// ---------------------------------------------------------------------------
// Reproductor (singleton compartido por la UI, el servicio y el widget)
// ---------------------------------------------------------------------------

object PlayerManager {
    private var player: ExoPlayer? = null
    private var scope: CoroutineScope? = null
    private var attachedSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    // Contexto de la app (v2.0): se guarda en init() para poder leer y
    // escribir lo último que sonó en DataStore aunque quien lo pida no
    // tenga un contexto a mano (al parar, al cambiar de pista...).
    private var appContext: Context? = null

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()
    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()
    private val _shuffle = MutableStateFlow(false)
    val shuffle: StateFlow<Boolean> = _shuffle.asStateFlow()
    /** 0 = sin repetir, 1 = repetir lista, 2 = repetir una. */
    private val _repeatMode = MutableStateFlow(0)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    var playlist: List<Song> = emptyList()
        private set
    var currentIndex: Int = -1
        private set

    // Video en curso (v1.3): mismo ExoPlayer y mismo servicio que la
    // música, así que el audio sigue en segundo plano. Cuando no es
    // null, el reproductor está en modo video.
    private val _currentVideo = MutableStateFlow<VideoItem?>(null)
    val currentVideo: StateFlow<VideoItem?> = _currentVideo.asStateFlow()
    var videoPlaylist: List<VideoItem> = emptyList()
        private set
    var currentVideoIndex: Int = -1
        private set

    /**
     * Última canción/video con carátula (v1.9): se guarda cada vez que
     * empieza algo y NO se borra al navegar (volver a carpetas, cambiar
     * de sección, ir a listas...). La carátula de la notificación y del
     * bloqueo se sacaba solo del elemento actual, que se pone a null en
     * la ventana de transición al cambiar de canción/video (y al
     * recrearse el servicio): si la notificación se volvía a publicar
     * justo en esa ventana, salía sin imagen y nada la reparaba después.
     * Con este respaldo, la imagen se mantiene siempre mientras suene
     * algo. Solo se borra con el STOP de verdad, que quita la
     * notificación de todos modos.
     */
    private val _lastSong = MutableStateFlow<Song?>(null)
    val lastSong: StateFlow<Song?> = _lastSong.asStateFlow()
    private val _lastVideo = MutableStateFlow<VideoItem?>(null)
    val lastVideo: StateFlow<VideoItem?> = _lastVideo.asStateFlow()

    /**
     * Canción para la carátula (v1.9): la actual; si no hay ninguna en
     * este momento (ventana de transición al cambiar) y tampoco hay un
     * video actual, la última que sonó. Así el respaldo no pinta la
     * canción vieja mientras ya suena un video nuevo.
     */
    fun artworkSong(): Song? =
        _currentSong.value ?: if (_currentVideo.value == null) _lastSong.value else null

    /**
     * Video para la carátula (v1.9): el actual; si no hay ninguno en
     * este momento (ventana de transición) y tampoco hay una canción
     * actual, el último que sonó.
     */
    fun artworkVideo(): VideoItem? =
        _currentVideo.value ?: if (_currentSong.value == null) _lastVideo.value else null

    /**
     * Guarda lo último que sonó en DataStore (v2.0): se llama cada vez
     * que empieza una canción o un video (y al cambiar de pista). Así,
     * aunque Android mate el proceso al salir por completo de la app,
     * queda guardado qué sonaba y se puede recuperar al volver.
     */
    private fun persistLastPlayed(song: Song?, video: VideoItem?) {
        val ctx = appContext ?: return
        val s = scope ?: return
        s.launch {
            val store = LastPlayedSettings(ctx)
            if (song != null) store.saveSong(song)
            else if (video != null) store.saveVideo(video)
        }
    }

    /**
     * Recupera lo último que sonó de DataStore (v2.0): al recrearse el
     * servicio (o al volver a la app) después de que el proceso murió,
     * los flujos en memoria (_lastSong/_lastVideo) están vacíos y la
     * notificación saldría sin imagen ni título. Aquí se vuelven a
     * llenar con lo guardado, y además se vuelve a poner el elemento
     * en el reproductor (en pausa, sin sonar solo) para que la
     * MediaSession tenga sus metadatos y el bloqueo muestre el paisaje;
     * el botón de reproducir lo retoma desde el principio. Solo se
     * restaura si no hay nada en curso: nunca pisa lo que ya suena.
     * Al terminar se avisa con onRestored para volver a publicar la
     * notificación ya con la carátula.
     */
    fun restoreLastPlayed(context: Context, onRestored: (() -> Unit)? = null) {
        val ctx = context.applicationContext
        appContext = ctx
        val s = scope ?: CoroutineScope(Dispatchers.Main).also { scope = it }
        s.launch {
            val saved = try {
                LastPlayedSettings(ctx).lastPlayedFlow.first()
            } catch (e: Exception) {
                null
            }
            if (saved != null && saved.uriString.isNotBlank()) {
                val p = player
                if (saved.type == "video") {
                    if (_lastVideo.value == null) {
                        _lastVideo.value = VideoItem(
                            id = saved.id,
                            title = saved.title,
                            durationMs = saved.durationMs,
                            uri = Uri.parse(saved.uriString),
                            width = 0,
                            height = 0,
                            folder = ""
                        )
                    }
                    if (p != null && p.mediaItemCount == 0 &&
                        _currentSong.value == null && _currentVideo.value == null
                    ) {
                        val item = MediaItem.Builder()
                            .setUri(Uri.parse(saved.uriString))
                            .setMediaId("v0")
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(saved.title)
                                    .setArtist("Video")
                                    .setArtworkData(
                                        LandscapeArt.artworkBytesForVideo(_lastVideo.value!!),
                                        MediaMetadata.PICTURE_TYPE_FRONT_COVER
                                    )
                                    .build()
                            )
                            .build()
                        p.setMediaItems(listOf(item), 0, 0)
                        p.prepare()
                    }
                } else {
                    if (_lastSong.value == null) {
                        _lastSong.value = Song(
                            id = saved.id,
                            title = saved.title,
                            artist = saved.artist,
                            album = saved.album,
                            folder = "",
                            uri = Uri.parse(saved.uriString),
                            durationMs = saved.durationMs
                        )
                    }
                    if (p != null && p.mediaItemCount == 0 &&
                        _currentSong.value == null && _currentVideo.value == null
                    ) {
                        val item = MediaItem.Builder()
                            .setUri(Uri.parse(saved.uriString))
                            .setMediaId("0")
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(saved.title)
                                    .setArtist(saved.artist)
                                    .setAlbumTitle(saved.album)
                                    .setArtworkData(
                                        LandscapeArt.artworkBytesForSong(_lastSong.value!!),
                                        MediaMetadata.PICTURE_TYPE_FRONT_COVER
                                    )
                                    .build()
                            )
                            .build()
                        p.setMediaItems(listOf(item), 0, 0)
                        p.prepare()
                    }
                }
            }
            onRestored?.invoke()
        }
    }

    /**
     * Generación de reproducción (v1.8): sube cada vez que empieza una
     * canción o un video nuevo. Sirve para ignorar un STOP viejo que
     * llegue tarde: el intent de detener del servicio es asíncrono, así
     * que si entre pedir el stop y que el servicio lo reciba ya empezó
     * algo nuevo, ese stop ya no vale y no debe parar lo nuevo.
     */
    private val _playbackGeneration = MutableStateFlow(0)
    val playbackGeneration: StateFlow<Int> = _playbackGeneration.asStateFlow()

    /** STOP solo si no empezó nada nuevo desde que se pidió (v1.8). */
    fun stopPlaybackIfNotStartedSince(token: Int): Boolean {
        if (_playbackGeneration.value != token) return false
        stopPlayback()
        return true
    }

    // (v2.6) Tamaño REAL del video que reporta ExoPlayer (ya con la
    // rotación y la proporción de píxel aplicadas). Los datos de
    // MediaStore (VideoItem.width/height) no siempre traen la rotación:
    // un video grabado en vertical podía salir estirado o con bandas.
    private val _videoSize = MutableStateFlow(Pair(0, 0))
    val videoSize: StateFlow<Pair<Int, Int>> = _videoSize.asStateFlow()

    // (v2.6) Orden del modo aleatorio. Antes el botón "siguiente" elegía
    // una canción al azar por su cuenta, pero ExoPlayer también tenía su
    // propio orden aleatorio: al terminar una canción sonaba una distinta
    // a la que habría dado el botón. Ahora hay un solo orden, compartido.
    private var shuffleOrder: IntArray = IntArray(0)

    private fun rebuildShuffle(first: Int) {
        val p = player ?: return
        val n = playlist.size
        if (n == 0 || p.mediaItemCount != n) {
            shuffleOrder = IntArray(0)
            return
        }
        val start = first.coerceIn(0, n - 1)
        val rest = (0 until n).filter { it != start }.shuffled()
        shuffleOrder = (listOf(start) + rest).toIntArray()
        ShuffleHelper.apply(p, shuffleOrder)
    }

    /** Publica de nuevo el widget de la pantalla principal (v2.6). */
    private fun refreshWidget() {
        val ctx = appContext ?: return
        try {
            MusicWidget.updateAll(ctx)
        } catch (e: Exception) {
            // Sin widget en la pantalla principal no hay nada que actualizar.
        }
    }

    fun pause() {
        player?.pause()
    }

    /**
     * STOP de verdad (v1.4): detiene por completo la reproducción, tanto
     * de música como de video. No es pausa: se para el reproductor, se
     * libera la cola (lista y video) y se borra lo que estaba sonando,
     * así que la notificación y la tarjeta "Sonando ahora" desaparecen.
     * El servicio se quita con MusicService.stop(context).
     */
    fun stopPlayback() {
        val p = player
        p?.stop()
        p?.clearMediaItems()
        p?.setVideoSurfaceView(null)
        lastVideoSurface = null
        playlist = emptyList()
        currentIndex = -1
        videoPlaylist = emptyList()
        currentVideoIndex = -1
        _currentSong.value = null
        _currentVideo.value = null
        // (v1.9) Al parar de verdad también se borra la última carátula:
        // la notificación se quita, así que nada viejo debe reaparecer.
        _lastSong.value = null
        _lastVideo.value = null
        // (v2.0) También se borra lo último guardado: si no, al volver
        // a abrir la app reaparecería la carátula de algo ya detenido.
        appContext?.let { ctx ->
            scope?.launch { LastPlayedSettings(ctx).clear() }
        }
        _positionMs.value = 0L
        _durationMs.value = 0L
        _isPlaying.value = false
        _videoSize.value = Pair(0, 0)
        shuffleOrder = IntArray(0)
        player?.shuffleModeEnabled = false
        AudioAnalyzer.clear()
        refreshWidget()
    }

    /** Superficie donde se dibuja el video; null = solo audio (segundo plano). */
    private var lastVideoSurface: SurfaceView? = null

    fun setVideoSurface(view: SurfaceView?) {
        lastVideoSurface = view
        player?.setVideoSurfaceView(view)
    }

    /**
     * Quita la superficie de video y la olvida (v1.8): al empezar una
     * canción, la superficie del video queda suelta; si no se olvida,
     * reattachVideoSurface la volvería a enganchar ya muerta y el
     * siguiente video se oiría pero no se vería (pantalla negra).
     */
    fun clearVideoSurface() {
        lastVideoSurface = null
        player?.setVideoSurfaceView(null)
    }

    /**
     * Quita la superficie solo si es la actual (v2.3): al cambiar de la
     * pantalla completa estilo TikTok a la vista normal (o al revés), la
     * pantalla vieja se destruía y soltaba la superficie aunque la nueva
     * ya se había enganchado; el video quedaba en negro y no se podía
     * poner otro hasta detenerlo todo. Ahora la pantalla vieja solo
     * suelta su propia superficie, nunca la nueva.
     */
    fun clearVideoSurfaceIfCurrent(view: SurfaceView?) {
        if (view != null && lastVideoSurface === view) {
            lastVideoSurface = null
            player?.setVideoSurfaceView(null)
        }
    }

    /**
     * Reengancha la imagen del video (v1.4): al volver de la ventanita
     * flotante (PiP) a la app, Android puede haber soltado la superficie
     * del SurfaceView; sin volver a engancharla, el video sigue solo con
     * el audio. Se llama al salir del modo PiP y cuando se crea una
     * superficie nueva (SurfaceHolder.Callback en las pantallas de video).
     */
    fun reattachVideoSurface() {
        val view = lastVideoSurface ?: return
        player?.setVideoSurfaceView(null)
        player?.setVideoSurfaceView(view)
    }

    fun init(context: Context) {
        if (player != null) return
        val appContext = context.applicationContext
        this.appContext = appContext
        // (v2.6) El reproductor usa VizRenderersFactory (analizador de
        // audio para las visualizaciones, sin permiso de micrófono) y
        // maneja el foco de audio: se pausa solo con una llamada u otra
        // app, y también al desconectar los audífonos (antes seguía
        // sonando por la bocina). WAKE_MODE_LOCAL mantiene el procesador
        // despierto con la pantalla apagada.
        player = ExoPlayer.Builder(appContext, VizRenderersFactory(appContext))
            .setAudioAttributes(
                androidx.media3.common.AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build().apply {
            setWakeMode(C.WAKE_MODE_LOCAL)
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                    _durationMs.value = duration
                    refreshWidget()
                }

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        val ratio = if (videoSize.pixelWidthHeightRatio > 0f)
                            videoSize.pixelWidthHeightRatio else 1f
                        var w = Math.round(videoSize.width * ratio)
                        var h = videoSize.height
                        if (videoSize.unappliedRotationDegrees == 90 ||
                            videoSize.unappliedRotationDegrees == 270
                        ) {
                            val tmp = w; w = h; h = tmp
                        }
                        _videoSize.value = Pair(w, h)
                    }
                }

                override fun onPlaybackStateChanged(state: Int) {
                    _durationMs.value = duration
                    if (state == Player.STATE_ENDED) {
                        if (_repeatMode.value == 2) {
                            seekTo(0)
                            play()
                        }
                    }
                }

                // Si un archivo no se puede reproducir (se borró, se movió
                // o se dañó), el reproductor se quedaba en error y no sonaba
                // nada hasta que se elegía otra canción o video a mano.
                // Ahora se salta solo al siguiente de la lista (canción o
                // video) y avisa con un mensaje; si era el último, se detiene.
                override fun onPlayerError(error: PlaybackException) {
                    val p = player ?: return
                    val ctx = appContext
                    if (ctx != null) {
                        Toast.makeText(
                            ctx,
                            "No se pudo reproducir este archivo, se pasó al siguiente",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    if (_currentVideo.value != null) {
                        if (currentVideoIndex < videoPlaylist.size - 1) {
                            p.seekToNextMediaItem()
                            p.prepare()
                            p.play()
                        } else {
                            p.stop()
                        }
                        return
                    }
                    if (playlist.isEmpty()) {
                        p.stop()
                        return
                    }
                    if (_shuffle.value) {
                        // (v2.6) Tras un error sigue el orden aleatorio compartido.
                        if (shuffleOrder.size != playlist.size) rebuildShuffle(currentIndex)
                        val pos = shuffleOrder.indexOf(currentIndex)
                        val nextIdx = if (pos >= 0 && pos < shuffleOrder.size - 1) shuffleOrder[pos + 1]
                            else (playlist.indices - currentIndex).randomOrNull()
                        if (nextIdx != null) {
                            p.seekTo(nextIdx, 0)
                            p.prepare()
                            p.play()
                        } else {
                            p.stop()
                        }
                    } else if (currentIndex < playlist.size - 1) {
                        p.seekToNextMediaItem()
                        p.prepare()
                        p.play()
                    } else {
                        p.stop()
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val rawId = mediaItem?.mediaId
                    if (rawId != null && rawId.startsWith("v")) {
                        // Video: mediaId "v0", "v1"... (índice en videoPlaylist).
                        val idx = rawId.removePrefix("v").toIntOrNull()
                        if (idx != null && idx in videoPlaylist.indices) {
                            currentVideoIndex = idx
                            _currentVideo.value = videoPlaylist[idx]
                            _lastVideo.value = videoPlaylist[idx]
                            // (v2.0) Al avanzar de video también se guarda
                            // lo último que sonó, por si se cierra la app.
                            persistLastPlayed(null, videoPlaylist[idx])
                        }
                    } else {
                        val idx = rawId?.toIntOrNull()
                        if (idx != null && idx in playlist.indices) {
                            currentIndex = idx
                            _currentSong.value = playlist[idx]
                            _lastSong.value = playlist[idx]
                            // (v2.0) Al avanzar de canción también se
                            // guarda lo último que sonó.
                            persistLastPlayed(playlist[idx], null)
                        }
                    }
                    _durationMs.value = duration
                    // (v2.4) Al cambiar de canción o video se vuelve a
                    // publicar la notificación con la carátula nueva:
                    // el servicio también la actualiza con su propio
                    // listener, pero si el servicio se creó antes que la
                    // actividad, su listener corría antes de que se
                    // actualizara la canción actual y la imagen quedaba
                    // trabada en la anterior. Aquí la canción ya está
                    // actualizada, así que la notificación sale con el
                    // paisaje que toca, en la barra y en el bloqueo.
                    refreshWidget()
                    MusicService.start(appContext)
                }
            })
        }
        scope = CoroutineScope(Dispatchers.Main).also { s ->
            s.launch {
                while (true) {
                    val p = player
                    if (p != null) {
                        _positionMs.value = p.currentPosition
                        _durationMs.value = if (p.duration > 0) p.duration else _durationMs.value
                        if (p.audioSessionId != C.AUDIO_SESSION_ID_UNSET &&
                            p.audioSessionId != attachedSessionId
                        ) {
                            attachedSessionId = p.audioSessionId
                            EqManager.attach(p.audioSessionId)
                        }
                    }
                    // (v2.6) Más seguido al sonar (barra de progreso más
                    // fluida) y más espaciado en pausa (menos batería).
                    delay(if (_isPlaying.value) 250L else 600L)
                }
            }
        }
    }

    fun playerOrNull(): ExoPlayer? = player

    fun loadPlaylist(songs: List<Song>, startIndex: Int, context: Context) {
        init(context)
        val p = player ?: return
        // Al sonar una canción se sale del modo video (y se quita la
        // imagen). Si el video estaba en la ventanita PiP, la app sale
        // de la ventanita y vuelve a pantalla completa.
        if (Build.VERSION.SDK_INT >= 26 && context is Activity &&
            context.isInPictureInPictureMode
        ) {
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            context.startActivity(intent)
        }
        _currentVideo.value = null
        videoPlaylist = emptyList()
        currentVideoIndex = -1
        // (v1.8) Se suelta la superficie Y se olvida: si solo se suelta,
        // reattachVideoSurface la reengancharía ya muerta y el siguiente
        // video se oiría pero no se vería.
        clearVideoSurface()
        _playbackGeneration.value += 1
        playlist = songs
        currentIndex = startIndex.coerceIn(0, songs.size - 1)
        val items = songs.mapIndexed { i, song ->
            // Carátula: un paisaje distinto por canción (LandscapeArt).
            // La MediaSession la muestra en la pantalla de bloqueo; la
            // notificación usa el mismo paisaje como icono grande.
            // Solo hay 30 paisajes y se guardan en caché, así que no se
            // vuelve a dibujar nada aunque la lista tenga muchas canciones.
            MediaItem.Builder().setUri(song.uri).setMediaId(i.toString())
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkData(
                            LandscapeArt.artworkBytesForSong(song),
                            MediaMetadata.PICTURE_TYPE_FRONT_COVER
                        )
                        .build()
                )
                .build()
        }
        p.setMediaItems(items, currentIndex, 0)
        // (v2.6) Un solo orden aleatorio, compartido con ExoPlayer.
        if (_shuffle.value) {
            rebuildShuffle(currentIndex)
            p.shuffleModeEnabled = true
        } else {
            p.shuffleModeEnabled = false
        }
        p.prepare()
        p.play()
        _currentSong.value = songs[currentIndex]
        _lastSong.value = songs[currentIndex]
        // (v2.0) Se guarda lo último que sonó, por si se cierra la app
        // por completo y hay que recuperar la carátula al volver.
        persistLastPlayed(songs[currentIndex], null)
        refreshWidget()
        MusicService.start(context)
    }

    fun playSong(song: Song, allSongs: List<Song>, context: Context) {
        val idx = allSongs.indexOf(song)
        if (idx >= 0) loadPlaylist(allSongs, idx, context)
    }

    // ---- Video (v1.3): mismo reproductor y servicio que la música ----
    // Al poner un video, la canción que sonaba se detiene sola porque es
    // el mismo ExoPlayer; el servicio en primer plano mantiene el audio
    // aunque se apague la pantalla o se minimice la app. La imagen solo
    // se ve mientras la pantalla de video está abierta (superficie);
    // al cerrarla se quita la superficie pero el audio sigue.
    fun playVideo(context: Context, video: VideoItem, allVideos: List<VideoItem>) {
        init(context)
        val p = player ?: return
        // Al poner un video, la canción que sonaba se DETIENE por
        // completo (v1.4): se borra la lista de música y lo que sonaba,
        // no solo se pausa.
        _currentSong.value = null
        playlist = emptyList()
        currentIndex = -1
        _playbackGeneration.value += 1
        videoPlaylist = allVideos
        currentVideoIndex = allVideos.indexOf(video).coerceAtLeast(0)
        val items = allVideos.mapIndexed { i, item ->
            MediaItem.Builder().setUri(item.uri).setMediaId("v$i")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(item.title)
                        .setArtist("Video")
                        // (v1.8) Carátula del video: un paisaje como el de
                        // las canciones, para que la pantalla de bloqueo
                        // muestre la imagen del video y no quede en blanco
                        // al cambiar de sección o de video.
                        .setArtworkData(
                            LandscapeArt.artworkBytesForVideo(item),
                            MediaMetadata.PICTURE_TYPE_FRONT_COVER
                        )
                        .build()
                )
                .build()
        }
        p.setMediaItems(items, currentVideoIndex, 0)
        // (v2.6) El aleatorio es solo de música: en videos ExoPlayer
        // avanzaba en un orden al azar mientras el botón iba en orden.
        p.shuffleModeEnabled = false
        shuffleOrder = IntArray(0)
        p.prepare()
        p.play()
        _currentVideo.value = allVideos[currentVideoIndex]
        _lastVideo.value = allVideos[currentVideoIndex]
        // (v2.0) Se guarda lo último que sonó, por si se cierra la app
        // por completo y hay que recuperar la carátula al volver.
        persistLastPlayed(null, allVideos[currentVideoIndex])
        MusicService.start(context)
    }

    fun nextVideo(context: Context) {
        val p = player ?: return
        if (videoPlaylist.isEmpty()) return
        // (v2.5) Avance por índice directo: seekToNextMediaItem no
        // avanza cuando está activo "Repetir una" y el botón de
        // siguiente parecía trabado. Con repetir lista, al final se
        // vuelve al principio; sin repetir, al final no avanza.
        val nextIdx = if (currentVideoIndex < videoPlaylist.size - 1) currentVideoIndex + 1
            else if (_repeatMode.value == 1) 0 else return
        p.seekTo(nextIdx, 0)
        p.prepare()
        p.play()
        MusicService.start(context)
    }

    fun previousVideo(context: Context) {
        val p = player ?: return
        if (videoPlaylist.isEmpty()) return
        if (p.currentPosition > 3000) {
            p.seekTo(0)
        } else {
            val prevIdx = if (currentVideoIndex > 0) currentVideoIndex - 1
                else if (_repeatMode.value == 1) videoPlaylist.size - 1 else return
            p.seekTo(prevIdx, 0)
        }
        p.prepare()
        p.play()
        MusicService.start(context)
    }

    fun togglePlayPause(context: Context) {
        val p = player ?: return
        if (p.isPlaying) p.pause() else {
            // (v2.7) Al terminar un video o la última canción, el
            // reproductor queda en STATE_ENDED con playWhenReady aún en
            // true: play() no hacía nada y había que regresar la barra al
            // inicio a mano. Ahora se vuelve al principio y se reproduce.
            if (p.playbackState == Player.STATE_ENDED) {
                p.seekTo(p.currentMediaItemIndex, 0L)
            } else if (p.playbackState == Player.STATE_IDLE && p.mediaItemCount > 0) {
                p.prepare()
            }
            p.play()
            MusicService.start(context)
        }
    }

    fun next(context: Context) {
        val p = player ?: return
        if (_currentVideo.value != null) {
            nextVideo(context)
            return
        }
        if (playlist.isEmpty()) return
        if (_shuffle.value) {
            if (shuffleOrder.size != playlist.size) rebuildShuffle(currentIndex)
            val pos = shuffleOrder.indexOf(currentIndex)
            val nextIdx = if (pos >= 0 && pos < shuffleOrder.size - 1) {
                shuffleOrder[pos + 1]
            } else {
                // Se acabó el orden: se vuelve a mezclar y sigue sonando.
                val nx = (playlist.indices - currentIndex).randomOrNull() ?: currentIndex
                rebuildShuffle(nx)
                nx
            }
            p.seekTo(nextIdx, 0)
        } else {
            // (v2.5) Avance por índice directo, como en los videos: con
            // "Repetir una" activo, seekToNextMediaItem no avanza y el
            // botón parecía trabado. Con repetir lista, al final se
            // vuelve al principio; sin repetir, al final no avanza.
            val nextIdx = if (currentIndex < playlist.size - 1) currentIndex + 1
                else if (_repeatMode.value == 1) 0 else return
            p.seekTo(nextIdx, 0)
        }
        p.prepare()
        p.play()
        MusicService.start(context)
    }

    fun previous(context: Context) {
        val p = player ?: return
        if (_currentVideo.value != null) {
            previousVideo(context)
            return
        }
        if (playlist.isEmpty()) return
        if (p.currentPosition > 3000) {
            p.seekTo(0)
        } else if (_shuffle.value) {
            if (shuffleOrder.size != playlist.size) rebuildShuffle(currentIndex)
            val pos = shuffleOrder.indexOf(currentIndex)
            if (pos > 0) p.seekTo(shuffleOrder[pos - 1], 0)
            else if (_repeatMode.value == 1 && shuffleOrder.isNotEmpty()) p.seekTo(shuffleOrder.last(), 0)
            else p.seekTo(0)
        } else {
            val prevIdx = if (currentIndex > 0) currentIndex - 1
                else if (_repeatMode.value == 1) playlist.size - 1 else return
            p.seekTo(prevIdx, 0)
        }
        p.prepare()
        p.play()
        MusicService.start(context)
    }

    fun seekTo(ms: Long) {
        player?.seekTo(ms.coerceIn(0, (player?.duration ?: 0).coerceAtLeast(0)))
    }

    fun toggleShuffle() {
        _shuffle.value = !_shuffle.value
        val p = player ?: return
        // (v2.6) Solo aplica a música; en video el botón se queda marcado
        // pero no cambia el orden de los videos.
        if (_shuffle.value && _currentVideo.value == null && playlist.isNotEmpty()) {
            rebuildShuffle(currentIndex)
            p.shuffleModeEnabled = true
        } else {
            p.shuffleModeEnabled = false
        }
    }

    fun cycleRepeat() {
        _repeatMode.value = (_repeatMode.value + 1) % 3
        player?.repeatMode = when (_repeatMode.value) {
            1 -> Player.REPEAT_MODE_ALL
            2 -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun repeatLabel(): String = when (_repeatMode.value) {
        1 -> "Repetir lista"
        2 -> "Repetir una"
        else -> "Sin repetir"
    }
}

// ---------------------------------------------------------------------------
// Lectura de canciones del teléfono (MediaStore, música local)
// ---------------------------------------------------------------------------

fun loadSongs(context: Context): List<Song> {
    val out = mutableListOf<Song>()
    val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.DATA
    )
    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND " +
        "${MediaStore.Audio.Media.DURATION} > 0"
    val sort = "${MediaStore.Audio.Media.TITLE} ASC"
    try {
        context.contentResolver.query(uri, projection, selection, null, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val path = cursor.getString(dataCol) ?: continue
                val folder = File(path).parent ?: ""
                out.add(
                    Song(
                        id = id,
                        title = cursor.getString(titleCol) ?: "Sin título",
                        artist = cursor.getString(artistCol) ?: "Artista desconocido",
                        album = cursor.getString(albumCol) ?: "",
                        folder = folder,
                        uri = ContentUris.withAppendedId(uri, id),
                        durationMs = cursor.getLong(durCol)
                    )
                )
            }
        }
    } catch (e: Exception) {
        // Sin permiso o sin música: se devuelve la lista vacía y la UI lo explica.
    }
    return out
}

// ---------------------------------------------------------------------------
// Videos del teléfono (MediaStore.Video, v1.3): MP4, MKV, WebM, 3GP y
// demás formatos comunes los reproduce ExoPlayer sin nada extra.
// Se usa el MISMO ExoPlayer y el MISMO servicio en primer plano que la
// música, así que el audio del video sigue sonando en segundo plano
// (al minimizar la app o apagar la pantalla), con los controles en la
// notificación, como YouTube Premium. Al volver a la app se retoma la
// imagen con "Ver video".
// ---------------------------------------------------------------------------

data class VideoItem(
    val id: Long,
    val title: String,
    val durationMs: Long,
    val uri: Uri,
    val width: Int,
    val height: Int,
    // Carpeta del video (v1.4): los videos se agrupan por carpeta como
    // la música y se pueden ocultar/mostrar con las mismas carpetas
    // ocultas.
    val folder: String
) {
    val folderName: String
        get() = File(folder).name.ifBlank { "Sin carpeta" }
}

fun loadVideos(context: Context): List<VideoItem> {
    val out = mutableListOf<VideoItem>()
    val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.TITLE,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.WIDTH,
        MediaStore.Video.Media.HEIGHT,
        MediaStore.Video.Media.DATA
    )
    val selection = "${MediaStore.Video.Media.DURATION} > 0"
    val sort = "${MediaStore.Video.Media.TITLE} ASC"
    try {
        context.contentResolver.query(uri, projection, selection, null, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            while (cursor.moveToNext()) {
                out.add(
                    VideoItem(
                        id = cursor.getLong(idCol),
                        title = cursor.getString(titleCol) ?: "Sin título",
                        durationMs = cursor.getLong(durCol),
                        uri = ContentUris.withAppendedId(uri, cursor.getLong(idCol)),
                        width = cursor.getInt(widthCol),
                        height = cursor.getInt(heightCol),
                        folder = File(cursor.getString(dataCol) ?: "").parent ?: ""
                    )
                )
            }
        }
    } catch (e: Exception) {
        // Sin permiso o sin videos: se devuelve la lista vacía y la UI lo explica.
    }
    return out
}

fun audioPermission(): String =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

fun hasAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, audioPermission()) ==
        PackageManager.PERMISSION_GRANTED

// Permiso de notificaciones (Android 13+): sin él, en Android 13+ el
// sistema bloquea la notificación del servicio y no sale el reproductor
// ni en la barra de notificaciones ni en la pantalla de bloqueo.
fun notificationPermission(): String? =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null

fun hasNotificationPermission(context: Context): Boolean {
    val permission = notificationPermission() ?: return true
    return ContextCompat.checkSelfPermission(context, permission) ==
        PackageManager.PERMISSION_GRANTED
}

// Permiso de video (Android 13+): READ_MEDIA_VIDEO es un permiso aparte
// de READ_MEDIA_AUDIO. En Android 12 o menos, el permiso de
// almacenamiento (READ_EXTERNAL_STORAGE) ya cubre los videos.
fun videoPermission(): String? =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else null

fun hasVideoPermission(context: Context): Boolean {
    val permission = videoPermission() ?: return hasAudioPermission(context)
    return ContextCompat.checkSelfPermission(context, permission) ==
        PackageManager.PERMISSION_GRANTED
}

/** Permisos que se piden juntos al abrir la app: audio + video + notificaciones. */
fun permissionsToRequest(): Array<String> {
    val list = mutableListOf(audioPermission())
    videoPermission()?.let { list.add(it) }
    notificationPermission()?.let { list.add(it) }
    return list.toTypedArray()
}

// ---------------------------------------------------------------------------
// Actividad principal
// ---------------------------------------------------------------------------

class MainActivity : ComponentActivity() {
    companion object {
        // Puente entre la Activity (onUserLeaveHint /
        // onPictureInPictureModeChanged) y Compose: si la pantalla de
        // video está abierta y si la app está en la ventanita PiP.
        val isInPipFlow = MutableStateFlow(false)
        var videoScreenOpen: Boolean = false
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        PlayerManager.init(this)
        // (v2.0) Si la app se cerró por completo y había algo sonando,
        // se recupera lo último guardado para la carátula.
        PlayerManager.restoreLastPlayed(this)
        // v1.5: Cast quitado — en la 1.4 hacía que la app se cerrara al
        // abrir en el teléfono de Fran, así que la transmisión a TV
        // queda desactivada hasta encontrar una forma segura de ponerla.
        setContent {
            // (v2.8) Tema moderno: esquinas más redondeadas y colores
            // morados; los colores de tarjetas, fondo y letras elegidos
            // en Ajustes siguen mandando.
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = NeonPurple,
                    secondary = NeonPink,
                    background = LightBg,
                    surface = Color.White,
                    surfaceVariant = Color(0xFFF1EAFB)
                ),
                shapes = Shapes(
                    extraSmall = RoundedCornerShape(12.dp),
                    small = RoundedCornerShape(14.dp),
                    medium = RoundedCornerShape(18.dp),
                    large = RoundedCornerShape(22.dp),
                    extraLarge = RoundedCornerShape(28.dp)
                )
            ) {
                ShenlongPlayMusicApp()
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Botón de inicio con un video reproduciéndose a pantalla
        // completa: la app entra en modo Picture-in-Picture y el video
        // sigue viéndose en una ventanita flotante por encima de otras
        // apps, que Android deja mover y cambiar de tamaño arrastrando
        // sus esquinas. Al pulsar la ventanita se vuelve a pantalla
        // completa (acción por defecto de Android).
        if (videoScreenOpen && PlayerManager.isPlaying.value) {
            enterPip()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipFlow.value = isInPictureInPictureMode
        if (isInPictureInPictureMode) updatePipParams()
        else {
            // Al volver de la ventanita a la app (v1.4): se vuelve a
            // enganchar la imagen del video, que si no solo sonaría el
            // audio. La pantalla de video también lo reengancha al
            // recomponerse (LaunchedEffect en isInPip).
            PlayerManager.reattachVideoSurface()
        }
    }

    /** Parámetros PiP: ventana 16:9 con el botón play/pausa. */
    private fun pipParams(): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < 26) return null
        val isPlaying = PlayerManager.isPlaying.value
        val action = RemoteAction(
            Icon.createWithResource(
                this,
                if (isPlaying) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            ),
            if (isPlaying) "Pausa" else "Reproducir",
            if (isPlaying) "Pausar el video" else "Reproducir el video",
            MusicService.actionIntent(this, MusicService.ACTION_PLAY_PAUSE)
        )
        return PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(listOf(action))
            .build()
    }

    fun enterPip() {
        if (Build.VERSION.SDK_INT < 26) return
        if (isInPictureInPictureMode) return
        try {
            pipParams()?.let { enterPictureInPictureMode(it) }
        } catch (e: Exception) {
            // Si el teléfono no permite PiP (por ejemplo, está
            // desactivado en ajustes), el video sigue en segundo plano
            // solo con el audio, como ya hacía la v1.3.
        }
    }

    /** Actualiza el botón play/pausa de la ventanita al cambiar el estado. */
    fun updatePipParams() {
        if (Build.VERSION.SDK_INT < 26) return
        if (!isInPictureInPictureMode) return
        try {
            pipParams()?.let { setPictureInPictureParams(it) }
        } catch (e: Exception) {
            // Sin PiP activo no hay nada que actualizar.
        }
    }

    /** Saca a la app de la ventanita PiP y la vuelve a pantalla completa. */
    fun exitPip() {
        if (Build.VERSION.SDK_INT < 26) return
        if (!isInPictureInPictureMode) return
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        startActivity(intent)
    }

    /**
     * Pantalla completa de verdad (v1.6 video, v1.8 visualizador de
     * música): en horizontal se ocultan la barra de estado (batería,
     * señal, hora) y la barra de navegación, y la pantalla ocupa todo.
     * Al salir de pantalla completa (o volver a vertical, o entrar en
     * PiP) vuelven a aparecer. Con BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE,
     * deslizar desde el borde las muestra un momento sin salir.
     */
    fun setImmersiveMode(fullscreen: Boolean) {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, !fullscreen)
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (fullscreen) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        } catch (e: Exception) {
            // Si el teléfono no deja ocultar las barras, el video se
            // sigue viendo igual que antes, solo con las barras visibles.
        }
    }
}

@Composable
fun ShenlongPlayMusicApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val eqSettings = remember { EqSettings(context) }

    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var hasPermission by remember { mutableStateOf(hasAudioPermission(context)) }
    var hasNotifPermission by remember { mutableStateOf(hasNotificationPermission(context)) }
    var query by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showFolders by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var showEq by remember { mutableStateOf(false) }
    var showPlaylists by remember { mutableStateOf(false) }
    // Videos (v1.3): lista propia y video cuya pantalla está abierta.
    // playingVideo == null pero currentVideo != null = video sonando en
    // segundo plano (solo audio); se retoma con "Ver video".
    var showVideos by remember { mutableStateOf(false) }
    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var hasVideoPermission by remember { mutableStateOf(hasVideoPermission(context)) }
    var playingVideo by remember { mutableStateOf<VideoItem?>(null) }
    // ¿Estaba abierta la pantalla de video al entrar en la ventanita
    // PiP? Solo en ese caso se vuelve a abrir al salir de PiP (v1.4):
    // si el usuario cerró el video a propósito, no se reabre.
    var pipVideoScreenOpen by remember { mutableStateOf(false) }
    // Modo de ajuste del video (v1.6, 6 modos en v2.4): 0 = Normal (se
    // ve completo sin recortar), 1 = Rellenar (llena la pantalla aunque
    // recorte un poco), 2 = Original (tamaño real del video), 3 = Ancho
    // completo (el ancho llena la pantalla, se recorta arriba y abajo
    // si hace falta), 4 = Alto completo (el alto llena la pantalla, se
    // recorta a los lados si hace falta), 5 = Estirar (llena la
    // pantalla estirando el video, sin respetar su proporción). Se
    // cambia con el botón de ajuste en los controles del video. Cada
    // video abre en Normal (v2.2): al cambiar de video se vuelve al
    // modo Normal, en vertical y en horizontal, en estilo YouTube y en
    // estilo TikTok.
    var videoResizeMode by remember { mutableStateOf(0) }
    // (v2.7) true si el usuario cambió el modo a mano con el botón de
    // ajuste: mientras sea así, el modo automático no lo pisa.
    var modeChosenByUser by remember { mutableStateOf(false) }
    fun cycleVideoResizeMode() {
        modeChosenByUser = true
        videoResizeMode = (videoResizeMode + 1) % 6
    }
    // Pantalla completa en vertical estilo TikTok (v2.0): los videos
    // tipo reel, que son verticales, en el reproductor en línea (franja
    // 16:9) quedaban con bandas negras a los lados o recortados mal al
    // girar. Ahora el botón de pantalla completa abre el video en
    // vertical a toda la pantalla, llenándola sin bandas (modo Rellenar
    // forzado al entrar, como en TikTok), con los controles encima que
    // se esconden solos a los 3 segundos. Al salir se devuelve el modo
    // de ajuste que tenía antes. El botón de giro dentro de la pantalla
    // completa sigue llevando a horizontal.
    var videoVerticalFullscreen by remember { mutableStateOf(false) }
    var resizeModeBeforeVerticalFullscreen by remember { mutableStateOf<Int?>(null) }
    // (v2.7) Modo de entrada a la pantalla completa vertical según el
    // video: uno vertical (tipo reel) se llena (Rellenar), pero uno
    // horizontal (una película, un video largo) se queda en Normal. Antes
    // todos entraban en Rellenar y los horizontales salían ampliados y
    // recortados, y había que cambiar el modo a mano.
    fun autoVerticalMode(): Int {
        val real = PlayerManager.videoSize.value
        val meta = PlayerManager.currentVideo.value
        val w = if (real.first > 0 && real.second > 0) real.first else (meta?.width ?: 0)
        val h = if (real.first > 0 && real.second > 0) real.second else (meta?.height ?: 0)
        return if (w > 0 && h > 0 && w > h) 0 else 1
    }
    fun enterVideoVerticalFullscreen() {
        if (!videoVerticalFullscreen) {
            resizeModeBeforeVerticalFullscreen = videoResizeMode
            modeChosenByUser = false
            videoResizeMode = autoVerticalMode()
        }
        videoVerticalFullscreen = true
    }
    fun exitVideoVerticalFullscreen() {
        videoVerticalFullscreen = false
        resizeModeBeforeVerticalFullscreen?.let { videoResizeMode = it }
        resizeModeBeforeVerticalFullscreen = null
    }
    // Carpeta de videos elegida (v1.4): null = lista de carpetas.
    var selectedVideoFolder by remember { mutableStateOf<String?>(null) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    // Donación (v2.2): solo en Ajustes, como en Biblia SL, con la imagen
    // de la Cuenta Nu y los botones para copiar las cuentas.
    var showDonation by remember { mutableStateOf(false) }
    var selectedPlaylist by remember { mutableStateOf<String?>(null) }
    var showHiddenFolders by remember { mutableStateOf(false) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }
    val playlistStore = remember { PlaylistStore(context) }
    val cardColorSettings = remember { CardColorSettings(context) }
    var cardColorName by remember { mutableStateOf("Blanco") }
    var cardTransparency by remember { mutableStateOf(0f) }
    var showCardColorDialog by remember { mutableStateOf(false) }
    // Color de fondo (v1.3) y giro de pantalla (v1.3).
    val bgColorSettings = remember { BackgroundColorSettings(context) }
    var bgColorName by remember { mutableStateOf("Claro") }
    var bgTransparency by remember { mutableStateOf(0f) }
    var showBgColorDialog by remember { mutableStateOf(false) }
    // Color de letras (v1.7): igual que el de tarjetas y el de fondo.
    val textColorSettings = remember { TextColorSettings(context) }
    var textColorName by remember { mutableStateOf("Negro") }
    var textTransparency by remember { mutableStateOf(0f) }
    var showTextColorDialog by remember { mutableStateOf(false) }
    // Color de carpetas (v1.8): igual que los demás colores, para las
    // carpetas de música y de video.
    val folderColorSettings = remember { FolderColorSettings(context) }
    var folderColorName by remember { mutableStateOf("Verde") }
    var folderTransparency by remember { mutableStateOf(0f) }
    var showFolderColorDialog by remember { mutableStateOf(false) }
    val rotationSettings = remember { RotationSettings(context) }
    var rotationAllowed by remember { mutableStateOf(true) }
    val visualizerSettings = remember { VisualizerSettings(context) }
    var vizStyle by remember { mutableStateOf(DefaultVisualizerStyle) }
    var showVizStyleDialog by remember { mutableStateOf(false) }
    // Orientación: para la visualización a pantalla completa.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activity = context as? Activity
    var pendingOrientation by remember { mutableStateOf<Int?>(null) }
    // Cuando se llega a la orientación pedida con el botón de giro, se
    // libera el bloqueo para que el sensor del teléfono vuelva a mandar.
    LaunchedEffect(configuration.orientation) {
        if (pendingOrientation != null && pendingOrientation == configuration.orientation) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            pendingOrientation = null
        }
    }
    fun rotateToLandscape() {
        if (!rotationAllowed) return
        pendingOrientation = Configuration.ORIENTATION_LANDSCAPE
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }
    fun rotateToPortrait() {
        pendingOrientation = Configuration.ORIENTATION_PORTRAIT
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    // Giro apagado (v1.3): la app queda fija en vertical. Al volver a
    // activarlo se libera el bloqueo y el sensor vuelve a mandar.
    LaunchedEffect(rotationAllowed) {
        if (!rotationAllowed) {
            pendingOrientation = null
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    val playlists by playlistStore.playlistsFlow.collectAsState(initial = emptyList())
    val hiddenFolders by playlistStore.hiddenFoldersFlow.collectAsState(initial = emptySet())

    var eqEnabled by remember { mutableStateOf(false) }
    var eqPreset by remember { mutableStateOf("Normal") }
    var eqBands by remember { mutableStateOf(listOf<Short>(0, 0, 0, 0, 0)) }
    var eqBass by remember { mutableStateOf(0) }

    val currentSong by PlayerManager.currentSong.collectAsState()
    val currentVideo by PlayerManager.currentVideo.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    // Picture-in-Picture (v1.3): si estamos en la ventanita flotante,
    // la pantalla de video esconde sus controles (la ventanita lleva
    // solo su botón play/pausa) y al cambiar play/pausa se actualiza
    // el botón de la ventanita.
    val isInPip by MainActivity.isInPipFlow.collectAsState()
    LaunchedEffect(playingVideo) {
        MainActivity.videoScreenOpen = playingVideo != null
    }
    LaunchedEffect(isPlaying, isInPip) {
        if (isInPip) (activity as? MainActivity)?.updatePipParams()
    }
    // Al volver de la ventanita flotante (v1.4): si había un video
    // sonando y la pantalla de video se había perdido, se vuelve a
    // abrir para que se VEA el video y no solo se oiga el audio.
    // También se reengancha la superficie (ver reattachVideoSurface).
    LaunchedEffect(isInPip) {
        if (isInPip) {
            pipVideoScreenOpen = playingVideo != null
        } else if (pipVideoScreenOpen && currentVideo != null && playingVideo == null) {
            playingVideo = currentVideo
            pipVideoScreenOpen = false
        }
    }
    val positionMs by PlayerManager.positionMs.collectAsState()
    val durationMs by PlayerManager.durationMs.collectAsState()
    val shuffle by PlayerManager.shuffle.collectAsState()
    val repeatMode by PlayerManager.repeatMode.collectAsState()

    // Cargar ajustes del ecualizador guardados y aplicarlos.
    LaunchedEffect(Unit) {
        eqEnabled = eqSettings.enabledFlow.first()
        eqPreset = eqSettings.presetFlow.first()
        eqBands = eqSettings.bandsFlow.first()
        eqBass = eqSettings.bassFlow.first()
        cardColorName = cardColorSettings.colorNameFlow.first()
        cardTransparency = cardColorSettings.transparencyFlow.first()
        bgColorName = bgColorSettings.colorNameFlow.first()
        bgTransparency = bgColorSettings.transparencyFlow.first()
        textColorName = textColorSettings.colorNameFlow.first()
        textTransparency = textColorSettings.transparencyFlow.first()
        folderColorName = folderColorSettings.colorNameFlow.first()
        folderTransparency = folderColorSettings.transparencyFlow.first()
        rotationAllowed = rotationSettings.allowedFlow.first()
        // (v2.6) Si el estilo guardado ya no existe, se usa el de siempre.
        vizStyle = visualizerSettings.styleFlow.first().let { saved ->
            if (VisualizerStyleOptions.any { it.first == saved }) saved else DefaultVisualizerStyle
        }
        EqManager.setEnabled(eqEnabled)
        if (eqEnabled) {
            EqManager.applyLevels(eqBands)
            EqManager.setBass(eqBass)
        }
    }

    fun saveEq() {
        scope.launch { eqSettings.save(eqEnabled, eqPreset, eqBands, eqBass) }
    }

    fun savePlaylists(list: List<Playlist>) {
        scope.launch { playlistStore.savePlaylists(list) }
    }

    fun saveHiddenFolders(set: Set<String>) {
        scope.launch { playlistStore.saveHiddenFolders(set) }
    }

    fun saveCardColor() {
        scope.launch { cardColorSettings.save(cardColorName, cardTransparency) }
    }

    fun saveBgColor() {
        scope.launch { bgColorSettings.save(bgColorName, bgTransparency) }
    }

    fun saveTextColor() {
        scope.launch { textColorSettings.save(textColorName, textTransparency) }
    }

    fun saveFolderColor() {
        scope.launch { folderColorSettings.save(folderColorName, folderTransparency) }
    }

    fun saveRotation() {
        scope.launch { rotationSettings.save(rotationAllowed) }
    }

    fun saveVizStyle() {
        scope.launch { visualizerSettings.save(vizStyle) }
    }

    // Color de tarjetas elegido + transparencia: 0% = opaco, 100% =
    // casi transparente (alpha 0). Se aplica a todas las tarjetas.
    val cardColor = CardColorOptions.firstOrNull { it.first == cardColorName }?.second ?: Color.White
    val cardBg = cardColor.copy(alpha = (1f - cardTransparency).coerceIn(0f, 1f))
    // Color de fondo de la app (v1.3), igual: color fijo + transparencia.
    val bgColor = CardColorOptions.firstOrNull { it.first == bgColorName }?.second ?: LightBg
    val appBg = bgColor.copy(alpha = (1f - bgTransparency).coerceIn(0f, 1f))
    // Color de las letras (v1.7): color fijo + transparencia, aplicado
    // como color de texto principal (LocalContentColor) en la vista
    // vertical. Por defecto "Negro", el color de texto de siempre.
    val textColor = CardColorOptions.firstOrNull { it.first == textColorName }?.second ?: Color.Black
    val multiHue = rememberMultiHue(isMulti(textColor))
    val appText = (if (isMulti(textColor)) multiHue else textColor)
        .copy(alpha = (1f - textTransparency).coerceIn(0f, 1f))
    // Color de las carpetas (v1.8): color fijo + transparencia, aplicado
    // al icono de las carpetas de música y de video. Por defecto
    // "Verde", el color que ya tenían las carpetas de música.
    val folderColor = CardColorOptions.firstOrNull { it.first == folderColorName }?.second ?: NeonGreen
    val folderBg = folderColor.copy(alpha = (1f - folderTransparency).coerceIn(0f, 1f))

    fun refreshSongs() {
        songs = loadSongs(context)
    }

    fun refreshVideos() {
        videos = loadVideos(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result[audioPermission()] == true
        hasVideoPermission = videoPermission()?.let { result[it] == true }
            ?: (result[audioPermission()] == true)
        hasNotifPermission = notificationPermission()?.let { result[it] == true } ?: true
        if (hasPermission) refreshSongs()
        if (hasVideoPermission) refreshVideos()
    }

    // Al abrir la app se piden juntos audio + video + notificaciones
    // (Android 13+). Sin el de notificaciones la música sigue sonando,
    // pero Android no muestra los controles en la barra ni en la pantalla
    // de bloqueo.
    LaunchedEffect(Unit) {
        if (!hasPermission || !hasVideoPermission || !hasNotifPermission) {
            permissionLauncher.launch(permissionsToRequest())
        }
    }

    // Precalentar los paisajes (v2.4): se dibujan los 30 paisajes en
    // segundo plano al abrir la app, para que al pulsar una canción o
    // un video la carátula ya esté en caché y no se trabe la música al
    // cambiar de lista.
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) { LandscapeArt.warmUp() }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) refreshSongs()
    }

    LaunchedEffect(hasVideoPermission) {
        if (hasVideoPermission) refreshVideos()
    }

    // Lista visible: búsqueda + filtro por carpeta.
    val visibleSongs = remember(songs, query, selectedFolder, hiddenFolders) {
        songs.filter { song ->
            val matchesQuery = query.isBlank() ||
                song.title.contains(query, ignoreCase = true) ||
                song.artist.contains(query, ignoreCase = true) ||
                song.album.contains(query, ignoreCase = true)
            val matchesFolder = selectedFolder == null || song.folder == selectedFolder
            val notHidden = song.folder !in hiddenFolders
            matchesQuery && matchesFolder && notHidden
        }
    }
    // Canciones de la lista elegida (por orden en que se agregaron).
    // (v1.8) Las canciones de carpetas ocultas tampoco salen en las
    // listas: se ocultan igual que en "Todas las canciones". La lista
    // guardada no se toca: al volver a mostrar la carpeta, sus
    // canciones vuelven a aparecer.
    fun visiblePlaylistSongs(pl: Playlist): List<Song> =
        pl.songIds.mapNotNull { id -> songs.firstOrNull { it.id == id } }
            .filter { it.folder !in hiddenFolders }
    val selectedPlaylistObj = playlists.firstOrNull { it.name == selectedPlaylist }
    val playlistSongs = remember(songs, selectedPlaylistObj, hiddenFolders) {
        selectedPlaylistObj?.let { visiblePlaylistSongs(it) } ?: emptyList()
    }
    // Contadores visibles (v1.8): las canciones y videos de carpetas
    // ocultas no se cuentan en el encabezado ("1114 canciones...").
    val visibleSongCount = songs.count { it.folder !in hiddenFolders }
    val visibleVideoCount = videos.count { it.folder !in hiddenFolders }
    val folders = remember(songs, hiddenFolders) {
        songs.filter { it.folder !in hiddenFolders }
            .groupBy { it.folder }.map { (folder, list) -> folder to list.size }
            .sortedBy { File(it.first).name.lowercase() }
    }
    // Carpetas de videos (v1.4): igual que las de música, con las
    // mismas carpetas ocultas (ocultar una carpeta la quita de música
    // y de videos a la vez).
    val videoFolders = remember(videos, hiddenFolders) {
        videos.filter { it.folder !in hiddenFolders }
            .groupBy { it.folder }.map { (folder, list) -> folder to list.size }
            .sortedBy { File(it.first).name.lowercase() }
    }
    val selectedVideoVideos = remember(videos, selectedVideoFolder, hiddenFolders) {
        videos.filter { it.folder == selectedVideoFolder && it.folder !in hiddenFolders }
    }

    // Cerrar la pantalla de video (v1.3): se quita la imagen pero el
    // audio sigue en segundo plano; se vuelve a la lista y el video se
    // retoma con "Ver video". No se reabre al salir de PiP porque se
    // marca pipVideoScreenOpen = false antes de salir de la ventanita.
    // (v1.8) Al cerrar NO se toca la vista: antes se volvía siempre a
    // "Todas las canciones" aunque el video se hubiera abierto desde la
    // lista de videos, y ahí ya no se podía reproducir bien el video o
    // la canción. Ahora se vuelve a la vista donde estaba (la lista de
    // videos con su carpeta, o las canciones si se abrió desde ahí).
    fun closeVideoScreen() {
        exitVideoVerticalFullscreen()
        pipVideoScreenOpen = false
        (activity as? MainActivity)?.exitPip()
        playingVideo = null
    }

    // (v1.9) Al volver a carpetas se vuelve a publicar la notificación
    // con la carátula: si en algún cambio de vista se había publicado
    // sin imagen (ventana de transición), aquí se repara en el momento
    // en que Fran deja de mirar la lista y pasa a ver la notificación
    // o el bloqueo. No toca lo que suena: si no hay nada sonando, no
    // arranca el servicio.
    fun reassertNotificationArtwork() {
        if (PlayerManager.currentSong.value != null ||
            PlayerManager.currentVideo.value != null ||
            PlayerManager.lastSong.value != null ||
            PlayerManager.lastVideo.value != null
        ) {
            MusicService.start(context)
        }
    }

    // Detener el video por completo (v1.4) y volver a la lista de videos.
    fun stopVideoScreen() {
        exitVideoVerticalFullscreen()
        pipVideoScreenOpen = false
        (activity as? MainActivity)?.exitPip()
        PlayerManager.stopPlayback()
        MusicService.stop(context)
        playingVideo = null
        showVideos = true; showFolders = false; showEq = false
        showPlaylists = false
        selectedFolder = null; selectedPlaylist = null
        selectedVideoFolder = null
    }

    // Al empezar una canción (v1.8): si la pantalla de video seguía
    // abierta (porque se cambió de sección desde el menú sin detener
    // nada), se cierra sola. Si no, el reproductor de video quedaba en
    // pantalla con la imagen ya suelta (negro) mientras sonaba la
    // canción, y sus botones actuaban sobre un video que ya no existía.
    // Al empezar un video (v2.2): el ajuste vuelve a Normal, en vertical
    // y en horizontal; si se está en la pantalla completa vertical
    // estilo TikTok no se toca, para que siga llenando la pantalla.
    LaunchedEffect(currentVideo) {
        modeChosenByUser = false
        if (currentVideo == null) {
            playingVideo = null
            // (v2.0) Si se cerró el video porque empezó una canción, la
            // pantalla completa vertical también se cierra: si no, el
            // próximo video se abriría directo a pantalla completa y la
            // lista quedaría sin barra de estado.
            exitVideoVerticalFullscreen()
        } else if (!videoVerticalFullscreen) {
            videoResizeMode = 0
        }
    }
    // (v2.7) En la pantalla completa vertical el modo se ajusta solo al
    // tamaño real del video (Rellenar si es vertical, Normal si es
    // horizontal), también al pasar al video siguiente, salvo que el
    // usuario ya lo haya cambiado a mano para este video.
    val realVideoSize by PlayerManager.videoSize.collectAsState()
    LaunchedEffect(currentVideo, realVideoSize, videoVerticalFullscreen) {
        if (videoVerticalFullscreen && !modeChosenByUser && currentVideo != null) {
            videoResizeMode = autoVerticalMode()
        }
    }

    // Pantalla completa en horizontal (v1.6 video, v1.8 visualizador de
    // música) y en vertical para videos estilo TikTok (v2.0): modo
    // inmersivo, se ocultan la barra de estado (batería, señal, hora) y
    // la barra de navegación; al salir (volver a vertical, cerrar el
    // video o entrar en la ventanita PiP) vuelven a aparecer. En
    // horizontal siempre hay una pantalla completa (video o visualizador
    // de música), así que basta con la orientación; en vertical la
    // pantalla completa es solo para el video estilo TikTok, y solo
    // mientras su pantalla está abierta.
    val immersiveFullscreen = (isLandscape || (videoVerticalFullscreen && playingVideo != null)) && !isInPip
    LaunchedEffect(immersiveFullscreen) {
        (activity as? MainActivity)?.setImmersiveMode(immersiveFullscreen)
    }

    // Video a pantalla completa (v1.3): en horizontal al girar el
    // teléfono, y en vertical estilo TikTok (v2.0) con el botón de
    // pantalla completa: el video llena toda la pantalla sin bandas.
    // En vertical sin pantalla completa el video se ve arriba en tamaño
    // normal, estilo YouTube (v1.4), con la lista debajo.
    // Donación (v2.8): se muestra aquí, antes de las pantallas a
    // pantalla completa, para que el corazón funcione en todas.
    if (showDonation) {
        DonationDialog(onClose = { showDonation = false })
    }
    if (playingVideo != null && (isLandscape || videoVerticalFullscreen)) {
        VideoPlayerScreen(
            isLandscape = isLandscape,
            isInPip = isInPip,
            resizeMode = videoResizeMode,
            onCycleResizeMode = { cycleVideoResizeMode() },
            // En la pantalla completa vertical estilo TikTok (v2.2), la X
            // y el botón de atrás del teléfono vuelven a la vista normal
            // estilo YouTube (el video en su franja con la lista debajo),
            // no cierran el video. En horizontal la X sigue cerrando el
            // video como antes, porque ahí no hay vista normal a la que volver.
            onClose = { if (!isLandscape && videoVerticalFullscreen) exitVideoVerticalFullscreen() else closeVideoScreen() },
            onStop = { stopVideoScreen() },
            onDonate = { showDonation = true }
        )
        return
    }

    // En horizontal, la visualización ocupa TODA la pantalla: nada de
    // listas ni encabezado, solo el visualizador con sus controles.
    if (isLandscape) {
        // (v2.6) Atrás en la visualización horizontal vuelve a vertical
        // (antes cerraba la app, porque el BackHandler de la pantalla
        // principal queda fuera de esta rama).
        BackHandler { rotateToPortrait() }
        FullscreenVisualizer(
            song = currentSong,
            isPlaying = isPlaying,
            style = vizStyle,
            positionMs = positionMs,
            durationMs = durationMs,
            shuffle = shuffle,
            repeatMode = repeatMode,
            onToggle = { PlayerManager.togglePlayPause(context) },
            onNext = { PlayerManager.next(context) },
            onPrevious = { PlayerManager.previous(context) },
            onSeek = { PlayerManager.seekTo(it) },
            onStop = {
                PlayerManager.stopPlayback()
                MusicService.stop(context)
            },
            onToggleShuffle = { PlayerManager.toggleShuffle() },
            onCycleRepeat = { PlayerManager.cycleRepeat() },
            onDonate = { showDonation = true }
        )
        return
    }

    // Color de letras (v1.7): todo el texto principal sin color propio
    // toma el color de letras elegido; los textos con color fijo (título
    // neón, subtítulos grises, avisos y colores de estado como el
    // aleatorio naranja o el repetir rojo) no cambian. Las pantallas en
    // horizontal (video y visualizador a pantalla completa) quedan fuera:
    // van sobre fondo negro con su texto blanco de siempre.
    CompositionLocalProvider(LocalContentColor provides appText) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .fillBg(appBg, RectangleShape)
    ) {
        // Video en vertical (v1.4): estilo YouTube, arriba en tamaño
        // normal (16:9) con la lista debajo. Solo en horizontal (o con
        // el botón de pantalla completa) se expande a toda la pantalla.
        if (playingVideo != null && !isLandscape) {
            VideoInlinePlayer(
                resizeMode = videoResizeMode,
                onCycleResizeMode = { cycleVideoResizeMode() },
                onClose = { closeVideoScreen() },
                onStop = { stopVideoScreen() },
                onFullscreen = { enterVideoVerticalFullscreen() }
            )
        }
        // Doble atrás para salir (v2.3): como en Biblia SL, solo en la
        // pantalla principal. La primera vez avisa con un mensaje; la
        // segunda, antes de 2 segundos, detiene todo (música y video,
        // se quita la notificación) y cierra la app por completo. En las
        // demás vistas (búsqueda, carpetas, listas, videos,
        // ecualizador), atrás vuelve un nivel: no cierra la app. Cuando
        // hay un video abierto, su propia pantalla maneja el atrás.
        var lastBackPressMs by remember { mutableStateOf(0L) }
        BackHandler {
            when {
                showSearch -> {
                    showSearch = false
                    query = ""
                }
                selectedFolder != null -> selectedFolder = null
                selectedPlaylist != null -> selectedPlaylist = null
                selectedVideoFolder != null -> selectedVideoFolder = null
                // (v2.8) Atrás ya no saca de Videos a Música: se sale de
                // Videos solo con el botón de cambio música/video.
                showFolders || showEq || showPlaylists -> {
                    showFolders = false
                    showEq = false
                    showPlaylists = false
                }
                playingVideo != null -> closeVideoScreen()
                else -> {
                    val now = System.currentTimeMillis()
                    if (now - lastBackPressMs < 2000) {
                        PlayerManager.stopPlayback()
                        MusicService.stop(context)
                        activity?.finish()
                    } else {
                        lastBackPressMs = now
                        Toast.makeText(context, "Presiona de nuevo para salir", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        // La lista ocupa toda la altura restante (weight 1f): el encabezado
        // y los controles van DENTRO de la LazyColumn, así que al bajar se
        // esconden y la lista de canciones ocupa toda la pantalla. Al subir
        // hasta arriba reaparecen. Es el mismo arreglo de Biblia SL 1.2.
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // ---- Encabezado + controles (se esconden al deslizar) ----
            item {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Título como imagen (v1.9, grande en v2.0 y más grande
                    // en v2.2): la imagen neón arcoíris que mandó Fran. Con
                    // (v2.4) La imagen se recortó a su contenido visible
                    // (1080x181): el PNG original de 1080x502 traía el
                    // texto centrado con mucho espacio transparente
                    // arriba y abajo, y al mostrarlo a todo lo ancho
                    // quedaba un hueco blanco enorme entre el título y
                    // los botones. Ahora la altura sale de la proporción
                    // recortada y la barra se ajusta a la imagen.
                    Image(
                        painter = painterResource(R.drawable.title_shenlong_play_music),
                        contentDescription = "Shenlong Play Music",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1080f / 181f),
                        contentScale = ContentScale.FillWidth
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (showVideos) {
                                    if (videos.isEmpty()) "Sin videos todavía"
                                    else "$visibleVideoCount videos en tu teléfono"
                                } else if (songs.isEmpty()) "Sin canciones todavía"
                                else "$visibleSongCount canciones en tu teléfono",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        // Ajustes: engranaje que abre un menú desplegable con
                        // todas las vistas (Canciones, Carpetas, Listas y
                        // Ecualizador), para no tener la fila de botones
                        // grandes en pantalla.
                        Box {
                            TransportIconButton(
                                icon = Icons.Default.Settings,
                                description = "Ajustes",
                                color = NeonPurple,
                                selected = showSettingsMenu,
                                onClick = { showSettingsMenu = !showSettingsMenu }
                            )
                            DropdownMenu(
                                expanded = showSettingsMenu,
                                onDismissRequest = { showSettingsMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Buscar", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showVideos = false; showFolders = false; showEq = false
                                        showPlaylists = false
                                        selectedFolder = null; selectedPlaylist = null
                                        showSearch = true
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Todas las canciones", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showFolders = false; showEq = false; showPlaylists = false
                                        showVideos = false
                                        selectedFolder = null; selectedPlaylist = null
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Listas de reproducción", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.PlaylistPlay, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showPlaylists = true; showFolders = false; showEq = false
                                        showVideos = false
                                        selectedFolder = null
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Videos", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showVideos = true; showFolders = false; showEq = false
                                        showPlaylists = false
                                        selectedFolder = null; selectedPlaylist = null
                                        selectedVideoFolder = null
                                        showSettingsMenu = false
                                        if (hasVideoPermission) refreshVideos()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Color de tarjetas", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showCardColorDialog = true
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Color de fondo", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showBgColorDialog = true
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Color de letras", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showTextColorDialog = true
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Color de carpetas", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showFolderColorDialog = true
                                        showSettingsMenu = false
                                    }
                                )
                                // Giro de pantalla (v1.3): interruptor dentro
                                // del menú. Apagado, la app queda fija en
                                // vertical; encendido, gira como siempre.
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.ScreenRotation,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "Permitir giro de pantalla",
                                                fontSize = 14.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Switch(
                                                checked = rotationAllowed,
                                                onCheckedChange = { checked ->
                                                    rotationAllowed = checked
                                                    saveRotation()
                                                }
                                            )
                                        }
                                    },
                                    onClick = {
                                        rotationAllowed = !rotationAllowed
                                        saveRotation()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Visualización", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showVizStyleDialog = true
                                        showSettingsMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Ecualizador", fontSize = 14.sp) },
                                    leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showEq = true; showFolders = false; showPlaylists = false
                                        showVideos = false
                                        selectedPlaylist = null
                                        showSettingsMenu = false
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        // Carpetas (v2.4): icono en la barra principal en
                        // lugar de la lupa (la búsqueda ahora vive solo
                        // en Ajustes). En música abre/cierra la lista de
                        // carpetas; en videos vuelve a la lista de
                        // carpetas de videos. Al abrir carpetas se vuelve
                        // a publicar la notificación con su carátula.
                        TransportIconButton(
                            icon = Icons.Default.Folder,
                            description = "Carpetas",
                            color = NeonGreen,
                            selected = if (showVideos) selectedVideoFolder == null else showFolders,
                            onClick = {
                                if (showVideos) {
                                    selectedVideoFolder = null
                                } else if (showFolders) {
                                    showFolders = false
                                } else {
                                    showFolders = true; showEq = false; showPlaylists = false
                                    showVideos = false
                                    selectedPlaylist = null
                                    reassertNotificationArtwork()
                                }
                            }
                        )
                        // Donación (v2.8): el corazón ocupa el lugar del
                        // botón de girar pantalla (el giro ahora solo se
                        // activa o desactiva en Ajustes).
                        Spacer(modifier = Modifier.width(6.dp))
                        TransportIconButton(
                            icon = Icons.Default.Favorite,
                            description = "Donación",
                            color = NeonPink,
                            selected = false,
                            onClick = { showDonation = true }
                        )
                        // Cambio rápido música / video (v1.3): un solo
                        // toque cambia entre la lista de música y la de
                        // videos, sin entrar al menú de ajustes. Al
                        // cambiar se DETIENE por completo lo que esté
                        // sonando (v1.4): no es pausa, se para todo y se
                        // quita la notificación. Para ver un video se
                        // pulsa en la lista.
                        Spacer(modifier = Modifier.width(6.dp))
                        TransportIconButton(
                            icon = if (showVideos) Icons.Default.MusicNote else Icons.Default.Videocam,
                            description = if (showVideos) "Ver música" else "Ver videos",
                            color = NeonPink,
                            selected = showVideos,
                            onClick = {
                                PlayerManager.stopPlayback()
                                MusicService.stop(context)
                                playingVideo = null
                                pipVideoScreenOpen = false
                                showSearch = false; query = ""
                                if (showVideos) {
                                    showVideos = false
                                    selectedFolder = null; selectedPlaylist = null
                                    selectedVideoFolder = null
                                } else {
                                    showVideos = true; showFolders = false; showEq = false
                                    showPlaylists = false
                                    selectedFolder = null; selectedPlaylist = null
                                    selectedVideoFolder = null
                                    if (hasVideoPermission) refreshVideos()
                                }
                            }
                        )
                    }
                    if (showSearch) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                label = { Text("Buscar canción, artista o álbum", fontSize = 12.sp) },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TransportIconButton(
                                icon = Icons.Default.Close,
                                description = "Cerrar búsqueda",
                                color = NeonRed,
                                selected = false,
                                onClick = { showSearch = false; query = "" }
                            )
                        }
                    }
                    if (hasPermission && !hasNotifPermission) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sin el permiso de notificaciones la música sigue " +
                                "sonando, pero no salen los controles en la pantalla " +
                                "de bloqueo ni en la barra de notificaciones.",
                            fontSize = 12.sp,
                            color = NeonRed
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { permissionLauncher.launch(permissionsToRequest()) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Dar permiso de notificaciones", fontSize = 12.sp)
                        }
                    }
                }
            }

            // ---- Canción sonando + controles de reproducción ----
            if (currentSong != null && !showEq) {
                item {
                    NowPlayingCard(
                        cardColor = cardBg,
                        style = vizStyle,
                        song = currentSong!!,
                        isPlaying = isPlaying,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        shuffle = shuffle,
                        repeatMode = repeatMode,
                        onToggle = { PlayerManager.togglePlayPause(context) },
                        onNext = { PlayerManager.next(context) },
                        onPrevious = { PlayerManager.previous(context) },
                        onSeek = { PlayerManager.seekTo(it) },
                        onToggleShuffle = { PlayerManager.toggleShuffle() },
                        onCycleRepeat = { PlayerManager.cycleRepeat() },
                        onStop = {
                            PlayerManager.stopPlayback()
                            MusicService.stop(context)
                        }
                    )
                }
            }

            // ---- Video sonando en segundo plano (v1.3): el audio sigue
            // aunque se haya cerrado la pantalla de video. Al pulsar la
            // tarjeta se vuelve a abrir el video y se retoma la imagen.
            if (currentVideo != null && playingVideo == null && !showEq) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .cardSurface(cardBg)
                            .clickable { playingVideo = currentVideo }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Videocam,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Video en segundo plano",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonPurple
                            )
                            Text(
                                text = "${currentVideo!!.title} • toca para ver el video",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        ActionIconButton(
                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            description = if (isPlaying) "Pausa" else "Reproducir",
                            color = NeonPurple,
                            onClick = { PlayerManager.togglePlayPause(context) }
                        )
                        ActionIconButton(
                            icon = Icons.Default.Stop,
                            description = "Detener por completo",
                            color = NeonRed,
                            onClick = {
                                PlayerManager.stopPlayback()
                                MusicService.stop(context)
                            }
                        )
                    }
                }
            }

            // ---- Ecualizador ----
            if (showEq) {
                item {
                    EqualizerPanel(
                        cardColor = cardBg,
                        enabled = eqEnabled,
                        preset = eqPreset,
                        bands = eqBands,
                        bass = eqBass,
                        onEnabledChange = { enabled ->
                            eqEnabled = enabled
                            EqManager.setEnabled(enabled)
                            if (enabled) {
                                EqManager.applyLevels(eqBands)
                                EqManager.setBass(eqBass)
                            }
                            saveEq()
                        },
                        onPresetChange = { name ->
                            eqPreset = name
                            eqBands = EqPresets[name] ?: eqBands
                            if (eqEnabled) EqManager.applyLevels(eqBands)
                            saveEq()
                        },
                        onBandChange = { index, value ->
                            val updated = eqBands.toMutableList()
                            updated[index] = value
                            eqBands = updated
                            eqPreset = "Personal"
                            if (eqEnabled) EqManager.applyLevels(eqBands)
                            saveEq()
                        },
                        onBassChange = { value ->
                            eqBass = value
                            if (eqEnabled) EqManager.setBass(value)
                            saveEq()
                        }
                    )
                }
            }

            // ---- Permiso / lista vacía ----
            if (!hasPermission) {
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Para ver tu música, la app necesita permiso para leer audio.",
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { permissionLauncher.launch(permissionsToRequest()) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Dar permiso para ver mi música", fontSize = 12.sp)
                        }
                    }
                }
            } else if (songs.isEmpty()) {
                item {
                    Text(
                        text = "No se encontró música en el teléfono. " +
                            "Copia canciones (MP3, FLAC, WAV…) a tu teléfono y vuelve a abrir la app.",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // ---- Carpetas ----
            if (showFolders && !showEq) {
                if (selectedFolder == null) {
                    items(folders) { (folder, count) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .cardSurface(cardBg)
                                .clickable { selectedFolder = folder }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .fillBg(folderBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = File(folder).name.ifBlank { folder },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "$count canciones", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            // Ocultar carpeta: desaparece de la lista de
                            // canciones y de carpetas; se puede volver a
                            // mostrar en "Carpetas ocultas".
                            ActionIconButton(
                                icon = Icons.Default.VisibilityOff,
                                description = "Ocultar carpeta",
                                color = NeonRed,
                                onClick = { saveHiddenFolders(hiddenFolders + folder) }
                            )
                        }
                    }
                } else {
                    item {
                        CompactButton(
                            text = "← Volver a carpetas",
                            color = NeonBlue,
                            selected = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            onClick = {
                                selectedFolder = null
                                reassertNotificationArtwork()
                            }
                        )
                    }
                }
                // ---- Carpetas ocultas: se vuelven a mostrar una por una ----
                if (selectedFolder == null && hiddenFolders.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showHiddenFolders = !showHiddenFolders }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (showHiddenFolders) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Carpetas ocultas (${hiddenFolders.size})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (showHiddenFolders) "Ocultar" else "Ver",
                                fontSize = 12.sp,
                                color = NeonPurple
                            )
                        }
                    }
                    if (showHiddenFolders) {
                        items(hiddenFolders.sorted()) { folder ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                                    .cardSurface(cardBg)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .fillBg(folderColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = solidTint(folderColor),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = File(folder).name.ifBlank { folder },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(text = "Oculta", fontSize = 12.sp, color = Color.DarkGray)
                                }
                                ActionIconButton(
                                    icon = Icons.Default.Visibility,
                                    description = "Mostrar carpeta",
                                    color = NeonGreen,
                                    onClick = { saveHiddenFolders(hiddenFolders - folder) }
                                )
                            }
                        }
                    }
                }
            }

            // ---- Listas de reproducción ----
            if (showPlaylists && !showEq) {
                if (selectedPlaylist == null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = newPlaylistName,
                                onValueChange = { newPlaylistName = it },
                                label = { Text("Nombre de la lista nueva", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TransportIconButton(
                                icon = Icons.Default.Add,
                                description = "Crear lista",
                                color = NeonPurple,
                                selected = false,
                                onClick = {
                                    val name = newPlaylistName.trim()
                                    if (name.isNotBlank() && playlists.none { it.name == name }) {
                                        savePlaylists(playlists + Playlist(name, emptyList()))
                                        newPlaylistName = ""
                                    }
                                }
                            )
                        }
                    }
                    if (playlists.isEmpty()) {
                        item {
                            Text(
                                text = "Aún no tienes listas. Escribe un nombre arriba " +
                                    "y pulsa + para crear una, luego agrega canciones " +
                                    "con el botón + de cada canción.",
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(playlists) { pl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .cardSurface(cardBg)
                                .clickable { selectedPlaylist = pl.name }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(NeonPurple, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PlaylistPlay,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = pl.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${visiblePlaylistSongs(pl).size} canciones",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                            ActionIconButton(
                                icon = Icons.Default.PlayArrow,
                                description = "Reproducir lista",
                                color = NeonGreen,
                                onClick = {
                                    val listSongs = visiblePlaylistSongs(pl)
                                    if (listSongs.isNotEmpty()) {
                                        PlayerManager.playSong(listSongs[0], listSongs, context)
                                    }
                                }
                            )
                            ActionIconButton(
                                icon = Icons.Default.Delete,
                                description = "Borrar lista",
                                color = NeonRed,
                                onClick = { savePlaylists(playlists.filter { it.name != pl.name }) }
                            )
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TransportIconButton(
                                icon = Icons.Default.ArrowBack,
                                description = "Volver a listas",
                                color = NeonBlue,
                                selected = false,
                                onClick = { selectedPlaylist = null }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedPlaylist ?: "",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${playlistSongs.size} canciones",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                            ActionIconButton(
                                icon = Icons.Default.PlayArrow,
                                description = "Reproducir lista",
                                color = NeonGreen,
                                onClick = {
                                    if (playlistSongs.isNotEmpty()) {
                                        PlayerManager.playSong(playlistSongs[0], playlistSongs, context)
                                    }
                                }
                            )
                        }
                    }
                    items(playlistSongs) { song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .cardSurface(cardBg)
                                .clickable { PlayerManager.playSong(song, playlistSongs, context) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (song == currentSong) FontWeight.Bold else FontWeight.Normal,
                                    color = if (song == currentSong) NeonPurple else Color.Black
                                )
                                Text(text = song.artist, fontSize = 12.sp, color = Color.DarkGray)
                            }
                            // Quitar UNA canción de la lista (v2.2): antes
                            // era una X chiquita y no se veía; ahora es el
                            // bote de basura, bien visible. La lista completa
                            // se sigue borrando con "Borrar lista" de arriba.
                            ActionIconButton(
                                icon = Icons.Default.Delete,
                                description = "Quitar de la lista",
                                color = NeonRed,
                                onClick = {
                                    val updated = playlists.map { pl ->
                                        if (pl.name == selectedPlaylist) pl.copy(songIds = pl.songIds - song.id)
                                        else pl
                                    }
                                    savePlaylists(updated)
                                }
                            )
                            Text(text = formatTime(song.durationMs), fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }

            // ---- Lista de canciones ----
            if (!showFolders && !showEq && !showPlaylists && !showVideos) {
                items(visibleSongs) { song ->
                    val neon = NeonColors[(song.id % NeonColors.size).toInt()]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                            .cardSurface(cardBg)
                            .clickable {
                                PlayerManager.playSong(song, visibleSongs, context)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Brush.linearGradient(listOf(neon, neon.copy(alpha = 0.55f))), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "♪",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 14.sp,
                                fontWeight = if (song == currentSong) FontWeight.Bold else FontWeight.Normal,
                                color = if (song == currentSong) NeonPurple else Color.Black
                            )
                            Text(
                                text = "${song.artist} • ${song.folderName}",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        ActionIconButton(
                            icon = Icons.Default.PlaylistAdd,
                            description = "Agregar a lista",
                            color = NeonPurple,
                            onClick = { addToPlaylistSong = song }
                        )
                        Text(text = formatTime(song.durationMs), fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }
            // ---- Videos por carpetas (v1.4): igual que la música ----
            // En vez de una sola lista general, se muestran las carpetas
            // con su número de videos; al pulsar una carpeta salen sus
            // videos. Las carpetas se ocultan/muestran con las mismas
            // carpetas ocultas de la música.
            if (showVideos && !showEq) {
                if (!hasVideoPermission) {
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Para ver tus videos, la app necesita el permiso de videos.",
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { permissionLauncher.launch(permissionsToRequest()) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Dar permiso de videos", fontSize = 12.sp)
                            }
                        }
                    }
                } else if (videos.isEmpty()) {
                    item {
                        Text(
                            text = "No se encontraron videos en el teléfono. " +
                                "Copia videos (MP4, MKV, WebM, 3GP…) a tu teléfono y vuelve a abrir la app.",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else if (selectedVideoFolder == null) {
                    items(videoFolders) { (folder, count) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .cardSurface(cardBg)
                                .clickable { selectedVideoFolder = folder }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .fillBg(folderBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = File(folder).name.ifBlank { folder },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "$count videos", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            ActionIconButton(
                                icon = Icons.Default.VisibilityOff,
                                description = "Ocultar carpeta",
                                color = NeonRed,
                                onClick = { saveHiddenFolders(hiddenFolders + folder) }
                            )
                        }
                    }
                    // Carpetas ocultas de videos (las mismas de música).
                    if (hiddenFolders.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showHiddenFolders = !showHiddenFolders }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (showHiddenFolders) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Carpetas ocultas (${hiddenFolders.size})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (showHiddenFolders) "Ocultar" else "Ver",
                                    fontSize = 12.sp,
                                    color = NeonPurple
                                )
                            }
                        }
                        if (showHiddenFolders) {
                            items(hiddenFolders.sorted()) { folder ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 3.dp)
                                        .cardSurface(cardBg)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .fillBg(folderColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = solidTint(folderColor),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = File(folder).name.ifBlank { folder },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(text = "Oculta", fontSize = 12.sp, color = Color.DarkGray)
                                    }
                                    ActionIconButton(
                                        icon = Icons.Default.Visibility,
                                        description = "Mostrar carpeta",
                                        color = NeonGreen,
                                        onClick = { saveHiddenFolders(hiddenFolders - folder) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        CompactButton(
                            text = "← Volver a carpetas de videos",
                            color = NeonBlue,
                            selected = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            onClick = {
                                selectedVideoFolder = null
                                reassertNotificationArtwork()
                            }
                        )
                    }
                    items(selectedVideoVideos) { video ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                                .cardSurface(cardBg)
                                .clickable {
                                    PlayerManager.playVideo(context, video, selectedVideoVideos)
                                    playingVideo = video
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VideoThumbnail(video = video)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = video.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (video == currentVideo) FontWeight.Bold else FontWeight.Normal,
                                    color = if (video == currentVideo) NeonPurple else Color.Black
                                )
                                Text(
                                    text = "Video • ${formatTime(video.durationMs)}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                            Text(text = formatTime(video.durationMs), fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
            // Canciones de la carpeta elegida (reutiliza la misma lista).
            if (showFolders && selectedFolder != null && !showEq) {
                items(visibleSongs) { song ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                            .cardSurface(cardBg)
                            .clickable { PlayerManager.playSong(song, visibleSongs, context) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 14.sp,
                                fontWeight = if (song == currentSong) FontWeight.Bold else FontWeight.Normal,
                                color = if (song == currentSong) NeonPurple else Color.Black
                            )
                            Text(text = song.artist, fontSize = 12.sp, color = Color.DarkGray)
                        }
                        ActionIconButton(
                            icon = Icons.Default.PlaylistAdd,
                            description = "Agregar a lista",
                            color = NeonPurple,
                            onClick = { addToPlaylistSong = song }
                        )
                        Text(text = formatTime(song.durationMs), fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }
        }

        // ---- Diálogo para agregar una canción a una lista ----
        if (addToPlaylistSong != null) {
            val songToAdd = addToPlaylistSong!!
            AlertDialog(
                onDismissRequest = { addToPlaylistSong = null },
                title = { Text("Agregar a lista", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(songToAdd.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        playlists.forEach { pl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        savePlaylists(playlists.map {
                                            if (it.name == pl.name) it.copy(
                                                songIds = if (songToAdd.id in it.songIds) it.songIds
                                                else it.songIds + songToAdd.id
                                            ) else it
                                        })
                                        addToPlaylistSong = null
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.PlaylistAdd,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = pl.name, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(
                                    text = "${visiblePlaylistSongs(pl).size} canciones",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                        if (playlists.isEmpty()) {
                            Text(
                                text = "Aún no tienes listas. Crea una abajo.",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPlaylistName,
                            onValueChange = { newPlaylistName = it },
                            label = { Text("Nueva lista", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val name = newPlaylistName.trim()
                        if (name.isNotBlank()) {
                            savePlaylists(playlists + Playlist(name, listOf(songToAdd.id)))
                            newPlaylistName = ""
                            addToPlaylistSong = null
                        }
                    }) { Text("Crear y agregar", fontSize = 12.sp) }
                },
                dismissButton = {
                    TextButton(onClick = { addToPlaylistSong = null }) {
                        Text("Cancelar", fontSize = 12.sp)
                    }
                }
            )
        }

        // ---- Diálogo de color de tarjetas: color fijo + transparencia ----

        if (showCardColorDialog) {
            AlertDialog(
                onDismissRequest = { showCardColorDialog = false },
                title = { Text("Color de tarjetas", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Elige un color fijo:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        // Fila con desplazamiento horizontal (v1.3): ahora
                        // hay 25 colores y ninguno se corta; se desliza
                        // para ver los que siguen (amarillo, morado, negro…).
                        ColorPickerRow(
                            selectedName = cardColorName,
                            onSelect = { name ->
                                cardColorName = name
                                saveCardColor()
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Color: $cardColorName", fontSize = 12.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Transparencia: ${(cardTransparency * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "0% = tarjeta opaca, 100% = casi transparente.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                        Slider(
                            value = cardTransparency,
                            onValueChange = { cardTransparency = it },
                            onValueChangeFinished = { saveCardColor() },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Vista previa con el color y la transparencia elegidos.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .cardSurface(cardBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Así se ven las tarjetas", fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        saveCardColor()
                        showCardColorDialog = false
                    }) { Text("Listo", fontSize = 12.sp) }
                }
            )
        }

        // ---- Diálogo de color de fondo: igual que el de tarjetas ----
        if (showBgColorDialog) {
            AlertDialog(
                onDismissRequest = { showBgColorDialog = false },
                title = { Text("Color de fondo", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Elige un color fijo:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorPickerRow(
                            selectedName = bgColorName,
                            onSelect = { name ->
                                bgColorName = name
                                saveBgColor()
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Color: $bgColorName", fontSize = 12.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Transparencia: ${(bgTransparency * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "0% = fondo opaco, 100% = casi transparente.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                        Slider(
                            value = bgTransparency,
                            onValueChange = { bgTransparency = it },
                            onValueChangeFinished = { saveBgColor() },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Vista previa con el color y la transparencia elegidos.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .fillBg(appBg, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Así se ve el fondo", fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        saveBgColor()
                        showBgColorDialog = false
                    }) { Text("Listo", fontSize = 12.sp) }
                }
            )
        }

        // ---- Diálogo de color de letras: igual que el de tarjetas ----
        if (showTextColorDialog) {
            AlertDialog(
                onDismissRequest = { showTextColorDialog = false },
                title = { Text("Color de letras", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Elige un color fijo:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorPickerRow(
                            selectedName = textColorName,
                            onSelect = { name ->
                                textColorName = name
                                saveTextColor()
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Color: $textColorName", fontSize = 12.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Transparencia: ${(textTransparency * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "0% = letras opacas, 100% = casi transparentes.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                        Slider(
                            value = textTransparency,
                            onValueChange = { textTransparency = it },
                            onValueChangeFinished = { saveTextColor() },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Vista previa con el color de letras y el fondo
                        // elegidos: así se ve el texto sobre el fondo.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .fillBg(appBg, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Así se ven las letras", fontSize = 12.sp, color = appText)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        saveTextColor()
                        showTextColorDialog = false
                    }) { Text("Listo", fontSize = 12.sp) }
                }
            )
        }

        // ---- Diálogo de color de carpetas: igual que el de tarjetas ----
        if (showFolderColorDialog) {
            AlertDialog(
                onDismissRequest = { showFolderColorDialog = false },
                title = { Text("Color de carpetas", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Elige un color fijo:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorPickerRow(
                            selectedName = folderColorName,
                            onSelect = { name ->
                                folderColorName = name
                                saveFolderColor()
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Color: $folderColorName", fontSize = 12.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Transparencia: ${(folderTransparency * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "0% = carpeta opaca, 100% = casi transparente.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                        Slider(
                            value = folderTransparency,
                            onValueChange = { folderTransparency = it },
                            onValueChangeFinished = { saveFolderColor() },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Vista previa con el color y la transparencia
                        // elegidos: el icono de carpeta como se ve en
                        // las listas de música y de video.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .cardSurface(cardBg),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .fillBg(folderBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "Así se ven las carpetas", fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        saveFolderColor()
                        showFolderColorDialog = false
                    }) { Text("Listo", fontSize = 12.sp) }
                }
            )
        }

        // ---- Diálogo de estilo de visualización ----
        if (showVizStyleDialog) {
            AlertDialog(
                onDismissRequest = { showVizStyleDialog = false },
                title = { Text("Visualización", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                  Column {
                    // (v2.6) Vista previa en vivo del estilo elegido.
                    VisualizerBars(
                        isPlaying = isPlaying,
                        style = vizStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Elige cómo se ve la música:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VisualizerStyleOptions.forEach { (name, description) ->
                            val selected = name == vizStyle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        vizStyle = name
                                        saveVizStyle()
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .border(
                                            2.dp,
                                            if (selected) NeonPurple else Color.Gray,
                                            CircleShape
                                        )
                                        .background(
                                            if (selected) NeonPurple else Color.Transparent,
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = name,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = description,
                                        fontSize = 12.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                  }
                },
                confirmButton = {
                    TextButton(onClick = {
                        saveVizStyle()
                        showVizStyleDialog = false
                    }) { Text("Listo", fontSize = 12.sp) }
                }
            )
        }
    }
    }
}
// ---------------------------------------------------------------------------
// Botón compacto: 36 dp de alto, letra 12 sp, peso igual en la fila.
// ---------------------------------------------------------------------------

@Composable
fun CompactButton(
    text: String,
    color: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else color.copy(alpha = 0.25f),
            contentColor = if (selected) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(text = text, fontSize = 12.sp, maxLines = 1)
    }
}

// ---------------------------------------------------------------------------
// Botón de icono compacto: tamaño fijo, sin estirar.
// TransportIconButton: 48 dp en total, icono de 24 dp dentro, centrado.
// Se usa para reproducción (anterior, play/pausa, siguiente), aleatorio,
// repetir y la lupa: quedan al tamaño del icono, no enormes.
// ActionIconButton: 36 dp en total, icono de 20 dp, para acciones de fila
// (agregar a lista, ocultar/mostrar carpeta, borrar, quitar).
// ---------------------------------------------------------------------------

@Composable
fun TransportIconButton(
    icon: ImageVector,
    description: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    // Color del icono cuando está apagado (v1.6): en la tarjeta de
    // música el fondo es claro y el negro se ve bien, pero a pantalla
    // completa el fondo es negro y un icono negro desaparece; ahí se
    // pasa blanco para que aleatorio y repetir se vean apagados pero
    // visibles.
    unselectedTint: Color = Color.Black
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (selected) color.copy(alpha = 0.20f) else unselectedTint.copy(alpha = 0.06f),
                CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (selected) color else unselectedTint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ActionIconButton(
    icon: ImageVector,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Mantiene la pantalla encendida mientras [on] sea true (v2.8). No pide permisos. */
@Composable
fun KeepScreenOn(on: Boolean) {
    val view = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
fun FullscreenVisualizer(
    song: Song?,
    isPlaying: Boolean,
    style: String,
    positionMs: Long,
    durationMs: Long,
    shuffle: Boolean,
    repeatMode: Int,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onStop: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onDonate: () -> Unit
) {
    KeepScreenOn(isPlaying)
    var showControls by remember { mutableStateOf(true) }
    // Los controles se esconden solos a los 3 segundos; al pulsar
    // cualquier lugar de la pantalla vuelven a aparecer.
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(3000)
            showControls = false
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls }
    ) {
        VisualizerBars(
            isPlaying = isPlaying,
            style = style,
            fullscreen = true,
            modifier = Modifier.fillMaxSize()
        )
        if (showControls) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song?.title ?: "Shenlong Play Music",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = song?.let { "${it.artist} • ${it.album}" }
                                ?: "Sin canción sonando",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                    // (v2.8) Donación; para volver a vertical se usa atrás
                    // o se gira el teléfono.
                    TransportIconButton(
                        icon = Icons.Default.Favorite,
                        description = "Donación",
                        color = Color.White,
                        selected = true,
                        onClick = onDonate
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                SeekSlider(
 positionMs = positionMs,
 durationMs = durationMs,
 onSeek = onSeek,
 modifier = Modifier.fillMaxWidth()
 )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatTime(positionMs), fontSize = 12.sp, color = Color.White)
                    Text(text = formatTime(durationMs), fontSize = 12.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Controles a pantalla completa (v1.4): los 6 iconos —
                // aleatorio, anterior, play/pausa, stop, siguiente y
                // repetir — todos de 48 dp, con el estado activo visible
                // (aleatorio naranja y repetir rojo al activarse).
                // (v1.6) Los botones apagados se pintaban de negro y
                // sobre el fondo negro no se veían: por eso en horizontal
                // no aparecían aleatorio ni repetir cuando estaban
                // apagados, aunque en vertical (fondo claro) sí se veían.
                // Ahora apagados se ven blancos, y al activarse toman su
                // color (naranja/rojo) con el fondo redondeado.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportIconButton(
                        icon = Icons.Default.Shuffle,
                        description = if (shuffle) "Aleatorio activado" else "Aleatorio",
                        color = NeonOrange,
                        selected = shuffle,
                        onClick = onToggleShuffle,
                        unselectedTint = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TransportIconButton(
                        icon = Icons.Default.SkipPrevious,
                        description = "Anterior",
                        color = NeonBlue,
                        selected = true,
                        onClick = onPrevious
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TransportIconButton(
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        description = if (isPlaying) "Pausa" else "Reproducir",
                        color = NeonPurple,
                        selected = true,
                        onClick = onToggle
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TransportIconButton(
                        icon = Icons.Default.Stop,
                        description = "Detener por completo",
                        color = NeonRed,
                        selected = true,
                        onClick = onStop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TransportIconButton(
                        icon = Icons.Default.SkipNext,
                        description = "Siguiente",
                        color = NeonBlue,
                        selected = true,
                        onClick = onNext
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TransportIconButton(
                        icon = if (repeatMode == 2) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        description = PlayerManager.repeatLabel(),
                        color = NeonRed,
                        selected = repeatMode != 0,
                        onClick = onCycleRepeat,
                        unselectedTint = Color.White
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Miniatura de video (MediaStore, v1.3): se carga perezosa por fila con
// loadThumbnail (Android 9+); si no hay miniatura, icono de video.
// ---------------------------------------------------------------------------

@Composable
fun VideoThumbnail(video: VideoItem) {
    val context = LocalContext.current
    var bitmap by remember(video.id) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(video.id) {
        bitmap = withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(video.uri, android.util.Size(160, 90), null)
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp, 36.dp)
        )
    } else {
        Box(
            modifier = Modifier
                .size(64.dp, 36.dp)
                .background(NeonPurple.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Videocam,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Modos de ajuste del video (v1.6, "Normal" en v2.2, 6 modos en v2.4):
// 0 = Normal (se ve completo sin recortar, con bandas negras si hace
// falta: es el primer ajuste al abrir un video), 1 = Rellenar (llena
// toda la pantalla aunque recorte los bordes), 2 = Original (tamaño
// real del video en píxeles, centrado; si es más grande que la pantalla
// se recorta), 3 = Ancho completo (el ancho llena la pantalla; si el
// video es más alto se recorta arriba y abajo), 4 = Alto completo (el
// alto llena la pantalla; si el video es más ancho se recorta a los
// lados), 5 = Estirar (llena la pantalla estirando el video, sin
// respetar su proporción). Equivale a los modos RESIZE_MODE_FIT / FILL
// / ZOOM de PlayerView, pero aquí el video se dibuja en un SurfaceView
// y el tamaño se calcula a mano: para Rellenar, Ancho y Alto la
// superficie se hace más grande que su contenedor y el contenedor la
// recorta (clipToBounds).
// ---------------------------------------------------------------------------

fun videoResizeModeName(mode: Int): String = when (mode) {
    1 -> "Rellenar"
    2 -> "Original"
    3 -> "Ancho completo"
    4 -> "Alto completo"
    5 -> "Estirar"
    else -> "Normal"
}

// ---------------------------------------------------------------------------
// Donación (v2.2): igual que en Biblia SL, solo desde Ajustes. Ventana a
// pantalla completa con la imagen de la Cuenta Nu de Débito y botones
// para copiar la cuenta, la CLABE o las dos (copian sin espacios).
// ---------------------------------------------------------------------------

@Composable
fun DonationDialog(onClose: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClose) { Text("✕ Cerrar") }
            }
            Image(
                painter = painterResource(id = R.drawable.donacion),
                contentDescription = "Donación a la Cuenta Nu de Débito",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Número de cuenta (Nu de Débito)", fontWeight = FontWeight.Bold)
                    Text("5195 3773 1452 7450")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        clipboard.setText(AnnotatedString("5195377314527450"))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("CLABE SPEI", fontWeight = FontWeight.Bold)
                    Text("638180010171917003")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        clipboard.setText(AnnotatedString("638180010171917003"))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                }
            }
            Button(
                onClick = {
                    clipboard.setText(
                        AnnotatedString(
                            "Cuenta Nu: 5195377314527450\nCLABE SPEI: 638180010171917003"
                        )
                    )
                    Toast.makeText(context, "Cuentas copiadas", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Copiar las dos cuentas") }
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cerrar") }
        }
    }
}

@Composable
fun VideoSurface(
    mode: Int,
    videoWidth: Int,
    videoHeight: Int,
    modifier: Modifier = Modifier
) {
    // (v2.6) Se usa el tamaño real que reporta ExoPlayer; los datos de
    // MediaStore solo de respaldo (ver PlayerManager.videoSize).
    val realSize by PlayerManager.videoSize.collectAsState()
    val hasReal = realSize.first > 0 && realSize.second > 0
    val vw = if (hasReal) realSize.first else videoWidth
    val vh = if (hasReal) realSize.second else videoHeight
    val aspect = if (vw > 0 && vh > 0) vw.toFloat() / vh else 16f / 9f
    // Superficie actual de ESTA pantalla (v2.3): se guarda para soltarla
    // al salir solo si sigue siendo la actual (ver
    // clearVideoSurfaceIfCurrent). Antes cada pantalla soltaba la
    // superficie al destruirse sin mirar si otra ya se había enganchado.
    val surfaceHolder = remember { object { var view: SurfaceView? = null } }
    DisposableEffect(Unit) {
        onDispose { surfaceHolder.view?.let { PlayerManager.clearVideoSurfaceIfCurrent(it) } }
    }
    BoxWithConstraints(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val boxWidth = maxWidth
        val boxHeight = maxHeight
        val density = LocalDensity.current
        // Tamaño de la superficie según el modo elegido.
        // (v2.6) Antes se usaba Modifier.size, que recorta el tamaño al del
        // contenedor: en Rellenar, Ancho, Alto y Original la imagen salía
        // aplastada en vez de recortada, y en Normal (fillMaxSize +
        // aspectRatio) se estiraba a toda la pantalla. Ahora se calcula el
        // tamaño exacto y requiredSize deja que se salga del contenedor
        // (que lo recorta con clipToBounds).
        val validBox = boxWidth.value > 0f && boxHeight.value > 0f
        val surfaceModifier = if (!validBox) Modifier.fillMaxSize() else when (mode) {
            1 -> {
                // Rellenar: el rectángulo más pequeño de la proporción
                // del video que cubre toda la pantalla (recorta bordes).
                if (boxWidth / boxHeight > aspect) {
                    Modifier.requiredSize(boxWidth, boxWidth / aspect)
                } else {
                    Modifier.requiredSize(boxHeight * aspect, boxHeight)
                }
            }
            2 -> {
                // Original: tamaño real en píxeles pasado a dp.
                val widthDp = with(density) { (if (vw > 0) vw else 1280).toDp() }
                val heightDp = with(density) { (if (vh > 0) vh else 720).toDp() }
                Modifier.requiredSize(widthDp, heightDp)
            }
            3 -> {
                // Ancho completo: el ancho llena el contenedor; si el
                // video es más alto, se recorta arriba y abajo.
                Modifier.requiredSize(boxWidth, boxWidth / aspect)
            }
            4 -> {
                // Alto completo: el alto llena el contenedor; si el
                // video es más ancho, se recorta a los lados.
                Modifier.requiredSize(boxHeight * aspect, boxHeight)
            }
            5 -> {
                // Estirar: llena el contenedor estirando el video, sin
                // respetar su proporción.
                Modifier.fillMaxSize()
            }
            else -> {
                // Normal: el rectángulo más grande de la proporción del
                // video que cabe en la pantalla (sin recortar).
                if (boxWidth / boxHeight > aspect) {
                    Modifier.size(boxHeight * aspect, boxHeight)
                } else {
                    Modifier.size(boxWidth, boxWidth / aspect)
                }
            }
        }
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            surfaceHolder.view = this@apply
                            PlayerManager.setVideoSurface(this@apply)
                        }

                        override fun surfaceChanged(
                            holder: SurfaceHolder,
                            format: Int,
                            width: Int,
                            height: Int
                        ) {
                        }

                        override fun surfaceDestroyed(holder: SurfaceHolder) {}
                    })
                }
            },
            update = { view ->
                surfaceHolder.view = view
                PlayerManager.setVideoSurface(view)
            },
            modifier = surfaceModifier
        )
    }
}

// ---------------------------------------------------------------------------
// Video en vertical estilo YouTube (v1.4): el video arriba en tamaño
// normal (16:9) con sus controles debajo, y la lista de videos debajo
// en la pantalla principal. Solo al girar a horizontal (o pulsar
// pantalla completa) se expande a toda la pantalla.
// ---------------------------------------------------------------------------

@Composable
fun VideoInlinePlayer(
    resizeMode: Int,
    onCycleResizeMode: () -> Unit,
    onClose: () -> Unit,
    onStop: () -> Unit,
    onFullscreen: () -> Unit
) {
    val context = LocalContext.current
    val video by PlayerManager.currentVideo.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    val positionMs by PlayerManager.positionMs.collectAsState()
    val durationMs by PlayerManager.durationMs.collectAsState()
    val isInPip by MainActivity.isInPipFlow.collectAsState()
    BackHandler { onClose() }
    // Al volver de la ventanita PiP (v1.4): se vuelve a enganchar la
    // imagen, que si no solo sonaría el audio.
    LaunchedEffect(isInPip) {
        if (!isInPip) PlayerManager.reattachVideoSurface()
    }
    // Al cambiar de video (v2.3): se vuelve a enganchar la superficie,
    // por si dos videos seguidos tienen el mismo tamaño y la vista no se
    // redibuja sola. La superficie se suelta en VideoSurface, solo si
    // sigue siendo la actual.
    LaunchedEffect(video) {
        if (video != null) PlayerManager.reattachVideoSurface()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
    ) {
        // Superficie del video con el modo de ajuste elegido (v1.6):
        // en vertical ocupa su franja 16:9 y el modo Rellenar u Original
        // se recorta dentro de esa franja.
        VideoSurface(
            mode = resizeMode,
            videoWidth = video?.width ?: 0,
            videoHeight = video?.height ?: 0,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video?.title ?: "Video",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Video • ${formatTime(durationMs)} • ${videoResizeModeName(resizeMode)}",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }
                // Botón de ajuste de video (v1.6): cambia entre Normal,
                // Rellenar y Original; el modo actual se ve en el texto
                // de arriba. Funciona también en vertical.
                TransportIconButton(
                    icon = Icons.Default.AspectRatio,
                    description = "Ajuste de video: ${videoResizeModeName(resizeMode)} (pulsa para cambiar)",
                    color = Color.White,
                    selected = true,
                    onClick = onCycleResizeMode
                )
                Spacer(modifier = Modifier.width(6.dp))
                TransportIconButton(
                    icon = Icons.Default.Fullscreen,
                    description = "Pantalla completa",
                    color = Color.White,
                    selected = true,
                    onClick = onFullscreen
                )
                Spacer(modifier = Modifier.width(6.dp))
                TransportIconButton(
                    icon = Icons.Default.Close,
                    description = "Cerrar video",
                    color = Color.White,
                    selected = true,
                    onClick = onClose
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            SeekSlider(
 positionMs = positionMs,
 durationMs = durationMs,
 onSeek = { PlayerManager.seekTo(it) },
 modifier = Modifier.fillMaxWidth()
 )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = formatTime(positionMs), fontSize = 12.sp, color = Color.White)
                Text(text = formatTime(durationMs), fontSize = 12.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportIconButton(
                    icon = Icons.Default.SkipPrevious,
                    description = "Video anterior",
                    color = NeonBlue,
                    selected = true,
                    onClick = { PlayerManager.previous(context) }
                )
                Spacer(modifier = Modifier.width(16.dp))
                TransportIconButton(
                    icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    description = if (isPlaying) "Pausa" else "Reproducir",
                    color = NeonPurple,
                    selected = true,
                    onClick = { PlayerManager.togglePlayPause(context) }
                )
                Spacer(modifier = Modifier.width(16.dp))
                TransportIconButton(
                    icon = Icons.Default.Stop,
                    description = "Detener por completo",
                    color = NeonRed,
                    selected = true,
                    onClick = onStop
                )
                Spacer(modifier = Modifier.width(16.dp))
                TransportIconButton(
                    icon = Icons.Default.SkipNext,
                    description = "Video siguiente",
                    color = NeonBlue,
                    selected = true,
                    onClick = { PlayerManager.next(context) }
                )
            }
            Text(
                text = "Pulsa pantalla completa para verlo a lo grande en " +
                    "vertical, como en TikTok. Pulsa la X en pantalla " +
                    "completa para volver a esta vista. Al cerrar, el audio " +
                    "sigue en segundo plano; el botón de stop lo detiene todo.",
                fontSize = 11.sp,
                color = Color.LightGray
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Pantalla de video a pantalla completa (v1.3): el video se dibuja en un
// SurfaceView sobre el MISMO ExoPlayer de la música, así que al salir de
// esta pantalla (o apagar la pantalla, o minimizar la app) el audio sigue
// sonando por el servicio en primer plano, con los controles en la
// notificación. Al volver a abrirla, la superficie se vuelve a enganchar
// y se retoma la imagen. Al pulsar en cualquier lugar aparecen o se
// esconden los controles (como en la visualización a pantalla completa),
// que también se esconden solos a los 3 segundos.
// ---------------------------------------------------------------------------

@Composable
fun VideoPlayerScreen(
    isLandscape: Boolean,
    isInPip: Boolean = false,
    resizeMode: Int,
    onCycleResizeMode: () -> Unit,
    onClose: () -> Unit,
    onStop: () -> Unit,
    onDonate: () -> Unit
) {
    val context = LocalContext.current
    val video by PlayerManager.currentVideo.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    KeepScreenOn(isPlaying && !isInPip)
    val positionMs by PlayerManager.positionMs.collectAsState()
    val durationMs by PlayerManager.durationMs.collectAsState()
    var showControls by remember { mutableStateOf(true) }
    // El botón de atrás del teléfono también cierra la pantalla (el
    // audio sigue en segundo plano, como al pulsar la X). En la pantalla
    // completa vertical estilo TikTok (v2.2), atrás y la X vuelven a la
    // vista normal estilo YouTube en vez de cerrar el video. En la
    // ventanita PiP no hay botón de atrás: se sale pulsando la ventana.
    BackHandler(enabled = !isInPip) { onClose() }
    LaunchedEffect(showControls, isInPip) {
        if (showControls && !isInPip) {
            delay(3000)
            showControls = false
        }
    }
    // Al salir de la pantalla se suelta la superficie (se quita la
    // imagen) pero el reproductor NO se detiene: el audio sigue. La
    // superficie se suelta en VideoSurface, solo si sigue siendo la
    // actual (v2.3).
    // Al cambiar de video (v2.3): se vuelve a enganchar la superficie,
    // por si dos videos seguidos tienen el mismo tamaño y la vista no se
    // redibuja sola.
    LaunchedEffect(video) {
        if (video != null) PlayerManager.reattachVideoSurface()
    }
    // Al volver de la ventanita PiP (v1.4): se vuelve a enganchar la
    // imagen, que si no solo sonaría el audio.
    LaunchedEffect(isInPip) {
        if (!isInPip) PlayerManager.reattachVideoSurface()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls }
    ) {
        // Superficie del video con el modo de ajuste elegido (v1.6).
        // Ocupa toda la pantalla, en horizontal y en vertical (v2.0,
        // estilo TikTok: al entrar en vertical se fuerza Rellenar para
        // que no queden bandas negras); con Rellenar se recortan los
        // bordes y con Original se ve a tamaño real. La barra de estado
        // y la de navegación están ocultas (modo inmersivo) mientras
        // esta pantalla está abierta.
        VideoSurface(
            mode = resizeMode,
            videoWidth = video?.width ?: 0,
            videoHeight = video?.height ?: 0,
            modifier = Modifier.fillMaxSize()
        )
        // En la ventanita PiP no se dibujan los controles de pantalla
        // completa: la ventanita lleva solo su botón play/pausa y al
        // pulsarla se vuelve a pantalla completa. La superficie del
        // video sigue enganchada, así que la imagen sigue viéndose.
        if (showControls && !isInPip) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video?.title ?: "Video",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Video • ${formatTime(durationMs)} • ${videoResizeModeName(resizeMode)}",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                    // Botón de ajuste de video (v1.6): cambia entre
                    // Normal, Rellenar y Original; el modo actual se ve
                    // en el texto de arriba.
                    TransportIconButton(
                        icon = Icons.Default.AspectRatio,
                        description = "Ajuste de video: ${videoResizeModeName(resizeMode)} (pulsa para cambiar)",
                        color = Color.White,
                        selected = true,
                        onClick = onCycleResizeMode
                    )
                    // (v2.7) El botón de girar solo aparece en horizontal
                    // (ahí vuelve a vertical). En la pantalla completa
                    // vertical estilo TikTok no tenía función.
                    if (isLandscape) {
                        Spacer(modifier = Modifier.width(6.dp))
                        TransportIconButton(
                            icon = Icons.Default.Favorite,
                            description = "Donación",
                            color = Color.White,
                            selected = true,
                            onClick = onDonate
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    TransportIconButton(
                        icon = Icons.Default.Close,
                        description = if (isLandscape) "Cerrar video" else "Volver a la vista normal",
                        color = Color.White,
                        selected = true,
                        onClick = onClose
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                SeekSlider(
 positionMs = positionMs,
 durationMs = durationMs,
 onSeek = { PlayerManager.seekTo(it) },
 modifier = Modifier.fillMaxWidth()
 )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatTime(positionMs), fontSize = 12.sp, color = Color.White)
                    Text(text = formatTime(durationMs), fontSize = 12.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportIconButton(
                        icon = Icons.Default.SkipPrevious,
                        description = "Video anterior",
                        color = NeonBlue,
                        selected = true,
                        onClick = { PlayerManager.previous(context) }
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    TransportIconButton(
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        description = if (isPlaying) "Pausa" else "Reproducir",
                        color = NeonPurple,
                        selected = true,
                        onClick = { PlayerManager.togglePlayPause(context) }
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    TransportIconButton(
                        icon = Icons.Default.Stop,
                        description = "Detener por completo",
                        color = NeonRed,
                        selected = true,
                        onClick = onStop
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    TransportIconButton(
                        icon = Icons.Default.SkipNext,
                        description = "Video siguiente",
                        color = NeonBlue,
                        selected = true,
                        onClick = { PlayerManager.next(context) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Si sales con el botón de inicio, el video sigue " +
                        "en una ventanita flotante. Si sales de esta " +
                        "pantalla o apagas la pantalla, el audio sigue " +
                        "sonando. Vuelve a la app y toca \"Ver video\" " +
                        "para retomar la imagen. El botón de stop detiene " +
                        "el video por completo.",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun NowPlayingCard(
    cardColor: Color,
    style: String,
    song: Song,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffle: Boolean,
    repeatMode: Int,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .cardSurface(cardColor)
            .padding(12.dp)
    ) {
        Text(text = "Sonando ahora", fontSize = 12.sp, color = NeonPink, fontWeight = FontWeight.Bold)
        Text(text = song.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(text = "${song.artist} • ${song.album}", fontSize = 12.sp, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(8.dp))
        // Visualizador estilo Windows Media Player: barras neón al ritmo
        // de la música, encima de la barra de progreso y los controles.
        VisualizerBars(isPlaying = isPlaying, style = style)
        Spacer(modifier = Modifier.height(6.dp))
        SeekSlider(
 positionMs = positionMs,
 durationMs = durationMs,
 onSeek = onSeek,
 modifier = Modifier.fillMaxWidth()
 )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = formatTime(positionMs), fontSize = 12.sp)
            Text(text = formatTime(durationMs), fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Controles de reproducción (v1.3, v1.4): una sola fila de 6
        // iconos compactos — aleatorio, anterior, play/pausa, siguiente,
        // repetir y STOP — todos de 48 dp con icono de 24 dp, sin letras
        // y sin ocupar más espacio arriba. El giro quedó solo en el
        // encabezado. Stop detiene por completo (no es pausa).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransportIconButton(
                icon = Icons.Default.Shuffle,
                description = if (shuffle) "Aleatorio activado" else "Aleatorio",
                color = NeonOrange,
                selected = shuffle,
                onClick = onToggleShuffle
            )
            Spacer(modifier = Modifier.width(8.dp))
            TransportIconButton(
                icon = Icons.Default.SkipPrevious,
                description = "Anterior",
                color = NeonBlue,
                selected = false,
                onClick = onPrevious
            )
            Spacer(modifier = Modifier.width(8.dp))
            TransportIconButton(
                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                description = if (isPlaying) "Pausa" else "Reproducir",
                color = NeonPurple,
                selected = true,
                onClick = onToggle
            )
            Spacer(modifier = Modifier.width(8.dp))
            TransportIconButton(
                icon = Icons.Default.SkipNext,
                description = "Siguiente",
                color = NeonBlue,
                selected = false,
                onClick = onNext
            )
            Spacer(modifier = Modifier.width(8.dp))
            TransportIconButton(
                icon = if (repeatMode == 2) Icons.Default.RepeatOne else Icons.Default.Repeat,
                description = PlayerManager.repeatLabel(),
                color = NeonRed,
                selected = repeatMode != 0,
                onClick = onCycleRepeat
            )
            Spacer(modifier = Modifier.width(8.dp))
            TransportIconButton(
                icon = Icons.Default.Stop,
                description = "Detener por completo",
                color = NeonRed,
                selected = false,
                onClick = onStop
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Fila de colores con desplazamiento horizontal (v1.3): los 25 colores
// fijos en círculos de 36 dp; se desliza para ver todos sin que ninguno
// se corte a la derecha. La usan los diálogos de color de tarjetas, de
// color de fondo y de color de letras (v1.7).
// ---------------------------------------------------------------------------

@Composable
fun ColorPickerRow(
    selectedName: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CardColorOptions.forEach { (name, color) ->
            val selected = name == selectedName
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) Color.Black else Color.Gray,
                        shape = CircleShape
                    )
                    .fillBg(color, CircleShape)
                    .clickable { onSelect(name) }
            )
        }
    }
}

@Composable
fun EqualizerPanel(
    cardColor: Color,
    enabled: Boolean,
    preset: String,
    bands: List<Short>,
    bass: Int,
    onEnabledChange: (Boolean) -> Unit,
    onPresetChange: (String) -> Unit,
    onBandChange: (Int, Short) -> Unit,
    onBassChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .cardSurface(cardColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Ecualizador", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }
        Text(
            text = if (enabled) "Encendido" else "Apagado",
            fontSize = 12.sp,
            color = if (enabled) NeonGreen else Color.DarkGray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Presets", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EqPresets.keys.forEachIndexed { index, name ->
                val color = NeonColors[index % NeonColors.size]
                CompactButton(
                    text = name,
                    color = color,
                    selected = preset == name,
                    onClick = { onPresetChange(name) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        bands.forEachIndexed { index, level ->
            val name = EqBandNames.getOrElse(index) { "Banda ${index + 1}" }
            Text(text = "$name: ${level / 100} dB", fontSize = 12.sp)
            Slider(
                value = level.toFloat(),
                onValueChange = { onBandChange(index, it.toInt().toShort()) },
                valueRange = -1500f..1500f,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Refuerzo de bajos: $bass", fontSize = 12.sp)
        Slider(
            value = bass.toFloat(),
            onValueChange = { onBassChange(it.toInt()) },
            valueRange = 0f..1000f,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "El preset Altavoces baja los graves y sube medios y agudos " +
                "para que el teléfono no se distorsione.",
            fontSize = 12.sp,
            color = Color.DarkGray
        )
    }
}
