package com.example.tts.ui.theme.main

import android.content.Context
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tts.data.model.AudioMessage
import com.example.tts.data.repository.AudioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val repository = AudioRepository()
    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingFile: String? = null
    private var currentPlayContext: Context? = null

    fun loadMessages(userId: String) {
        viewModelScope.launch {
            try {
                val messages = repository.getAudioMessagesForUser(userId)
                _uiState.update { MainUiState.Success(messages) }
            } catch (e: Exception) {
                _uiState.update { MainUiState.Error(e.message ?: "Unknown error") }
            }
        }
    }

    fun saveRecording(fileName: String, userId: String) {
        viewModelScope.launch {
            try {
                repository.saveAudioMessage(AudioMessage(userId = userId, fileName = fileName))
                if (_uiState.value is MainUiState.Success) {
                    loadMessages(userId)
                }
            } catch (e: Exception) {
                println("❌ ViewModel save error: ${e.message}")
            }
        }
    }

    fun playRecording(context: Context, fileName: String) {
        stopCurrentPlayback()

        try {
            val file = java.io.File(context.cacheDir, fileName)
            if (file.exists()) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    prepare()
                    start()
                    setOnCompletionListener {
                        stopCurrentPlayback()
                    }
                    currentPlayingFile = fileName
                    currentPlayContext = context
                }
            } else {
                println("❌ File not found: $fileName")
            }
        } catch (e: Exception) {
            println("❌ Playback error: ${e.message}")
            e.printStackTrace()
            stopCurrentPlayback()
        }
    }

    fun stopCurrentPlayback() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        currentPlayingFile = null
        currentPlayContext = null
    }

    fun isPlaying(fileName: String) = currentPlayingFile == fileName && mediaPlayer?.isPlaying == true

    fun getCurrentPlayingFile() = currentPlayingFile

    override fun onCleared() {
        stopCurrentPlayback()
        super.onCleared()
    }
}

sealed interface MainUiState {
    object Loading : MainUiState
    data class Success(val messages: List<AudioMessage>) : MainUiState
    data class Error(val message: String) : MainUiState
}