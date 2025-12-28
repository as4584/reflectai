package com.reflectai.presentation.voice

import android.Manifest
import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.io.IOException

/**
 * Voice recording composable for journal entries
 * P0 Feature: Voice notes with record + attach + transcript placeholder
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceRecorder(
    onRecordingComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var outputFile by remember { mutableStateOf<String?>(null) }
    
    val audioPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (audioPermission.status.isGranted) {
            Button(
                onClick = {
                    if (isRecording) {
                        // Stop recording
                        try {
                            recorder?.apply {
                                stop()
                                release()
                            }
                            recorder = null
                            outputFile?.let { onRecordingComplete(it) }
                            isRecording = false
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    } else {
                        // Start recording
                        val file = File(context.getExternalFilesDir(null), "voice_${System.currentTimeMillis()}.m4a")
                        outputFile = file.absolutePath
                        
                        recorder = createMediaRecorder(context, file.absolutePath)
                        try {
                            recorder?.prepare()
                            recorder?.start()
                            isRecording = true
                        } catch (e: IOException) {
                            e.printStackTrace()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isRecording) "⏹ Stop Recording" else "🎙 Start Recording")
            }
            
            if (isRecording) {
                Text(
                    text = "Recording...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Button(onClick = { audioPermission.launchPermissionRequest() }) {
                Text("Grant Audio Permission")
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun createMediaRecorder(context: Context, outputPath: String): MediaRecorder {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        MediaRecorder()
    }.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setOutputFile(outputPath)
    }
}
