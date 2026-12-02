package com.lernova.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.LearningFilter

@Composable
internal fun SearchControls(query: String, onQuery: (String) -> Unit, filter: LearningFilter,
    onFilter: (LearningFilter) -> Unit, placeholder: String, enabled: Boolean = true) {
    var menu by remember { mutableStateOf(false) }
    OutlinedTextField(query, { onQuery(it.take(200)) }, modifier = Modifier.fillMaxWidth(),
        label = { Text(placeholder) }, singleLine = true, enabled = enabled,
        trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { onQuery("") }, enabled = enabled) { Text("Leeren") } })
    Box {
        OutlinedButton(onClick = { menu = true }, enabled = enabled) { Text("Status: ${filter.label} ▾") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            LearningFilter.entries.forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = { menu = false; onFilter(option) })
            }
        }
    }
}
@Composable
internal fun NoSearchResults(onReset: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Keine passenden Lerninhalte gefunden.")
        TextButton(onClick = onReset) { Text("Suche und Filter zurücksetzen") }
    }
}
