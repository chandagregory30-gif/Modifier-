package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.data.MusicTrack
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MusicPlayerManager {
    private const val TAG = "MusicPlayerManager"
    
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Unified states
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentTrack = MutableStateFlow<MusicTrack?>(null)
    val currentTrack: StateFlow<MusicTrack?> = _currentTrack

    private val _trackTitle = MutableStateFlow("None")
    val trackTitle: StateFlow<String> = _trackTitle

    private val _progress = MutableStateFlow(0.0f)
    val progress: StateFlow<Float> = _progress

    private val _isSynthMode = MutableStateFlow(true)
    val isSynthMode: StateFlow<Boolean> = _isSynthMode

    init {
        // Collect synth playback states to keep unified states in sync
        scope.launch {
            AudioSynthManager.isPlaying.collect { synthPlaying ->
                if (_isSynthMode.value) {
                    _isPlaying.value = synthPlaying
                }
            }
        }
        scope.launch {
            AudioSynthManager.currentTrackTitle.collect { title ->
                if (_isSynthMode.value) {
                    _trackTitle.value = title
                }
            }
        }
        scope.launch {
            AudioSynthManager.playProgress.collect { progress ->
                if (_isSynthMode.value) {
                    _progress.value = progress
                }
            }
        }
    }

    fun playTrack(context: Context, track: MusicTrack) {
        stop()
        _currentTrack.value = track
        
        if (track.sourcePath.startsWith("synth:")) {
            // Synthesized track mode
            _isSynthMode.value = true
            _trackTitle.value = track.title
            val synthFileName = track.sourcePath.removePrefix("synth:")
            AudioSynthManager.playTrack(synthFileName)
        } else {
            // MediaPlayer mode for imported device tracks
            _isSynthMode.value = false
            _trackTitle.value = track.title
            
            try {
                AudioSynthManager.stop()
                
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(track.sourcePath))
                    prepare()
                    start()
                    _isPlaying.value = true
                    
                    setOnCompletionListener {
                        _isPlaying.value = false
                        _progress.value = 1.0f
                        stopProgressTracker()
                    }
                }
                
                startProgressTracker()
            } catch (e: Exception) {
                Log.e(TAG, "Error playing media track: ${e.message}", e)
                _isPlaying.value = false
                _trackTitle.value = "Error: " + track.title
            }
        }
    }

    fun pause() {
        if (_isSynthMode.value) {
            AudioSynthManager.pause()
        } else {
            try {
                mediaPlayer?.let {
                    if (it.isPlaying) {
                        it.pause()
                        _isPlaying.value = false
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error pausing media player: ${e.message}")
            }
            stopProgressTracker()
        }
    }

    fun resume(context: Context) {
        val current = _currentTrack.value ?: return
        if (_isSynthMode.value) {
            AudioSynthManager.playTrack(current.sourcePath.removePrefix("synth:"))
        } else {
            try {
                mediaPlayer?.let {
                    it.start()
                    _isPlaying.value = true
                    startProgressTracker()
                } ?: run {
                    playTrack(context, current)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error resuming media player: ${e.message}")
                playTrack(context, current)
            }
        }
    }

    fun stop() {
        stopProgressTracker()
        _isPlaying.value = false
        _progress.value = 0.0f
        
        if (_isSynthMode.value) {
            AudioSynthManager.stop()
        } else {
            try {
                mediaPlayer?.let {
                    if (it.isPlaying) {
                        it.stop()
                    }
                    it.release()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error releasing media player: ${e.message}")
            }
            mediaPlayer = null
        }
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive) {
                try {
                    mediaPlayer?.let { mp ->
                        if (mp.isPlaying && mp.duration > 0) {
                            _progress.value = mp.currentPosition.toFloat() / mp.duration.toFloat()
                        }
                    }
                } catch (e: Exception) {
                    // ignore transient media player errors
                }
                delay(200)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
