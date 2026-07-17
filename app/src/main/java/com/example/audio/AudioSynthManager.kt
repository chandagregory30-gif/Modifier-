package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.sin

enum class WaveformType {
    SINE, SQUARE, TRIANGLE, SAWTOOTH
}

data class SynthNote(
    val frequency: Double,
    val durationMs: Int,
    val name: String
)

object AudioSynthManager {
    private const val TAG = "AudioSynthManager"
    private const val SAMPLE_RATE = 22050

    // Sound states
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentNoteName = MutableStateFlow("Silence")
    val currentNoteName: StateFlow<String> = _currentNoteName

    private val _currentFrequency = MutableStateFlow(0.0)
    val currentFrequency: StateFlow<Double> = _currentFrequency

    private val _activeWaveform = MutableStateFlow(WaveformType.SINE)
    val activeWaveform: StateFlow<WaveformType> = _activeWaveform

    private val _tempoMultiplier = MutableStateFlow(1.0f) // 0.5x to 2.0x
    val tempoMultiplier: StateFlow<Float> = _tempoMultiplier

    private val _currentTrackTitle = MutableStateFlow("None")
    val currentTrackTitle: StateFlow<String> = _currentTrackTitle

    private val _playProgress = MutableStateFlow(0.0f) // 0.0 to 1.0
    val playProgress: StateFlow<Float> = _playProgress

    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    // Notes mapping (frequencies in Hz)
    private val C4 = 261.63
    private val D4 = 293.66
    private val E4 = 329.63
    private val F4 = 349.23
    private val G4 = 392.00
    private val A4 = 440.00
    private val B4 = 493.88
    private val C5 = 523.25
    private val D5 = 587.33
    private val E5 = 659.25
    private val FS4 = 369.99
    private val FS5 = 739.99
    private val G5 = 783.99
    private val A5 = 880.00
    private val B5 = 987.77
    private val REST = 0.0

    // Curated Songs / Sequences
    private val bachMinuet = listOf(
        SynthNote(D5, 400, "D5"), SynthNote(G4, 200, "G4"), SynthNote(A4, 200, "A4"), SynthNote(B4, 200, "B4"), SynthNote(C5, 200, "C5"),
        SynthNote(D5, 400, "D5"), SynthNote(G4, 400, "G4"), SynthNote(G4, 400, "G4"),
        SynthNote(E5, 400, "E5"), SynthNote(C5, 200, "C5"), SynthNote(D5, 200, "D5"), SynthNote(E5, 200, "E5"), SynthNote(FS5, 200, "F#5"),
        SynthNote(G5, 400, "G5"), SynthNote(G4, 400, "G4"), SynthNote(G4, 400, "G4"),
        SynthNote(C5, 400, "C5"), SynthNote(D5, 200, "D5"), SynthNote(C5, 200, "C5"), SynthNote(B4, 200, "B4"), SynthNote(A4, 200, "A4"),
        SynthNote(B4, 400, "B4"), SynthNote(C5, 200, "C5"), SynthNote(B4, 200, "B4"), SynthNote(A4, 200, "A4"), SynthNote(G4, 200, "G4"),
        SynthNote(FS4, 400, "F#4"), SynthNote(G4, 200, "G4"), SynthNote(A4, 200, "A4"), SynthNote(B4, 200, "B4"), SynthNote(A4, 200, "A4"),
        SynthNote(A4, 800, "A4")
    )

    private val kalindulaGroove = listOf(
        SynthNote(G4 / 2, 300, "G3"), SynthNote(REST, 100, "R"),
        SynthNote(G4 / 2, 200, "G3"), SynthNote(D4 / 2, 200, "D3"),
        SynthNote(C4 / 2, 300, "C3"), SynthNote(REST, 100, "R"),
        SynthNote(C4 / 2, 200, "C3"), SynthNote(E4 / 2, 200, "E3"),
        SynthNote(D4 / 2, 300, "D3"), SynthNote(REST, 100, "R"),
        SynthNote(D4 / 2, 200, "D3"), SynthNote(FS4 / 2, 200, "F#3"),
        SynthNote(G4 / 2, 400, "G3"), SynthNote(G4 / 2, 400, "G3")
    )

    private val scaleDemo = listOf(
        SynthNote(C4, 400, "C4"), SynthNote(D4, 400, "D4"),
        SynthNote(E4, 400, "E4"), SynthNote(F4, 400, "F4"),
        SynthNote(G4, 400, "G4"), SynthNote(A4, 400, "A4"),
        SynthNote(B4, 400, "B4"), SynthNote(C5, 400, "C5"),
        SynthNote(B4, 300, "B4"), SynthNote(A4, 300, "A4"),
        SynthNote(G4, 300, "G4"), SynthNote(F4, 300, "F4"),
        SynthNote(E4, 300, "E4"), SynthNote(D4, 300, "D4"),
        SynthNote(C4, 600, "C4")
    )

    private val zamrockPsychedelic = listOf(
        SynthNote(A4 / 2, 250, "A3"), SynthNote(C4, 250, "C4"),
        SynthNote(D4, 250, "D4"), SynthNote(D4 * 1.5, 125, "G4"),
        SynthNote(D4, 125, "D4"), SynthNote(C4, 250, "C4"),
        SynthNote(A4 / 2, 500, "A3"),
        SynthNote(REST, 250, "R"),
        SynthNote(G4 / 2, 250, "G3"), SynthNote(A4 / 2, 500, "A3")
    )

    private val studyArpeggio = listOf(
        SynthNote(C4, 300, "C4"), SynthNote(E4, 300, "E4"), SynthNote(G4, 300, "G4"), SynthNote(C5, 300, "C5"),
        SynthNote(E5, 300, "E5"), SynthNote(C5, 300, "C5"), SynthNote(G4, 300, "G4"), SynthNote(E4, 300, "E4"),
        SynthNote(A4 / 2, 300, "A3"), SynthNote(C4, 300, "C4"), SynthNote(E4, 300, "E4"), SynthNote(A4, 300, "A4"),
        SynthNote(C5, 300, "C5"), SynthNote(A4, 300, "A4"), SynthNote(E4, 300, "E4"), SynthNote(C4, 300, "C4")
    )

    fun setWaveform(type: WaveformType) {
        _activeWaveform.value = type
    }

    fun setTempo(multiplier: Float) {
        _tempoMultiplier.value = multiplier.coerceIn(0.5f, 2.0f)
    }

    fun playTrack(fileName: String) {
        stop()
        val (songList, title) = when (fileName) {
            "bach_minuet" -> Pair(bachMinuet, "J.S. Bach - Minuet in G")
            "kalindula_beat" -> Pair(kalindulaGroove, "Traditional Kalindula Bass-line")
            "classical_scale" -> Pair(scaleDemo, "C Major Pitch & Interval Scale")
            "zamrock_groove" -> Pair(zamrockPsychedelic, "1970s Zamrock Psychedelic Loop")
            else -> Pair(studyArpeggio, "Ambient Study Harmonics")
        }

        _currentTrackTitle.value = title
        _isPlaying.value = true

        synthJob = scope.launch {
            try {
                // Initialize AudioTrack for real-time PCM synthesis
                val minBufferSize = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack?.play()

                var songIndex = 0
                while (_isPlaying.value) {
                    val note = songList[songIndex % songList.size]
                    _currentNoteName.value = note.name
                    _currentFrequency.value = note.frequency

                    val durationMs = (note.durationMs / _tempoMultiplier.value).toInt()
                    val totalSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()

                    if (note.frequency == REST) {
                        // Play silence
                        val silenceBuffer = ShortArray(totalSamples)
                        audioTrack?.write(silenceBuffer, 0, totalSamples)
                        delay(durationMs.toLong())
                    } else {
                        // Synthesize wave
                        val waveBuffer = ShortArray(totalSamples)
                        val freq = note.frequency
                        val waveType = _activeWaveform.value

                        for (i in 0 until totalSamples) {
                            val time = i.toDouble() / SAMPLE_RATE
                            val cyclePosition = (time * freq) % 1.0 // 0.0 to 1.0

                            val amplitude = when (waveType) {
                                WaveformType.SINE -> {
                                    sin(2.0 * Math.PI * freq * time)
                                }
                                WaveformType.SQUARE -> {
                                    if (cyclePosition < 0.5) 0.6 else -0.6
                                }
                                WaveformType.TRIANGLE -> {
                                    if (cyclePosition < 0.5) {
                                        -1.0 + 4.0 * cyclePosition
                                    } else {
                                        3.0 - 4.0 * cyclePosition
                                    } * 0.7
                                }
                                WaveformType.SAWTOOTH -> {
                                    (-1.0 + 2.0 * cyclePosition) * 0.5
                                }
                            }
                            // Convert to 16-bit PCM short value
                            waveBuffer[i] = (amplitude * Short.MAX_VALUE).toInt().toShort()
                        }

                        // Write to buffer and play
                        audioTrack?.write(waveBuffer, 0, totalSamples)

                        // Progress simulation within note duration
                        val steps = 10
                        val stepDelay = durationMs / steps
                        for (j in 0 until steps) {
                            if (!_isPlaying.value) break
                            val overallProgress = (songIndex % songList.size + (j.toFloat() / steps)) / songList.size.toFloat()
                            _playProgress.value = overallProgress
                            delay(stepDelay.toLong())
                        }
                    }

                    songIndex++
                    if (songIndex >= songList.size) {
                        songIndex = 0 // loop
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Synthesis interrupted: ${e.message}")
            } finally {
                cleanUp()
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        synthJob?.cancel()
        audioTrack?.pause()
        _currentNoteName.value = "Paused"
    }

    fun stop() {
        _isPlaying.value = false
        _playProgress.value = 0.0f
        _currentNoteName.value = "Stopped"
        _currentFrequency.value = 0.0
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // ignore
        }
        audioTrack = null
    }

    private fun cleanUp() {
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // ignore
        }
        audioTrack = null
    }
}
