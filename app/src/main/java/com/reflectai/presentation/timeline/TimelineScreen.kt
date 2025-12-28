package com.reflectai.presentation.timeline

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
import com.reflectai.domain.model.TimelineItem
import java.time.format.DateTimeFormatter

/**
 * Timeline Screen Composable
 * Chronological view of all journals and reflections
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    viewModel: TimelineViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Timeline") }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filter chips
            FilterRow(
                selectedMood = state.selectedMoodFilter,
                onMoodSelect = { viewModel.filterByMood(it) },
                onClearFilter = { viewModel.clearFilter() }
            )
            
            // Loading indicator
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Timeline items
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.items,
                        key = { item: TimelineItem ->
                            when (item) {
                                is TimelineItem.JournalItem -> "journal_${item.entry.id}"
                                is TimelineItem.ReflectionItem -> "reflection_${item.reflection.id}"
                                else -> "unknown"
                            }
                        }
                    ) { item: TimelineItem ->
                        TimelineItemCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterRow(
    selectedMood: Mood?,
    onMoodSelect: (Mood) -> Unit,
    onClearFilter: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectedMood != null) {
            FilterChip(
                selected = false,
                onClick = onClearFilter,
                label = { Text("Clear") }
            )
        }
        
        Mood.entries.forEach { mood ->
            FilterChip(
                selected = selectedMood == mood,
                onClick = { onMoodSelect(mood) },
                label = { Text(mood.name) }
            )
        }
    }
}

@Composable
fun TimelineItemCard(item: TimelineItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = when (item) {
            is TimelineItem.JournalItem -> CardDefaults.cardColors()
            is TimelineItem.ReflectionItem -> CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            when (item) {
                is TimelineItem.JournalItem -> JournalItemContent(item.entry)
                is TimelineItem.ReflectionItem -> ReflectionItemContent(item.reflection)
            }
        }
    }
}

@Composable
fun JournalItemContent(entry: com.reflectai.domain.model.JournalEntry) {
    // Type indicator
    Text(
        text = "JOURNAL",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary
    )
    
    Spacer(modifier = Modifier.height(4.dp))
    
    // Timestamp
    Text(
        text = entry.timestamp.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    // Content preview
    Text(
        text = entry.content.take(150) + if (entry.content.length > 150) "..." else "",
        style = MaterialTheme.typography.bodyMedium
    )
    
    // Mood
    entry.mood?.let { mood ->
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Mood: ${mood.name}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun ReflectionItemContent(reflection: com.reflectai.domain.model.Reflection) {
    // Type indicator
    Text(
        text = reflection.type.name.replace("_", " "),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary
    )
    
    Spacer(modifier = Modifier.height(4.dp))
    
    // Timestamp
    Text(
        text = reflection.generatedAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    // Content
    Text(
        text = reflection.content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer
    )
}
