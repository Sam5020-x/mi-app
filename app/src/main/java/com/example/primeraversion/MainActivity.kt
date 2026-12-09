    package com.example.primeraversion

    // CONSERVA AQUÍ TU LÍNEA: package com.tu.paquete

    import android.Manifest
    import android.content.ClipData
    import android.content.ContentValues
    import android.content.Context
    import android.content.Intent
    import android.content.pm.PackageManager
    import android.media.AudioFormat
    import android.media.AudioRecord
    import android.media.MediaPlayer
    import android.media.MediaRecorder
    import android.net.Uri
    import android.os.Build
    import android.os.Bundle
    import android.os.Environment
    import android.os.Handler
    import android.os.Looper
    import android.os.ParcelFileDescriptor
    import android.provider.MediaStore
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
    import androidx.compose.foundation.border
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
    import androidx.compose.foundation.layout.navigationBarsPadding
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
    import androidx.compose.material.icons.filled.CheckCircle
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
    import androidx.compose.material.icons.filled.SelectAll
    import androidx.compose.material.icons.filled.Share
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
    import androidx.compose.ui.draw.alpha
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.draw.scale
    import androidx.compose.ui.focus.FocusRequester
    import androidx.compose.ui.focus.focusRequester
    import androidx.compose.ui.geometry.CornerRadius
    import androidx.compose.ui.geometry.Offset
    import androidx.compose.ui.geometry.Size
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.SolidColor
    import androidx.compose.ui.graphics.vector.ImageVector
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.platform.LocalFocusManager
    import androidx.compose.ui.text.TextStyle
    import androidx.compose.ui.text.font.FontFamily
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextOverflow
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.core.content.ContextCompat
    import androidx.core.content.FileProvider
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

    // Modelo de cada grabación guardada (audio .wav + transcripción .txt)
    data class RecordingItem(
        val id: String,
        val title: String,
        val date: String,
        val durationMs: Long,
        val filePath: String,
        val transcriptFilePath: String,
        val transcript: String,
        val amplitudes: List<Float>
    )

    private data class TranscriptSegment(
        val timestampMs: Long,
        val text: String
    )

    // Pantallas de la app
    private sealed interface AppScreen {
        data object Home : AppScreen
        data object Recording : AppScreen
        data class Playback(val recordingId: String, val autoPlay: Boolean = false) : AppScreen
    }

    // Almacenamiento local permanente en JSON + archivos .wav y .txt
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
                    val id = obj.getString("id")
                    val filePath = obj.getString("filePath")
                    if (!File(filePath).exists()) continue

                    val defaultTxtPath = File(getRecordingsDir(context), "rec_$id.txt").absolutePath
                    val transcriptFilePath = obj.optString("transcriptFilePath", "").ifBlank {
                        defaultTxtPath
                    }
                    val jsonTranscript = obj.optString("transcript", "")
                    val txtFile = File(transcriptFilePath)

                    // Lee la transcripción desde el .txt; si es una grabación vieja sin .txt, lo crea
                    val transcript = if (txtFile.exists()) {
                        txtFile.readText(Charsets.UTF_8)
                    } else {
                        try {
                            txtFile.writeText(jsonTranscript, Charsets.UTF_8)
                        } catch (_: Exception) {
                        }
                        jsonTranscript
                    }

                    val ampJson = obj.optJSONArray("amplitudes")
                    val amps = mutableListOf<Float>()
                    if (ampJson != null) {
                        for (j in 0 until ampJson.length()) {
                            amps.add(ampJson.optDouble(j, 0.15).toFloat())
                        }
                    }
                    list.add(
                        RecordingItem(
                            id = id,
                            title = obj.getString("title"),
                            date = obj.getString("date"),
                            durationMs = obj.getLong("durationMs"),
                            filePath = filePath,
                            transcriptFilePath = transcriptFilePath,
                            transcript = transcript,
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
                // Garantiza que el archivo .txt exista y esté sincronizado
                try {
                    val txtFile = File(rec.transcriptFilePath)
                    if (!txtFile.exists()) {
                        txtFile.parentFile?.mkdirs()
                        txtFile.writeText(rec.transcript, Charsets.UTF_8)
                    }
                } catch (_: Exception) {
                }

                val obj = JSONObject().apply {
                    put("id", rec.id)
                    put("title", rec.title)
                    put("date", rec.date)
                    put("durationMs", rec.durationMs)
                    put("filePath", rec.filePath)
                    put("transcriptFilePath", rec.transcriptFilePath)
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

    // Motor de grabación real (.wav) + amplitudes + transcripción acumulativa con marcas de tiempo (.txt)
    private class LiveVoiceRecorder(
        private val context: Context,
        private val onAmplitude: (Float) -> Unit,
        private val onTranscriptChanged: (finalText: String, partialText: String) -> Unit
    ) {
        private val sampleRate = 16000
        private val channelConfig = AudioFormat.CHANNEL_IN_MONO
        private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

        private val mainHandler = Handler(Looper.getMainLooper())
        private val restartSpeechRunnable = Runnable { startSpeechListening() }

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

        @Volatile
        private var totalSamplesWritten = 0L

        private val collectedAmplitudes = mutableListOf<Float>()
        private val confirmedSegments = mutableListOf<TranscriptSegment>()
        private var currentPartial = ""
        private var currentPartialStartMs = -1L
        private var pendingSpeechStartMs = -1L
        private var recognitionSessionId = 0

        private fun getRecordedDurationMs(): Long {
            return (totalSamplesWritten * 1000L) / sampleRate
        }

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
            confirmedSegments.clear()
            currentPartial = ""
            currentPartialStartMs = -1L
            pendingSpeechStartMs = -1L
            totalSamplesWritten = 0L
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
                            totalSamplesWritten += readCount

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

        fun stopAndSave(outputWavFile: File, outputTxtFile: File): Pair<String, List<Float>> {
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

            commitPartialIfNeeded()
            stopSpeechRecognizerInternal()
            closePipe()

            val finalText = buildConfirmedText().trim()

            val pcm = pcmTempFile
            if (pcm != null && pcm.exists()) {
                writePcmAsWav(pcm, outputWavFile)
                pcm.delete()
            }

            // Guarda la transcripción con marcas de tiempo en archivo .txt
            outputTxtFile.parentFile?.mkdirs()
            outputTxtFile.writeText(finalText, Charsets.UTF_8)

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

        private fun buildConfirmedText(): String {
            return confirmedSegments.joinToString("\n") { seg ->
                "[${formatDurationMmSs(seg.timestampMs)}] ${seg.text}"
            }
        }

        private fun buildPartialDisplayText(): String {
            val clean = currentPartial.trim()
            if (clean.isEmpty()) return ""
            val ts = if (currentPartialStartMs >= 0L) currentPartialStartMs else getRecordedDurationMs()
            return "[${formatDurationMmSs(ts)}] $clean"
        }

        private fun notifyTranscript() {
            onTranscriptChanged(buildConfirmedText(), buildPartialDisplayText())
        }

        private fun appendConfirmedText(rawText: String, timestampMs: Long) {
            var clean = rawText.trim()
            if (clean.isEmpty()) return

            val last = confirmedSegments.lastOrNull()
            if (last != null) {
                if (last.text.equals(clean, ignoreCase = true)) {
                    return
                }
                // Si el motor devolvió el segmento ya guardado seguido de texto nuevo, conserva solo lo nuevo
                if (clean.startsWith(last.text, ignoreCase = true) && clean.length > last.text.length) {
                    val remainder = clean.substring(last.text.length).trim()
                    if (remainder.isNotEmpty()) {
                        clean = remainder
                    } else {
                        return
                    }
                }
            }

            confirmedSegments.add(TranscriptSegment(timestampMs.coerceAtLeast(0L), clean))
        }

        private fun commitPartialIfNeeded() {
            val partial = currentPartial.trim()
            if (partial.isNotEmpty()) {
                val ts = if (currentPartialStartMs >= 0L) {
                    currentPartialStartMs
                } else {
                    getRecordedDurationMs()
                }
                appendConfirmedText(partial, ts)
                currentPartial = ""
                currentPartialStartMs = -1L
                pendingSpeechStartMs = -1L
                notifyTranscript()
            }
        }

        // Detecta si el nuevo texto parcial sigue siendo la misma frase o si el motor reinició a otra oración
        private fun isContinuationOf(previous: String, current: String): Boolean {
            val prevWords = previous.lowercase(Locale.getDefault())
                .split(Regex("\\s+")).filter { it.isNotBlank() }
            val currWords = current.lowercase(Locale.getDefault())
                .split(Regex("\\s+")).filter { it.isNotBlank() }
            if (prevWords.isEmpty() || currWords.isEmpty()) return true

            // Si ya había una frase larga y de pronto el parcial se encoge a menos de la mitad, es una frase nueva
            if (prevWords.size >= 4 && currWords.size * 2 < prevWords.size) {
                return false
            }

            val p0 = prevWords.first()
            val c0 = currWords.first()
            if (c0.startsWith(p0.take(3)) || p0.startsWith(c0.take(3))) {
                return true
            }

            val prevSet = prevWords.toSet()
            val common = currWords.count { it in prevSet }
            val minLen = minOf(prevWords.size, currWords.size)

            return when {
                prevWords.size == 1 -> common > 0 || p0.length <= 4
                prevWords.size == 2 -> common >= 1
                else -> common.toFloat() / minLen >= 0.35f
            }
        }

        private fun startSpeechListening() {
            if (!isRecording || isPaused) return
            if (!SpeechRecognizer.isRecognitionAvailable(context)) return

            // Asegura no perder texto parcial previo antes de iniciar una nueva sesión
            commitPartialIfNeeded()
            stopSpeechRecognizerInternal()

            val mySessionId = ++recognitionSessionId
            pendingSpeechStartMs = -1L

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
                // Habilita puntuación y mayúsculas automáticas en Android 13+ (ignorado en versiones anteriores)
                putExtra("android.speech.extra.ENABLE_FORMATTING", "quality")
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

                override fun onBeginningOfSpeech() {
                    if (mySessionId != recognitionSessionId) return
                    if (pendingSpeechStartMs < 0L) {
                        pendingSpeechStartMs = getRecordedDurationMs()
                    }
                }

                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    if (mySessionId != recognitionSessionId) return
                    // Confirma cualquier texto parcial antes de reiniciar para no perder nada
                    commitPartialIfNeeded()

                    if (usingPipe && (error == SpeechRecognizer.ERROR_AUDIO || error == SpeechRecognizer.ERROR_CLIENT)) {
                        pipeUnsupported = true
                    }
                    closePipe()
                    if (isRecording && !isPaused) {
                        val retryDelay = if (error == SpeechRecognizer.ERROR_NO_MATCH ||
                            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                        ) 150L else 350L
                        mainHandler.removeCallbacks(restartSpeechRunnable)
                        mainHandler.postDelayed(restartSpeechRunnable, retryDelay)
                    }
                }

                override fun onResults(results: Bundle?) {
                    if (mySessionId != recognitionSessionId) return
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull()?.trim().orEmpty()

                    val ts = when {
                        currentPartialStartMs >= 0L -> currentPartialStartMs
                        pendingSpeechStartMs >= 0L -> pendingSpeechStartMs
                        else -> getRecordedDurationMs()
                    }

                    if (text.isNotEmpty()) {
                        if (currentPartial.isNotBlank() && !isContinuationOf(currentPartial, text)) {
                            appendConfirmedText(currentPartial, ts)
                            appendConfirmedText(text, getRecordedDurationMs())
                        } else {
                            appendConfirmedText(text, ts)
                        }
                        currentPartial = ""
                        currentPartialStartMs = -1L
                        pendingSpeechStartMs = -1L
                        notifyTranscript()
                    } else {
                        commitPartialIfNeeded()
                    }

                    closePipe()
                    if (isRecording && !isPaused) {
                        mainHandler.removeCallbacks(restartSpeechRunnable)
                        mainHandler.postDelayed(restartSpeechRunnable, 120L)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (mySessionId != recognitionSessionId || !isRecording || isPaused) return

                    val stable = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim().orEmpty()
                    val unstable = partialResults
                        ?.getStringArrayList("android.speech.extra.UNSTABLE_TEXT")
                        ?.firstOrNull()?.trim().orEmpty()

                    val partial = when {
                        stable.isEmpty() -> unstable
                        unstable.isEmpty() -> stable
                        stable.endsWith(unstable, ignoreCase = true) -> stable
                        unstable.startsWith(stable, ignoreCase = true) -> unstable
                        else -> "$stable $unstable"
                    }.trim()

                    if (partial.isEmpty()) return

                    if (currentPartial.isEmpty()) {
                        currentPartialStartMs = if (pendingSpeechStartMs >= 0L) {
                            pendingSpeechStartMs
                        } else {
                            getRecordedDurationMs()
                        }
                        currentPartial = partial
                    } else if (isContinuationOf(currentPartial, partial)) {
                        currentPartial = partial
                    } else {
                        // El motor empezó otra oración sin disparar onResults: guardamos la anterior primero
                        val prevTs = if (currentPartialStartMs >= 0L) {
                            currentPartialStartMs
                        } else {
                            getRecordedDurationMs()
                        }
                        appendConfirmedText(currentPartial, prevTs)
                        currentPartial = partial
                        currentPartialStartMs = getRecordedDurationMs()
                        pendingSpeechStartMs = currentPartialStartMs
                    }

                    notifyTranscript()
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
            recognitionSessionId++
            mainHandler.removeCallbacks(restartSpeechRunnable)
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
                    },
                    onRenameRecording = { id, newTitle ->
                        val updated = recordings.map {
                            if (it.id == id) it.copy(title = newTitle) else it
                        }
                        recordings = updated
                        RecordingStorage.saveAll(context, updated)
                    },
                    onDeleteRecordings = { ids ->
                        recordings.filter { it.id in ids }.forEach { rec ->
                            File(rec.filePath).delete()
                            File(rec.transcriptFilePath).delete()
                        }
                        val updated = recordings.filterNot { it.id in ids }
                        recordings = updated
                        RecordingStorage.saveAll(context, updated)
                        val msg = if (ids.size == 1) {
                            "Grabación eliminada"
                        } else {
                            "${ids.size} grabaciones eliminadas"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(context, "Grabación y transcripción guardadas", Toast.LENGTH_SHORT).show()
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
                            File(selected.transcriptFilePath).delete()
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
// PANTALLA 1: TODAS LAS GRABACIONES + MENÚ 3 PUNTOS + SELECCIÓN MÚLTIPLE
// =========================================================================
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun HomeRecordingsScreen(
        recordings: List<RecordingItem>,
        isDarkTheme: Boolean,
        onThemeToggle: (Boolean) -> Unit,
        onStartRecordClick: () -> Unit,
        onOpenRecording: (id: String, autoPlay: Boolean) -> Unit,
        onRenameRecording: (id: String, newTitle: String) -> Unit,
        onDeleteRecordings: (ids: Set<String>) -> Unit
    ) {
        val context = LocalContext.current
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val focusManager = LocalFocusManager.current
        val searchFocusRequester = remember { FocusRequester() }

        var showExportDialog by remember { mutableStateOf(false) }
        var isSearchActive by remember { mutableStateOf(false) }
        var searchQuery by remember { mutableStateOf("") }

        var isSelectionMode by remember { mutableStateOf(false) }
        var selectedIds by remember { mutableStateOf(setOf<String>()) }
        var recordingToRename by remember { mutableStateOf<RecordingItem?>(null) }
        var renameText by remember { mutableStateOf("") }
        var recordingToDelete by remember { mutableStateOf<RecordingItem?>(null) }
        var showMultiDeleteDialog by remember { mutableStateOf(false) }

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

        val allVisibleSelected = filteredRecordings.isNotEmpty() &&
                filteredRecordings.all { it.id in selectedIds }

        LaunchedEffect(isSearchActive) {
            if (isSearchActive) {
                searchFocusRequester.requestFocus()
            }
        }

        LaunchedEffect(recordings) {
            val existingIds = recordings.map { it.id }.toSet()
            selectedIds = selectedIds.intersect(existingIds)
            if (recordings.isEmpty() && isSelectionMode) {
                isSelectionMode = false
            }
        }

        BackHandler(enabled = isSelectionMode || isSearchActive) {
            if (isSelectionMode) {
                isSelectionMode = false
                selectedIds = emptySet()
            } else {
                searchQuery = ""
                focusManager.clearFocus()
                isSearchActive = false
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isSelectionMode,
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
                    when {
                        isSelectionMode -> {
                            TopAppBar(
                                navigationIcon = {
                                    IconButton(
                                        onClick = {
                                            selectedIds = emptySet()
                                            isSelectionMode = false
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Deseleccionar y salir"
                                        )
                                    }
                                },
                                title = {
                                    Text(
                                        text = when (selectedIds.size) {
                                            0 -> "Seleccionar elementos"
                                            1 -> "1 seleccionado"
                                            else -> "${selectedIds.size} seleccionados"
                                        },
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            selectedIds = if (allVisibleSelected) {
                                                emptySet()
                                            } else {
                                                filteredRecordings.map { it.id }.toSet()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SelectAll,
                                            contentDescription = if (allVisibleSelected) {
                                                "Deseleccionar todo"
                                            } else {
                                                "Seleccionar todo"
                                            },
                                            tint = if (allVisibleSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }

                        isSearchActive -> {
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
                        }

                        else -> {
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
                },
                bottomBar = {
                    if (isSelectionMode) {
                        val selectedItems = recordings.filter { it.id in selectedIds }
                        val hasSelection = selectedItems.isNotEmpty()

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 10.dp,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(vertical = 10.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SelectionBottomAction(
                                    icon = Icons.Default.FileDownload,
                                    label = "Descargar",
                                    enabled = hasSelection,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        downloadRecordingsToDevice(context, selectedItems)
                                        isSelectionMode = false
                                        selectedIds = emptySet()
                                    }
                                )
                                SelectionBottomAction(
                                    icon = Icons.Default.Share,
                                    label = "Enviar",
                                    enabled = hasSelection,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        shareRecordings(context, selectedItems)
                                    }
                                )
                                SelectionBottomAction(
                                    icon = Icons.Default.Delete,
                                    label = "Eliminar",
                                    enabled = hasSelection,
                                    tint = Color(0xFFE53935),
                                    onClick = {
                                        showMultiDeleteDialog = true
                                    }
                                )
                            }
                        }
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
                                contentPadding = PaddingValues(
                                    top = 8.dp,
                                    bottom = if (isSelectionMode) 24.dp else 120.dp
                                )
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
                                                val isSelected = recording.id in selectedIds
                                                RecordingRow(
                                                    recording = recording,
                                                    isSelectionMode = isSelectionMode,
                                                    isSelected = isSelected,
                                                    isDarkTheme = isDarkTheme,
                                                    onRowClick = {
                                                        focusManager.clearFocus()
                                                        if (isSelectionMode) {
                                                            selectedIds = if (isSelected) {
                                                                selectedIds - recording.id
                                                            } else {
                                                                selectedIds + recording.id
                                                            }
                                                        } else {
                                                            onOpenRecording(recording.id, false)
                                                        }
                                                    },
                                                    onPlayClick = {
                                                        focusManager.clearFocus()
                                                        if (isSelectionMode) {
                                                            selectedIds = if (isSelected) {
                                                                selectedIds - recording.id
                                                            } else {
                                                                selectedIds + recording.id
                                                            }
                                                        } else {
                                                            onOpenRecording(recording.id, true)
                                                        }
                                                    },
                                                    onSelectFromMenu = {
                                                        focusManager.clearFocus()
                                                        isSelectionMode = true
                                                        selectedIds = setOf(recording.id)
                                                    },
                                                    onRenameFromMenu = {
                                                        renameText = recording.title
                                                        recordingToRename = recording
                                                    },
                                                    onDeleteFromMenu = {
                                                        recordingToDelete = recording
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

                    if (!isSelectionMode) {
                        RecordFloatingButton(
                            onClick = onStartRecordClick,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 28.dp)
                        )
                    }
                }
            }
        }

        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { showExportDialog = false },
                title = { Text("Exportar transcripciones") },
                text = {
                    Text(
                        if (recordings.isEmpty()) {
                            "No hay grabaciones para exportar."
                        } else {
                            "Se guardarán los audios (.wav) y las transcripciones (.txt) en tu carpeta Descargas/Grabaciones."
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            if (recordings.isNotEmpty()) {
                                downloadRecordingsToDevice(context, recordings)
                            }
                        }
                    ) {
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

        recordingToRename?.let { item ->
            AlertDialog(
                onDismissRequest = { recordingToRename = null },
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
                                onRenameRecording(item.id, trimmed)
                                recordingToRename = null
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recordingToRename = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        recordingToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { recordingToDelete = null },
                title = { Text("Eliminar grabación") },
                text = { Text("¿Seguro que deseas eliminar \"${item.title}\"? Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteRecordings(setOf(item.id))
                            recordingToDelete = null
                        }
                    ) {
                        Text("Eliminar", color = Color(0xFFE53935))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recordingToDelete = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (showMultiDeleteDialog) {
            val count = selectedIds.size
            AlertDialog(
                onDismissRequest = { showMultiDeleteDialog = false },
                title = {
                    Text(if (count == 1) "Eliminar grabación" else "Eliminar $count grabaciones")
                },
                text = {
                    Text(
                        if (count == 1) {
                            "¿Seguro que deseas eliminar la grabación seleccionada? Esta acción no se puede deshacer."
                        } else {
                            "¿Seguro que deseas eliminar las $count grabaciones seleccionadas? Esta acción no se puede deshacer."
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val toDelete = selectedIds
                            showMultiDeleteDialog = false
                            isSelectionMode = false
                            selectedIds = emptySet()
                            onDeleteRecordings(toDelete)
                        }
                    ) {
                        Text("Eliminar", color = Color(0xFFE53935))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMultiDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }

    // =========================================================================
// PANTALLA 2: GRABANDO (ONDAS EN VIVO + TRANSCRIPCIÓN CON MARCAS DE TIEMPO)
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
                AudioTranscriptSwitch(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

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
                        val hasAnyText = finalTranscript.isNotBlank() || partialTranscript.isNotBlank()

                        LaunchedEffect(finalTranscript, partialTranscript) {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                        ) {
                            if (!hasAnyText) {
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
                                TimestampedTranscriptView(
                                    confirmedText = finalTranscript,
                                    partialText = partialTranscript,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(scrollState)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = formatStopwatch(elapsedMs),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            onClick = {
                                val id = UUID.randomUUID().toString()
                                val dir = RecordingStorage.getRecordingsDir(context)
                                val wavFile = File(dir, "rec_$id.wav")
                                val txtFile = File(dir, "rec_$id.txt")
                                val (savedTranscript, savedAmps) = recorder.stopAndSave(wavFile, txtFile)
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
                                    transcriptFilePath = txtFile.absolutePath,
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
// PANTALLA 3: REPRODUCCIÓN + ONDAS ANIMADAS + TRANSCRIPCIÓN CON MARCAS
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
                AudioTranscriptSwitch(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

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
                                TimestampedTranscriptView(
                                    confirmedText = recording.transcript,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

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
// COMPONENTES COMPARTIDOS (TRANSCRIPCIÓN CON MARCAS, SWITCH, ONDAS, FILA)
// =========================================================================

    @Composable
    fun TimestampedTranscriptView(
        confirmedText: String,
        partialText: String = "",
        modifier: Modifier = Modifier
    ) {
        val lineRegex = remember { Regex("^\\[(\\d{2}:\\d{2})]\\s*(.*)$") }
        val confirmedLines = remember(confirmedText) {
            confirmedText.lines().filter { it.isNotBlank() }
        }

        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            confirmedLines.forEach { line ->
                val match = lineRegex.matchEntire(line.trim())
                if (match != null) {
                    val timestamp = match.groupValues[1]
                    val content = match.groupValues[2]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = timestamp,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp, end = 10.dp)
                        )
                        Text(
                            text = content,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 17.sp,
                            lineHeight = 26.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = line,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 17.sp,
                        lineHeight = 26.sp
                    )
                }
            }

            if (partialText.isNotBlank()) {
                val match = lineRegex.matchEntire(partialText.trim())
                if (match != null) {
                    val timestamp = match.groupValues[1]
                    val content = match.groupValues[2]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = timestamp,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                            modifier = Modifier.padding(top = 4.dp, end = 10.dp)
                        )
                        Text(
                            text = content,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 17.sp,
                            lineHeight = 26.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = partialText,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 17.sp,
                        lineHeight = 26.sp
                    )
                }
            }
        }
    }

    @Composable
    fun SelectionBottomAction(
        icon: ImageVector,
        label: String,
        enabled: Boolean,
        tint: Color,
        onClick: () -> Unit
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .alpha(if (enabled) 1f else 0.38f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = tint
            )
        }
    }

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
        isSelectionMode: Boolean,
        isSelected: Boolean,
        isDarkTheme: Boolean,
        onRowClick: () -> Unit,
        onPlayClick: () -> Unit,
        onSelectFromMenu: () -> Unit,
        onRenameFromMenu: () -> Unit,
        onDeleteFromMenu: () -> Unit
    ) {
        var showRowMenu by remember { mutableStateOf(false) }

        val rowBackground = if (isSelectionMode && isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        } else {
            Color.Transparent
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBackground)
                .clickable(onClick = onRowClick)
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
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

            Spacer(modifier = Modifier.width(4.dp))

            if (isSelectionMode) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val emptyFill = if (isDarkTheme) Color(0xFF2E3038) else Color(0xFFF0F2F5)
                    val emptyBorder = if (isDarkTheme) Color(0xFF9EA3B0) else Color(0xFF9CA3AF)

                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else emptyFill
                            )
                            .border(
                                width = 2.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else emptyBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else {
                Box {
                    IconButton(
                        onClick = { showRowMenu = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opciones de grabación",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = showRowMenu,
                        onDismissRequest = { showRowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Seleccionar") },
                            leadingIcon = {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                            },
                            onClick = {
                                showRowMenu = false
                                onSelectFromMenu()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Renombrar") },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            },
                            onClick = {
                                showRowMenu = false
                                onRenameFromMenu()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Eliminar",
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
                                showRowMenu = false
                                onDeleteFromMenu()
                            }
                        )
                    }
                }
            }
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

// =========================================================================
// FUNCIONES AUXILIARES: DESCARGAR Y ENVIAR (.wav + .txt)
// =========================================================================

    private fun sanitizeFileName(raw: String, fallback: String): String {
        return raw.trim()
            .replace(Regex("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ _-]"), "_")
            .ifBlank { fallback }
    }

    private fun readTranscriptForExport(rec: RecordingItem): String {
        val savedTxt = File(rec.transcriptFilePath)
        val content = when {
            savedTxt.exists() -> savedTxt.readText(Charsets.UTF_8).trim()
            else -> rec.transcript.trim()
        }
        return content.ifBlank { "Sin transcripción disponible" }
    }

    private fun downloadRecordingsToDevice(context: Context, items: List<RecordingItem>) {
        var savedCount = 0
        try {
            items.forEachIndexed { idx, rec ->
                val baseName = sanitizeFileName(rec.title, "Grabacion_${idx + 1}")
                val audioFile = File(rec.filePath)
                if (audioFile.exists()) {
                    saveBytesToDownloads(
                        context = context,
                        fileName = "$baseName.wav",
                        mimeType = "audio/wav",
                        bytes = audioFile.readBytes()
                    )
                    savedCount++
                }
                val txtContent = readTranscriptForExport(rec)
                saveBytesToDownloads(
                    context = context,
                    fileName = "$baseName.txt",
                    mimeType = "text/plain",
                    bytes = txtContent.toByteArray(Charsets.UTF_8)
                )
            }
            val msg = if (savedCount == 1) {
                "Audio y transcripción (.txt) guardados en Descargas/Grabaciones"
            } else {
                "$savedCount grabaciones y sus .txt guardados en Descargas/Grabaciones"
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al descargar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    @Suppress("ObsoleteSdkInt")
    private fun saveBytesToDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Grabaciones")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Grabaciones"
            ).apply { if (!exists()) mkdirs() }
            File(dir, fileName).writeBytes(bytes)
        }
    }

    private fun shareRecordings(context: Context, items: List<RecordingItem>) {
        try {
            val shareDir = File(context.cacheDir, "shared").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { it.delete() }
            }
            val authority = "${context.packageName}.fileprovider"
            val uris = ArrayList<Uri>()

            items.forEachIndexed { idx, rec ->
                val baseName = sanitizeFileName(rec.title, "Grabacion_${idx + 1}")

                // 1. Adjunta el audio (.wav) :D
                val sourceAudio = File(rec.filePath)
                if (sourceAudio.exists()) {
                    val targetAudio = File(shareDir, "$baseName.wav")
                    sourceAudio.copyTo(targetAudio, overwrite = true)
                    uris.add(FileProvider.getUriForFile(context, authority, targetAudio))
                }

                // 2. Adjunta siempre el archivo de transcripción (.txt) junto con el audio
                val targetText = File(shareDir, "$baseName.txt")
                targetText.writeText(readTranscriptForExport(rec), Charsets.UTF_8)
                uris.add(FileProvider.getUriForFile(context, authority, targetText))
            }

            if (uris.isEmpty()) {
                Toast.makeText(context, "No hay archivos disponibles para enviar", Toast.LENGTH_SHORT).show()
                return
            }

            val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "*/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val clip = ClipData.newRawUri("Grabaciones", uris.first())
                for (i in 1 until uris.size) {
                    clip.addItem(ClipData.Item(uris[i]))
                }
                clipData = clip
            }

            context.startActivity(Intent.createChooser(shareIntent, "Enviar audio y transcripción"))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No se pudo enviar. Revisa FileProvider en AndroidManifest.xml (${e.localizedMessage})",
                Toast.LENGTH_LONG
            ).show()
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
