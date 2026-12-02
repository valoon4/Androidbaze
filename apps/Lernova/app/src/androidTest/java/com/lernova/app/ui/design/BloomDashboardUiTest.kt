package com.lernova.app.ui.design

import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.MainActivity
import com.lernova.app.data.*
import com.lernova.app.domain.*
import com.lernova.app.ui.DashboardScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BloomDashboardUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun actualRootNavigationAndSettings() {
        val prefs = UiPreferences(InstrumentationRegistry.getInstrumentation().targetContext)
        val oldRoute = prefs.readRoute()
        try {
            compose.onNodeWithTag("bloom-tab-overview").performClick().assertIsSelected()
            compose.onNodeWithTag("bloom-tab-modules").performClick().assertIsSelected()
            compose.onNodeWithTag("bloom-tab-templates").performClick().assertIsSelected()
            compose.onNodeWithTag("bloom-tab-overview").performClick().assertIsSelected()
            compose.onNodeWithTag("bloom-settings").performClick()
            compose.onNodeWithText("Erscheinungsbild").assertIsDisplayed()
            compose.onNodeWithText("Fertig").performClick()
            compose.onNodeWithText("Erscheinungsbild").assertDoesNotExist()
        } finally {
            // Navigation preference only; never clear or modify the user's learning database.
            prefs.saveRoute(oldRoute)
        }
    }

    @Test fun realDashboardSearchFilterAndModuleClick() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, LernovaDatabase::class.java).build()
        try {
            val catalog = ModuleCatalog(db)
            val a = ModuleEntity(id = "test-a", name = "Psychologie", iconKey = "brain")
            val b = ModuleEntity(id = "test-b", name = "Statistik", colorKey = "mint")
            val c = ModuleEntity(id = "test-c", name = "Biologie", colorKey = "sage")
            val modules = listOf(a,b,c)
            val chapters = modules.map { ChapterEntity(id = it.id + "-chapter", moduleId = it.id,
                title = if (it.id == a.id) "Gedächtnis" else it.name) }
            val steps = modules.zip(listOf(6 to 4,5 to 3,8 to 5)).flatMap { (module,counts) ->
                List(counts.first) { i -> LearningStepEntity(id = module.id + "-" + i,
                    chapterId = module.id + "-chapter", title = "Schritt " + i, completed = i < counts.second) }
            }
            runBlocking { catalog.replaceFromBackup(BackupData(modules,chapters,steps,emptyList(),emptyList())) }
            var opened: String? = null
            compose.activityRule.scenario.onActivity { activity ->
                activity.setContent {
                    BloomTheme(dark = false) { DashboardScreen(catalog, onOpenModule = { opened = it }, onModules = {}) }
                }
            }
            compose.waitUntil(10000) { compose.onAllNodesWithText("12 von 19 Lernschritten erledigt").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("12 von 19 Lernschritten erledigt").assertExists()
            val list = compose.onNodeWithTag("dashboard-list")
            list.performScrollToNode(hasTestTag("dashboard-search"))
            compose.onNodeWithTag("dashboard-search").performTextInput("Gedächtnis")
            list.performScrollToNode(hasText("1 von 3 Modulen"))
            compose.onNodeWithText("1 von 3 Modulen").assertIsDisplayed()
            list.performScrollToNode(hasTestTag("dashboard-module-test-a"))
            compose.onNodeWithTag("dashboard-module-test-a").assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals("test-a", opened) }
            compose.onNodeWithTag("dashboard-module-test-b").assertDoesNotExist()
            list.performScrollToNode(hasTestTag("dashboard-search"))
            compose.onNodeWithTag("dashboard-clear").performClick()
            list.performScrollToNode(hasTestTag("dashboard-filter"))
            compose.onNodeWithTag("dashboard-filter").performClick()
            compose.onNodeWithTag("dashboard-filter-COMPLETE").performClick()
            list.performScrollToNode(hasText("Keine passenden Lerninhalte gefunden."))
            compose.onNodeWithText("Keine passenden Lerninhalte gefunden.").assertIsDisplayed()
            // Filtering never changes the aggregate hero.
            list.performScrollToNode(hasTestTag("dashboard-hero"))
            compose.onNodeWithText("12 von 19 Lernschritten erledigt").assertExists()
        } finally {
            // Stop observing the in-memory database before closing it.
            compose.activityRule.scenario.onActivity { it.setContent { androidx.compose.material3.Text("Test beendet") } }
            compose.waitForIdle()
            db.close()
        }
    }
}
