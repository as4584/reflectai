package com.reflectai.presentation.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reflectai.domain.model.Mood
import com.reflectai.presentation.voice.VoiceNotePlayer
import java.time.format.DateTimeFormatter

/**
 * Journal Screen Composable
 * Main screen for creating and viewing journal entries
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteConfirmation by remember { mutableStateOf<Long?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Journal") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Error display
            state.error?.let { error ->
                ErrorBanner(
                    message = error,
                    onDismiss = { viewModel.clearError() }
                )
            }
            
            // Loading indicator
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Entries list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.entries,
                        key = { it.id }
                    ) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            onDelete = { showDeleteConfirmation = entry.id }
                        )
                    }
                }
            }
        }
        
        // Delete confirmation dialog
        showDeleteConfirmation?.let { entryId ->
            DeleteConfirmationDialog(
                onConfirm = {
                    viewModel.deleteEntry(entryId, userConsent = true)
                    showDeleteConfirmation = null
                },
                onDismiss = {
                    showDeleteConfirmation = null
                }
            )
        }
        
        // Create entry dialog
        if (showCreateDialog) {
            CreateEntryDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { content, mood, tags, voiceNoteUri ->
                    val entry = com.reflectai.domain.model.JournalEntry(
                        content = content,
                        timestamp = java.time.LocalDateTime.now(),
                        mood = mood,
                        tags = tags,
                        voiceNoteUri = voiceNoteUri
                    )
                    viewModel.createEntry(entry)
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    }
}

@Composable
fun JournalEntryCard(
    entry: com.reflectai.domain.model.JournalEntry,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Timestamp
            Text(
                text = entry.timestamp.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Content
            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyLarge
            )
            
            // Mood
            entry.mood?.let { mood ->
                Spacer(modifier = Modifier.height(8.dp))
                MoodChip(mood = mood)
            }
            
            // Tags
            if (entry.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entry.tags.forEach { tag ->
                        AssistChip(
                            onClick = { },
                            label = { Text(tag) }
                        )
                    }
                }
            }
            
            // Voice note playback
            entry.voiceNoteUri?.let { uri ->
                Spacer(modifier = Modifier.height(8.dp))
                VoiceNotePlayer(
                    audioFilePath = uri,
                    onError = { /* Could show error state */ }
                )
            }
            
            // Delete button
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete")
            }
        }
    }
}

@Composable
fun MoodChip(mood: Mood) {
    val (text, color) = when (mood) {
        Mood.GREAT -> "Great" to MaterialTheme.colorScheme.primary
        Mood.GOOD -> "Good" to MaterialTheme.colorScheme.secondary
        Mood.NEUTRAL -> "Neutral" to MaterialTheme.colorScheme.tertiary
        Mood.LOW -> "Low" to MaterialTheme.colorScheme.error
        Mood.DIFFICULT -> "Difficult" to MaterialTheme.colorScheme.error
    }
    
    AssistChip(
        onClick = { },
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.2f)
        )
    )
}

@Composable
fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Entry") },
        text = { Text("Are you sure you want to delete this journal entry? This action cannot be undone.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
