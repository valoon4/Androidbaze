package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.LearningFilter

@Composable
internal fun SearchControls(query: String, onQuery: (String) -> Unit, filter: LearningFilter,
    onFilter: (LearningFilter) -> Unit, placeholder: String, enabled: Boolean = true) {
    var menu by remember { mutableStateOf(false) }
    val field: @Composable (Modifier) -> Unit = { modifier ->
        OutlinedTextField(query, { onQuery(it.take(200)) }, modifier = modifier,
            label = { Text(placeholder) }, singleLine = true, enabled = enabled,
            leadingIcon = { BloomIcon("search") }, shape = MaterialTheme.shapes.small,
            trailingIcon = { if (query.isNotEmpty()) BloomActionIcon("clear", "Suche leeren", enabled, { onQuery("") }) })
    }
    val filterButton: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            OutlinedButton(onClick = { menu = true }, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                BloomIcon("filter"); Spacer(Modifier.width(6.dp)); Text("Filter")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                LearningFilter.entries.forEach { option ->
                    DropdownMenuItem(text = { Text(option.label) }, onClick = { menu = false; onFilter(option) },
                        trailingIcon = { if (option == filter) BloomIcon("check", description = "Ausgewählt") })
                }
            }
        }
    }
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 300.dp || fontScale >= 1.3f) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                field(Modifier.fillMaxWidth()); filterButton(Modifier.fillMaxWidth())
            }
        } else {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                field(Modifier.weight(1f)); filterButton(Modifier.width(108.dp))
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
