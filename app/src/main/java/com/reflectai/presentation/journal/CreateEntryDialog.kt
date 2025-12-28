package com.reflectai.presentation.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.reflectai.domain.model.Mood
import com.reflectai.presentation.voice.VoiceRecorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEntryDialog(
    onDismiss: () -> Unit,
    onCreate: (content: String, mood: Mood?, tags: List<String>, voiceNoteUri: String?) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf<Mood?>(null) }
    var tagsInput by remember { mutableStateOf("") }
    var voiceNoteUri by remember { mutableStateOf<String?>(null) }
    var showVoiceRecorder by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "New Journal Entry",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                // Content input
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("What's on your mind?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    minLines = 5,
                    maxLines = 10
                )
                
                // Mood selector
                Text(
                    text = "How are you feeling?",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Mood.values().forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = if (selectedMood == mood) null else mood },
                            label = { Text(mood.name.lowercase().capitalize()) }
                        )
                    }
                }
                
                // Tags input
                OutlinedTextField(
                    value = tagsInput,
                    onValueChange = { tagsInput = it },
                    label = { Text("Tags (comma-separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("work, family, health") }
                )
                
                // Voice note section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Voice Note",
                            style = MaterialTheme.typography.labelMedium
                        )
                        TextButton(
                            onClick = { showVoiceRecorder = !showVoiceRecorder }
                        ) {
                            Text(if (showVoiceRecorder) "Hide Recorder" else "Add Voice Note")
                        }
                    }
                    
                    if (showVoiceRecorder) {
                        VoiceRecorder(
                            onRecordingComplete = { uri ->
                                voiceNoteUri = uri
                                showVoiceRecorder = false
                            }
                        )
                    }
                    
                    if (voiceNoteUri != null) {
                        Text(
                            text = "✓ Voice note attached",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val tags = tagsInput.split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            onCreate(content, selectedMood, tags, voiceNoteUri)
                        },
                        enabled = content.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
