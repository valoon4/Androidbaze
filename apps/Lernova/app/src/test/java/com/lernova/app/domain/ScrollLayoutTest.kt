package com.lernova.app.domain

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ScrollLayoutTest {
    private fun source(name: String): String {
        val root = listOf(File("src/main/java/com/lernova/app/ui"), File("app/src/main/java/com/lernova/app/ui")).first { it.isDirectory }
        return File(root,name).readText()
    }
    @Test fun listScreensUseSharedScrollingContainer() {
        listOf("CatalogScreen.kt","LearningStepsScreen.kt","TemplatesScreen.kt").forEach {
            val text = source(it)
            assertTrue(it,text.contains("ScrollingList("))
            assertFalse(it,text.contains("LazyColumn(Modifier.weight(1f)"))
        }
    }
    @Test fun sharedContainerReservesSpaceForAddAction() {
        val text=source("ScrollingList.kt")
        assertTrue(text.contains("88.dp"))
        assertTrue(text.contains("FloatingActionButton"))
        assertTrue(text.contains("imePadding()"))
    }
}
