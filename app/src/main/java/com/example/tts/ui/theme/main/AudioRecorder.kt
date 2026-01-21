package com.example.tts.ui.theme.main

import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
fun AudioRecorder(
    onSaveRecording: (fileName: String) -> Unit
) {
    var isRecording by remember { mutableStateOf(false) }
    var recorder: MediaRecorder? = remember { null }
    var currentFilePath by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    fun startRecording() {
        val fileName = "rec_${System.currentTimeMillis()}.3gp"
        val audioFile = File(context.cacheDir, fileName)
        currentFilePath = audioFile.absolutePath

        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFile.absolutePath)
            prepare()
            start()
        }
        isRecording = true
    }

    fun stopRecording() {
        recorder?.run {
            try {
                stop()
                release()
                val filePath = currentFilePath
                if (filePath != null) {
                    val fileName = File(filePath).name
                    onSaveRecording(fileName)
                }
            } catch (e: Exception) {
                println("❌ Recording error: ${e.message}")
                e.printStackTrace()
            }
        }
        recorder = null
        isRecording = false
        currentFilePath = null
    }

    androidx.compose.material3.Button(onClick = {
        if (isRecording) stopRecording() else startRecording()
    }) {
        androidx.compose.material3.Text(
            text = if (isRecording) "Stop Recording" else "Start Recording"
        )
    }
}