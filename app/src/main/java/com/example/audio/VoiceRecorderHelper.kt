package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException

class VoiceRecorderHelper(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var recordJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingDurationSec = MutableStateFlow(0)
    val recordingDurationSec: StateFlow<Int> = _recordingDurationSec.asStateFlow()

    private val _currentAmplitude = MutableStateFlow(0.1f)
    val currentAmplitude: StateFlow<Float> = _currentAmplitude.asStateFlow()

    private val _recordedAmplitudes = MutableStateFlow<List<Float>>(emptyList())
    val recordedAmplitudes: StateFlow<List<Float>> = _recordedAmplitudes.asStateFlow()

    fun startRecording(): Boolean {
        if (_isRecording.value) return true

        try {
            val audioDir = File(context.cacheDir, "voice_notes")
            if (!audioDir.exists()) audioDir.mkdirs()

            val outputFile = File(audioDir, "rec_${System.currentTimeMillis()}.m4a")
            currentOutputFile = outputFile

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            _isRecording.value = true
            _recordingDurationSec.value = 0
            _recordedAmplitudes.value = emptyList()

            // Timer and amplitude monitor
            recordJob?.cancel()
            recordJob = scope.launch {
                val list = mutableListOf<Float>()
                while (isActive && _isRecording.value) {
                    delay(200)
                    _recordingDurationSec.value = _recordingDurationSec.value + (if (list.size % 5 == 0) 1 else 0)

                    val maxAmp = try {
                        mediaRecorder?.maxAmplitude ?: 0
                    } catch (e: Exception) {
                        0
                    }
                    val normalized = ((maxAmp.toFloat() / 32767f).coerceIn(0.1f, 1f))
                    _currentAmplitude.value = normalized
                    list.add(normalized)
                    _recordedAmplitudes.value = list.takeLast(30)
                }
            }
            return true
        } catch (e: IOException) {
            Log.e("VoiceRecorderHelper", "Failed to start MediaRecorder", e)
            cleanup()
            return false
        } catch (e: SecurityException) {
            Log.e("VoiceRecorderHelper", "Audio record permission missing", e)
            cleanup()
            return false
        } catch (e: Exception) {
            Log.e("VoiceRecorderHelper", "Unexpected recording error", e)
            cleanup()
            return false
        }
    }

    fun stopRecording(): RecordedAudioResult? {
        if (!_isRecording.value) return null
        recordJob?.cancel()
        _isRecording.value = false

        val duration = _recordingDurationSec.value
        val file = currentOutputFile
        val waveforms = _recordedAmplitudes.value

        try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (e: Exception) {
            Log.e("VoiceRecorderHelper", "Error stopping MediaRecorder", e)
        } finally {
            mediaRecorder = null
        }

        return if (file != null && file.exists() && duration > 0) {
            RecordedAudioResult(file.absolutePath, duration, waveforms)
        } else {
            file?.delete()
            null
        }
    }

    fun cancelRecording() {
        recordJob?.cancel()
        _isRecording.value = false
        try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (e: Exception) {
            // ignore on cancel
        } finally {
            mediaRecorder = null
        }
        currentOutputFile?.delete()
        currentOutputFile = null
        _recordingDurationSec.value = 0
        _recordedAmplitudes.value = emptyList()
    }

    private fun cleanup() {
        _isRecording.value = false
        recordJob?.cancel()
        try {
            mediaRecorder?.release()
        } catch (e: Exception) {
            // ignore
        }
        mediaRecorder = null
    }

    data class RecordedAudioResult(
        val filePath: String,
        val durationSec: Int,
        val waveform: List<Float>
    )
}
