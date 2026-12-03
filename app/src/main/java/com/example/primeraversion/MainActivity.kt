package com.example.primeraversion

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds

// Modelo de cada grabación guardada
data class RecordingItem(
    val id: String,
    val title: String,
    val date: String,
    val durationMs: Long,
    val filePath: String,
    val transcript: String,
    val amplitudes: List<Float>
)

// Pantallas de la app
private sealed interface AppScreen {
    data object Home : AppScreen
    data object Recording : AppScreen
    data class Playback(val recordingId: String, val autoPlay: Boolean = false) : AppScreen
}

// Almacenamiento local permanente en JSON + archivos .wav
private object RecordingStorage {
    private const val META_FILE = "recordings_metadata.json"

    fun getRecordingsDir(context: Context): File {
        return File(context.filesDir, "recordings").apply { if (!exists()) mkdirs() }
    }

    fun loadAll(context: Context): List<RecordingItem> {
        val file = File(context.filesDir, META_FILE)
        if (!file.exists()) return emptyList()
        return try {
            val jsonArray = JSONArray(file.readText())
            val list = mutableListOf<RecordingItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val filePath = obj.getString("filePath")
                if (!File(filePath).exists()) continue
                val ampJson = obj.optJSONArray("amplitudes")
                val amps = mutableListOf<Float>()
                if (ampJson != null) {
                    for (j in 0 until ampJson.length()) {
                        amps.add(ampJson.optDouble(j, 0.15).toFloat())
                    }
                }
                list.add(
                    RecordingItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        date = obj.getString("date"),
                        durationMs = obj.getLong("durationMs"),
                        filePath = filePath,
                        transcript = obj.optString("transcript", ""),
                        amplitudes = amps.ifEmpty { List(60) { 0.18f } }
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAll(context: Context, recordings: List<RecordingItem>) {
        val jsonArray = JSONArray()
        recordings.forEach { rec ->
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("title", rec.title)
                put("date", rec.date)
                put("durationMs", rec.durationMs)
                put("filePath", rec.filePath)
                put("transcript", rec.transcript)
                val ampArray = JSONArray()
                rec.amplitudes.forEach { ampArray.put(it.toDouble()) }
                put("amplitudes", ampArray)
            }
            jsonArray.put(obj)
        }
        File(context.filesDir, META_FILE).writeText(jsonArray.toString())
    }
}

// Motor de grabación real (.wav) + amplitudes en vivo + transcripción en tiempo real
private class LiveVoiceRecorder(
    private val context: Context,
    private val onAmplitude: (Float) -> Unit,
    private val onTranscriptChanged: (finalText: String, partialText: String) -> Unit
) {
    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    private val mainHandler = Handler(Looper.getMainLooper())
    private var audioRecord: AudioRecord? = null
    private var recordingThread: Thread? = null
    private var pipeWriterThread: Thread? = null
    private var pcmTempFile: File? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private var audioPipeQueue: ArrayBlockingQueue<ByteArray>? = null
    private var pipeWriteFd: ParcelFileDescriptor? = null
    private var pipeReadFd: ParcelFileDescriptor? = null

    @Volatile
    private var isRecording = false

    @Volatile
    private var isPaused = false

    @Volatile
    private var pipeUnsupported = false

    private val collectedAmplitudes = mutableListOf<Float>()
    private val finalTranscript = StringBuilder()
    private var currentPartial = ""

    fun start(): Boolean {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val minBufSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (minBufSize <= 0) return false
        val bufferSize = (minBufSize * 2).coerceAtLeast(4096)

        val recorder = try {
            AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.MIC)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(audioFormat)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channelConfig)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .build()
        } catch (_: Exception) {
            return false
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }

        audioRecord = recorder
        pcmTempFile = File(context.cacheDir, "temp_${System.currentTimeMillis()}.pcm")
        collectedAmplitudes.clear()
        finalTranscript.clear()
        currentPartial = ""
        isRecording = true
        isPaused = false
        pipeUnsupported = false

        recorder.startRecording()

        recordingThread = thread(start = true, name = "AudioCaptureThread") {
            val shortBuffer = ShortArray(720) // ~45 ms a 16kHz
            val byteBuffer = ByteArray(shortBuffer.size * 2)
            FileOutputStream(pcmTempFile).use { fos ->
                while (isRecording) {
                    val readCount = recorder.read(shortBuffer, 0, shortBuffer.size)
                    if (readCount > 0 && !isPaused) {
                        var sumSquares = 0.0
                        for (i in 0 until readCount) {
                            val sample = shortBuffer[i]
                            sumSquares += sample.toDouble() * sample.toDouble()
                            byteBuffer[i * 2] = (sample.toInt() and 0xFF).toByte()
                            byteBuffer[i * 2 + 1] = ((sample.toInt() shr 8) and 0xFF).toByte()
                        }
                        val validBytes = readCount * 2
                        fos.write(byteBuffer, 0, validBytes)

                        // Alimenta la tubería del reconocedor sin bloquear la grabación
                        val queue = audioPipeQueue
                        if (queue != null) {
                            val chunk = byteBuffer.copyOf(validBytes)
                            if (!queue.offer(chunk)) {
                                queue.poll()
                                queue.offer(chunk)
                            }
                        }

                        val rms = sqrt(sumSquares / readCount).toFloat()
                        val normalized = (rms / 5500f).coerceIn(0.08f, 1f)
                        synchronized(collectedAmplitudes) {
                            collectedAmplitudes.add(normalized)
                        }
                        mainHandler.post { onAmplitude(normalized) }
                    }
                }
            }
        }

        mainHandler.post { startSpeechListening() }
        return true
    }

    fun setPaused(paused: Boolean) {
        if (isPaused == paused) return
        isPaused = paused
        mainHandler.post {
            if (paused) {
                commitPartialIfNeeded()
                stopSpeechRecognizerInternal()
            } else if (isRecording) {
                startSpeechListening()
            }
        }
    }

    fun stopAndSave(outputWavFile: File): Pair<String, List<Float>> {
        isRecording = false
        isPaused = false

        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            recordingThread?.join(800)
        } catch (_: Exception) {
        }
        audioRecord?.release()
        audioRecord = null

        mainHandler.post { stopSpeechRecognizerInternal() }
        closePipe()

        commitPartialIfNeeded()
        val finalText = finalTranscript.toString().trim()

        val pcm = pcmTempFile
        if (pcm != null && pcm.exists()) {
            writePcmAsWav(pcm, outputWavFile)
            pcm.delete()
        }

        val summaryAmps = synchronized(collectedAmplitudes) {
            downsampleAmplitudes(collectedAmplitudes)
        }
        return finalText to summaryAmps
    }

    fun cancelAndDiscard() {
        isRecording = false
        isPaused = false
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            recordingThread?.join(500)
        } catch (_: Exception) {
        }
        audioRecord?.release()
        audioRecord = null
        mainHandler.post { stopSpeechRecognizerInternal() }
        closePipe()
        pcmTempFile?.delete()
    }

    private fun commitPartialIfNeeded() {
        val partial = currentPartial.trim()
        if (partial.isNotEmpty()) {
            if (finalTranscript.isNotEmpty()) finalTranscript.append(" ")
            finalTranscript.append(partial)
            currentPartial = ""
            onTranscriptChanged(finalTranscript.toString(), "")
        }
    }

    private fun startSpeechListening() {
        if (!isRecording || isPaused) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return

        stopSpeechRecognizerInternal()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        // Compartimos el flujo de audio por pipe para grabar y transcribir sin conflicto
        val usingPipe = !pipeUnsupported
        if (usingPipe) {
            try {
                val pipe = ParcelFileDescriptor.createPipe()
                pipeReadFd = pipe[0]
                pipeWriteFd = pipe[1]
                val queue = ArrayBlockingQueue<ByteArray>(30)
                audioPipeQueue = queue

                val writeFd = pipe[1]
                pipeWriterThread = thread(start = true, name = "SpeechPipeWriter") {
                    try {
                        ParcelFileDescriptor.AutoCloseOutputStream(writeFd).use { out ->
                            while (isRecording && !isPaused && audioPipeQueue === queue) {
                                val data = queue.poll(100, TimeUnit.MILLISECONDS) ?: continue
                                out.write(data)
                            }
                        }
                    } catch (_: Exception) {
                    }
                }

                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, pipe[0])
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, audioFormat)
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, sampleRate)
            } catch (_: Exception) {
                pipeUnsupported = true
                closePipe()
            }
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                if (usingPipe && (error == SpeechRecognizer.ERROR_AUDIO || error == SpeechRecognizer.ERROR_CLIENT)) {
                    pipeUnsupported = true
                }
                closePipe()
                if (isRecording && !isPaused) {
                    val retryDelay = if (error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                    ) 200L else 450L
                    mainHandler.postDelayed({ startSpeechListening() }, retryDelay)
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    if (finalTranscript.isNotEmpty()) finalTranscript.append(" ")
                    finalTranscript.append(text)
                }
                currentPartial = ""
                onTranscriptChanged(finalTranscript.toString(), "")
                closePipe()
                if (isRecording && !isPaused) {
                    mainHandler.postDelayed({ startSpeechListening() }, 150L)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches =
                    partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull()?.trim().orEmpty()
                if (partial.isNotEmpty()) {
                    currentPartial = partial
                    onTranscriptChanged(finalTranscript.toString(), currentPartial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            closePipe()
        }
    }

    private fun stopSpeechRecognizerInternal() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
        closePipe()
    }

    private fun closePipe() {
        audioPipeQueue = null
        try {
            pipeWriteFd?.close()
        } catch (_: Exception) {
        }
        try {
            pipeReadFd?.close()
        } catch (_: Exception) {
        }
        pipeWriteFd = null
        pipeReadFd = null
    }

    private fun writePcmAsWav(pcmFile: File, wavFile: File) {
        val pcmLength = pcmFile.length()
        val totalDataLen = pcmLength + 36
        val byteRate = sampleRate * 2 // 16-bit mono

        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // PCM
        header[21] = 0
        header[22] = 1 // Mono
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = 2 // Block align
        header[33] = 0
        header[34] = 16 // Bits per sample
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (pcmLength and 0xff).toByte()
        header[41] = ((pcmLength shr 8) and 0xff).toByte()
        header[42] = ((pcmLength shr 16) and 0xff).toByte()
        header[43] = ((pcmLength shr 24) and 0xff).toByte()

        FileOutputStream(wavFile).use { out ->
            out.write(header)
            FileInputStream(pcmFile).use { input ->
                input.copyTo(out)
            }
        }
    }

    private fun downsampleAmplitudes(source: List<Float>): List<Float> {
        val targetSize = 72
        if (source.isEmpty()) return List(targetSize) { 0.14f }
        if (source.size <= targetSize) {
            return List(targetSize) { idx ->
                val mapped = (idx.toFloat() / targetSize * source.size).toInt()
                    .coerceIn(0, source.lastIndex)
                source[mapped]
            }
        }
        val bucketSize = source.size.toFloat() / targetSize
        return List(targetSize) { i ->
            val start = (i * bucketSize).toInt().coerceIn(0, source.lastIndex)
            val end = ((i + 1) * bucketSize).toInt().coerceIn(start + 1, source.size)
            var peak = 0.08f
            for (k in start until end) {
                if (source[k] > peak) peak = source[k]
            }
            peak
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)

        setContent {
            var isDarkTheme by remember {
                mutableStateOf(prefs.getBoolean("dark_theme", false))
            }

            val colorScheme = if (isDarkTheme) {
                darkColorScheme(
                    primary = Color(0xFF5B8CFF),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E),
                    surfaceVariant = Color(0xFF2B2D33)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF4A78FF),
                    background = Color(0xFFF3F4F6),
                    surface = Color(0xFFFFFFFF),
                    surfaceVariant = Color(0xFFE5E7EE)
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                MainRecorderApp(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { enabled ->
                        isDarkTheme = enabled
                        prefs.edit { putBoolean("dark_theme", enabled) }
                    }
                )
            }
        }
    }
}

@Composable
fun MainRecorderApp(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var recordings by remember { mutableStateOf(RecordingStorage.loadAll(context)) }
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            currentScreen = AppScreen.Recording
        } else {
            Toast.makeText(
                context,
                "Se necesita permiso del micrófono para grabar",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    when (val screen = currentScreen) {
        is AppScreen.Home -> {
            HomeRecordingsScreen(
                recordings = recordings,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onStartRecordClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        currentScreen = AppScreen.Recording
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onOpenRecording = { id, autoPlay ->
                    currentScreen = AppScreen.Playback(recordingId = id, autoPlay = autoPlay)
                }
            )
        }

        is AppScreen.Recording -> {
            ActiveRecordingScreen(
                nextRecordingNumber = recordings.size + 1,
                onRecordingSaved = { newItem ->
                    val updated = listOf(newItem) + recordings
                    recordings = updated
                    RecordingStorage.saveAll(context, updated)
                    Toast.makeText(context, "Grabación guardada", Toast.LENGTH_SHORT).show()
                    currentScreen = AppScreen.Home
                },
                onCancel = {
                    currentScreen = AppScreen.Home
                }
            )
        }

        is AppScreen.Playback -> {
            val selected = recordings.find { it.id == screen.recordingId }
            if (selected == null) {
                currentScreen = AppScreen.Home
            } else {
                PlaybackDetailScreen(
                    recording = selected,
                    autoPlay = screen.autoPlay,
                    onBack = { currentScreen = AppScreen.Home },
                    onRename = { newTitle ->
                        val updated = recordings.map {
                            if (it.id == selected.id) it.copy(title = newTitle) else it
                        }
                        recordings = updated
                        RecordingStorage.saveAll(context, updated)
                    },
                    onDelete = {
                        File(selected.filePath).delete()
                        val updated = recordings.filterNot { it.id == selected.id }
                        recordings = updated
                        RecordingStorage.saveAll(context, updated)
                        Toast.makeText(context, "Grabación eliminada", Toast.LENGTH_SHORT).show()
                        currentScreen = AppScreen.Home
                    }
                )
            }
        }
    }
}

// =========================================================================
// PANTALLA 1: TODAS LAS GRABACIONES + MENÚ HAMBURGUESA + BÚSQUEDA
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRecordingsScreen(
    recordings: List<RecordingItem>,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onStartRecordClick: () -> Unit,
    onOpenRecording: (id: String, autoPlay: Boolean) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }

    var showExportDialog by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecordings = remember(recordings, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            recordings
        } else {
            recordings.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.transcript.contains(query, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            searchFocusRequester.requestFocus()
        }
    }

    BackHandler(enabled = isSearchActive) {
        searchQuery = ""
        focusManager.clearFocus()
        isSearchActive = false
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Configuración",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Tema oscuro")
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onThemeToggle,
                        thumbContent = if (isDarkTheme) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize)
                                )
                            }
                        } else null
                    )
                }

                NavigationDrawerItem(
                    label = { Text("Exportar transcripciones") },
                    selected = false,
                    icon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        showExportDialog = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (isSearchActive) {
                    // Barra de búsqueda con lupa, botón X y botón Cancelar
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    end = 8.dp,
                                    top = 42.dp,
                                    bottom = 8.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Buscar",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Buscar grabaciones...",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 15.sp
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 15.sp
                                            ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(searchFocusRequester)
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { searchQuery = "" },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Borrar texto",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    focusManager.clearFocus()
                                    isSearchActive = false
                                }
                            ) {
                                Text(
                                    text = "Cancelar",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Todas las grabaciones",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú")
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Buscar")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    isSearchActive && searchQuery.isNotBlank() && filteredRecordings.isEmpty() -> {
                        Text(
                            text = "No se encontraron resultados",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    recordings.isEmpty() -> {
                        Text(
                            text = "Aún no hay grabaciones",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        filteredRecordings.forEachIndexed { index, recording ->
                                            RecordingRow(
                                                recording = recording,
                                                onRowClick = {
                                                    focusManager.clearFocus()
                                                    onOpenRecording(recording.id, false)
                                                },
                                                onPlayClick = {
                                                    focusManager.clearFocus()
                                                    onOpenRecording(recording.id, true)
                                                }
                                            )
                                            if (index < filteredRecordings.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(
                                                        start = 72.dp,
                                                        end = 16.dp
                                                    ),
                                                    thickness = 0.5.dp,
                                                    color = MaterialTheme.colorScheme.outlineVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Botón rojo de grabar abajo en el centro
                RecordFloatingButton(
                    onClick = onStartRecordClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                )
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar transcripciones") },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Exportar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// =========================================================================
// PANTALLA 2: GRABANDO (ESTILO "RECORD ANYTHING" + SWITCH CON TEXTO)
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveRecordingScreen(
    nextRecordingNumber: Int,
    onRecordingSaved: (RecordingItem) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Audio, 1 = Transcripción
    var isPaused by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }

    var finalTranscript by remember { mutableStateOf("") }
    var partialTranscript by remember { mutableStateOf("") }
    val liveAmplitudes = remember { mutableStateListOf<Float>() }

    val recorder = remember {
        LiveVoiceRecorder(
            context = context,
            onAmplitude = { amp ->
                liveAmplitudes.add(amp)
                if (liveAmplitudes.size > 90) {
                    liveAmplitudes.removeAt(0)
                }
            },
            onTranscriptChanged = { finalTxt, partialTxt ->
                finalTranscript = finalTxt
                partialTranscript = partialTxt
            }
        )
    }

    // Inicia grabación automáticamente al entrar
    DisposableEffect(Unit) {
        val started = recorder.start()
        if (!started) {
            Toast.makeText(context, "No se pudo iniciar el micrófono", Toast.LENGTH_SHORT).show()
            onCancel()
        }
        onDispose {
            recorder.cancelAndDiscard()
        }
    }

    // Contador preciso (se detiene al pausar)
    LaunchedEffect(isPaused) {
        var lastTick = System.currentTimeMillis()
        while (!isPaused) {
            delay(50.milliseconds)
            val now = System.currentTimeMillis()
            elapsedMs += (now - lastTick)
            lastTick = now
        }
    }

    BackHandler {
        recorder.cancelAndDiscard()
        onCancel()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isPaused) "Grabación en pausa" else "Grabando...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        recorder.cancelAndDiscard()
                        onCancel()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Switch superior tipo píldora con texto (Audio | Transcripción)
            AudioTranscriptSwitch(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Área central: Ondas en vivo O Transcripción en tiempo real
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (selectedTab == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LiveWaveformCanvas(
                            amplitudes = liveAmplitudes,
                            barColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                } else {
                    val scrollState = rememberScrollState()
                    val fullDisplayText = buildString {
                        if (finalTranscript.isNotBlank()) append(finalTranscript)
                        if (partialTranscript.isNotBlank()) {
                            if (isNotEmpty()) append(" ")
                            append(partialTranscript)
                        }
                    }

                    LaunchedEffect(fullDisplayText) {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        if (fullDisplayText.isEmpty()) {
                            Text(
                                text = if (isPaused) {
                                    "Grabación pausada"
                                } else {
                                    "Habla para ver la transcripción en tiempo real..."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                            ) {
                                if (finalTranscript.isNotBlank()) {
                                    Text(
                                        text = finalTranscript,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp
                                    )
                                }
                                if (partialTranscript.isNotBlank()) {
                                    if (finalTranscript.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                    Text(
                                        text = partialTranscript,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Contador estilo "Record anything" (00:05.78)
            Text(
                text = formatStopwatch(elapsedMs),
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Botones de Pausar/Reanudar y Parar debajo del contador
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Pausar / Reanudar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = {
                            isPaused = !isPaused
                            recorder.setPaused(isPaused)
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(70.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (isPaused) "Reanudar" else "Pausar",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isPaused) "Reanudar" else "Pausar",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Botón Parar (guarda la grabación)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = {
                            val id = UUID.randomUUID().toString()
                            val wavFile = File(
                                RecordingStorage.getRecordingsDir(context),
                                "rec_$id.wav"
                            )
                            val (savedTranscript, savedAmps) = recorder.stopAndSave(wavFile)
                            val dateStr = SimpleDateFormat(
                                "d MMM, h:mm a",
                                Locale.getDefault()
                            ).format(Date())

                            val item = RecordingItem(
                                id = id,
                                title = "Grabación ${String.format(Locale.getDefault(), "%03d", nextRecordingNumber)}",
                                date = dateStr,
                                durationMs = elapsedMs.coerceAtLeast(500L),
                                filePath = wavFile.absolutePath,
                                transcript = savedTranscript,
                                amplitudes = savedAmps
                            )
                            onRecordingSaved(item)
                        },
                        shape = CircleShape,
                        color = Color(0xFFE53935),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(70.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Parar",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Parar",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =========================================================================
// PANTALLA 3: REPRODUCCIÓN + ONDAS ANIMADAS + TRANSCRIPCIÓN + 3 PUNTITOS
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackDetailScreen(
    recording: RecordingItem,
    autoPlay: Boolean,
    onBack: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Audio, 1 = Transcripción
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var renameText by remember(recording.title) { mutableStateOf(recording.title) }

    var isPlaying by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableIntStateOf(0) }
    var totalDurationMs by remember(recording.id) {
        mutableIntStateOf(recording.durationMs.toInt().coerceAtLeast(1000))
    }
    var animPhase by remember { mutableFloatStateOf(0f) }

    val mediaPlayer = remember(recording.id) { MediaPlayer() }

    DisposableEffect(recording.id) {
        try {
            mediaPlayer.setDataSource(recording.filePath)
            mediaPlayer.prepare()
            if (mediaPlayer.duration > 0) {
                totalDurationMs = mediaPlayer.duration
            }
            mediaPlayer.setOnCompletionListener {
                isPlaying = false
                currentPosMs = 0
                try {
                    mediaPlayer.seekTo(0)
                } catch (_: Exception) {
                }
            }
            if (autoPlay) {
                mediaPlayer.start()
                isPlaying = true
            }
        } catch (_: Exception) {
        }

        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    // Actualiza la posición y la animación de las ondas al reproducir
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            try {
                currentPosMs = mediaPlayer.currentPosition
            } catch (_: Exception) {
            }
            animPhase += 0.35f
            delay(45.milliseconds)
        }
    }

    BackHandler { onBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = recording.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = recording.date,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Opciones"
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Renombrar") },
                                leadingIcon = {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                },
                                onClick = {
                                    showMenu = false
                                    renameText = recording.title
                                    showRenameDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Eliminar grabación",
                                        color = Color(0xFFE53935)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color(0xFFE53935)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Switch superior tipo píldora con texto (Audio | Transcripción)
            AudioTranscriptSwitch(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Contenido central: Ondas de reproducción O Transcripción guardada
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (selectedTab == 0) {
                    val progress = (currentPosMs.toFloat() / totalDurationMs.toFloat())
                        .coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PlaybackWaveformCanvas(
                            amplitudes = recording.amplitudes,
                            progress = progress,
                            isPlaying = isPlaying,
                            animPhase = animPhase,
                            playedColor = MaterialTheme.colorScheme.primary,
                            unplayedColor = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        if (recording.transcript.isBlank()) {
                            Text(
                                text = "Sin transcripción disponible",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = recording.transcript,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 17.sp,
                                    lineHeight = 27.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Barra de progreso interactiva + tiempos
            Slider(
                value = currentPosMs.toFloat().coerceIn(0f, totalDurationMs.toFloat()),
                onValueChange = { newValue ->
                    val target = newValue.toInt()
                    currentPosMs = target
                    try {
                        mediaPlayer.seekTo(target)
                    } catch (_: Exception) {
                    }
                },
                valueRange = 0f..totalDurationMs.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDurationMmSs(currentPosMs.toLong()),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDurationMmSs(totalDurationMs.toLong()),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Botón principal de reproducir / pausar
            Surface(
                onClick = {
                    try {
                        if (isPlaying) {
                            mediaPlayer.pause()
                            isPlaying = false
                        } else {
                            mediaPlayer.start()
                            isPlaying = true
                        }
                    } catch (_: Exception) {
                    }
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
    }

    // Diálogo para renombrar
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Renombrar grabación") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    placeholder = { Text("Nombre de la grabación") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameText.trim()
                        if (trimmed.isNotEmpty()) {
                            onRename(trimmed)
                            showRenameDialog = false
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para confirmar eliminación
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar grabación") },
            text = { Text("¿Seguro que deseas eliminar \"${recording.title}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Eliminar", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// =========================================================================
// COMPONENTES COMPARTIDOS (SWITCH PÍLDORA, ONDAS, FILA Y BOTÓN GRABAR)
// =========================================================================

@Composable
fun AudioTranscriptSwitch(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .width(260.dp)
            .height(44.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Audio", "Transcripción").forEachIndexed { index, label ->
                val isSelected = selectedTab == index
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .clickable { onTabSelected(index) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveWaveformCanvas(
    amplitudes: List<Float>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxBars = 48
        val spacing = size.width / maxBars
        val barWidth = (spacing * 0.52f).coerceAtLeast(3f)
        val centerY = size.height / 2f

        // Línea guía central sutil
        drawLine(
            color = barColor.copy(alpha = 0.18f),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 2f
        )

        val visible = amplitudes.takeLast(maxBars)
        val startOffset = maxBars - visible.size

        visible.forEachIndexed { idx, amp ->
            val x = (startOffset + idx) * spacing + (spacing - barWidth) / 2f
            val barHeight = (amp.coerceIn(0.08f, 1f) * size.height * 0.88f).coerceAtLeast(10f)
            val top = centerY - barHeight / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun PlaybackWaveformCanvas(
    amplitudes: List<Float>,
    progress: Float,
    isPlaying: Boolean,
    animPhase: Float,
    playedColor: Color,
    unplayedColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val bars = amplitudes.ifEmpty { List(60) { 0.16f } }
        val count = bars.size
        val spacing = size.width / count
        val barWidth = (spacing * 0.55f).coerceAtLeast(3f)
        val centerY = size.height / 2f
        val playheadX = size.width * progress

        bars.forEachIndexed { idx, baseAmp ->
            val x = idx * spacing + (spacing - barWidth) / 2f
            val barProgress = idx.toFloat() / count.coerceAtLeast(1)
            val isPlayed = barProgress <= progress

            // Pulso animado suave mientras se reproduce el audio
            val pulse = if (isPlaying) {
                val dist = kotlin.math.abs(barProgress - progress)
                val wave = 0.88f + 0.22f * sin(animPhase + idx * 0.6f)
                if (dist < 0.08f) wave * 1.15f else wave
            } else {
                1f
            }

            val finalAmp = (baseAmp * pulse).coerceIn(0.08f, 1f)
            val barHeight = (finalAmp * size.height * 0.86f).coerceAtLeast(10f)
            val top = centerY - barHeight / 2f

            drawRoundRect(
                color = if (isPlayed) playedColor else unplayedColor,
                topLeft = Offset(x, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }

        // Indicador vertical del punto de reproducción
        drawLine(
            color = playedColor,
            start = Offset(playheadX, 6f),
            end = Offset(playheadX, size.height - 6f),
            strokeWidth = 3f
        )
    }
}

@Composable
fun RecordingRow(
    recording: RecordingItem,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onPlayClick,
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recording.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = recording.date,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = formatDurationMmSs(recording.durationMs),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RecordFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        label = "recordButtonScale"
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
        modifier = modifier
            .size(74.dp)
            .scale(scale)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(color = Color(0xFFE53935), shape = CircleShape)
        )
    }
}

private fun formatStopwatch(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val centiseconds = (ms % 1000) / 10
    return String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, centiseconds)
}

private fun formatDurationMmSs(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}