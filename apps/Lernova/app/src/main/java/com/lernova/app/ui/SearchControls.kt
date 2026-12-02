package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.LearningFilter

@Composable
internal fun SearchControls(query: String, onQuery: (String) -> Unit, filter: LearningFilter,
    onFilter: (LearningFilter) -> Unit, placeholder: String, enabled: Boolean = true) {
    var menu by remember { mutableStateOf(false) }
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    OutlinedTextField(query, { onQuery(it.take(200)) }, modifier = Modifier.weight(1f),
        label = { Text(placeholder) }, singleLine = true, enabled = enabled,
        leadingIcon = { BloomIcon("search") }, shape = MaterialTheme.shapes.small,
        trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { onQuery("") }, enabled = enabled,modifier=Modifier.semantics { contentDescription = "Suche leeren" }) { BloomIcon("clear") } })
    Box {
        TextButton(onClick = { menu = true }, enabled = enabled) { BloomIcon("filter"); Spacer(Modifier.width(4.dp)); Text("Filter") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            LearningFilter.entries.forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = { menu = false; onFilter(option) })
            }
        }
    }
    }
    if (filter != LearningFilter.ALL) Text("Status: ${filter.label}", style = MaterialTheme.typography.bodySmall)
}
@Composable
internal fun NoSearchResults(onReset: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Keine passenden Lerninhalte gefunden.")
        TextButton(onClick = onReset) { Text("Suche und Filter zurücksetzen") }
    }
}
