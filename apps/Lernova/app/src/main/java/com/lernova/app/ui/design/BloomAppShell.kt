package com.lernova.app.ui.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lernova.app.R

internal data class BloomTab(val key: String, val label: String, val icon: String)
internal val bloomTabs = listOf(
    BloomTab("overview", "Übersicht", "overview"),
    BloomTab("modules", "Module", "modules"),
    BloomTab("templates", "Vorlagen", "templates")
)

@Composable
internal fun BloomTopBar(onSettings: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        Row(
            Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = BloomTokens.screenInset.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.bloom_brand_mark), contentDescription = null, modifier = Modifier.size(44.dp))
            Text("Lernova", style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground, modifier = Modifier.weight(1f).padding(start = 4.dp))
            IconButton(onClick = onSettings, modifier = Modifier.size(BloomTokens.touchTarget.dp).testTag("bloom-settings")) {
                BloomIcon("settings", description = "Einstellungen", tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun BloomBottomBar(selectedTab: String, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, tonalElevation = 0.dp) {
        Column {
            HorizontalDivider(color = colors.outlineVariant)
            Row(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .selectableGroup().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                bloomTabs.forEach { tab ->
                    val selected = tab.key == selectedTab
                    val tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
                    Column(
                        Modifier.weight(1f).heightIn(min = 64.dp)
                            .testTag("bloom-tab-" + tab.key)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab.key) })
                            .padding(horizontal = 2.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            Modifier.widthIn(min = 56.dp).heightIn(min = 32.dp)
                                .clip(RoundedCornerShape(BloomTokens.navRadius.dp))
                                .background(if (selected) colors.primaryContainer else colors.surface)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BloomIcon(tab.icon, tint = tint)
                        }
                        Text(tab.label, textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) colors.primary else colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
