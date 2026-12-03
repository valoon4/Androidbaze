package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun ScrollingList(addLabel: String? = null, onAdd: (() -> Unit)? = null,
    notice: @Composable () -> Unit = {}, content: LazyListScope.() -> Unit) {
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(Modifier.align(Alignment.TopCenter).widthIn(max = 680.dp).fillMaxSize().padding(horizontal = 16.dp).testTag("learning-list"),
                verticalArrangement = Arrangement.spacedBy(BloomTokens.cardGap.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = if (onAdd != null) 88.dp else 16.dp),
                content = content)
            if (onAdd != null) FloatingActionButton(onClick = onAdd,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).semantics {
                    contentDescription = addLabel ?: "Hinzufügen"
                }) { BloomIcon("add") }
        }
        notice()
    }
}
