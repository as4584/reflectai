package com.reflectai.presentation.voice

import android.media.MediaPlayer
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.IOException

@Composable
fun VoiceNotePlayer(
    audioFilePath: String,
    modifier: Modifier = Modifier,
    onError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var isPrepared by remember { mutableStateOf(false) }
    var duration by remember { mutableStateOf(0) }
    var currentPosition by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val mediaPlayer = remember {
        MediaPlayer().apply {
            setOnCompletionListener {
                isPlaying = false
                currentPosition = 0
            }
            setOnErrorListener { _, what, extra ->
                errorMessage = "Playback error: $what, $extra"
                onError(errorMessage ?: "Unknown error")
                true
            }
        }
    }
    
    DisposableEffect(audioFilePath) {
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(audioFilePath)
            mediaPlayer.prepare()
            isPrepared = true
            duration = mediaPlayer.duration
        } catch (e: IOException) {
            errorMessage = "Failed to load audio: ${e.message}"
            onError(errorMessage ?: "Unknown error")
        }
        
        onDispose {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.stop()
            }
            mediaPlayer.release()
        }
    }
    
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = mediaPlayer.currentPosition
            kotlinx.coroutines.delay(100)
        }
    }
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (!isPrepared) return@IconButton
                        
                        when {
                            isPlaying -> {
                                mediaPlayer.pause()
                                isPlaying = false
                            }
                            currentPosition > 0 -> {
                                mediaPlayer.start()
                                isPlaying = true
                            }
                            else -> {
                                mediaPlayer.start()
                                isPlaying = true
                            }
                        }
                    },
                    enabled = isPrepared && errorMessage == null
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.PlayArrow else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }
                
                if (isPlaying || currentPosition > 0) {
                    TextButton(
                        onClick = {
                            mediaPlayer.stop()
                            mediaPlayer.prepare()
                            isPlaying = false
                            currentPosition = 0
                        },
                        enabled = isPrepared
                    ) {
                        Text("⏹")
                    }
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = if (duration > 0) currentPosition.toFloat() / duration else 0f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(currentPosition),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = formatDuration(duration),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(millis: Int): String {
    val seconds = millis / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%d:%02d".format(minutes, remainingSeconds)
}
