package com.lernova.app.ui.design

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.MainActivity
import com.lernova.app.data.*
import com.lernova.app.domain.*
import com.lernova.app.ui.CatalogScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BloomLearningUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun pickerSelectsAllColorsAndSymbolsInBothThemes() {
        val color = mutableStateOf("lavender")
        val icon = mutableStateOf("book")
        val dark = mutableStateOf(false)
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                BloomTheme(dark.value) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        BloomModulePicker(color.value,icon.value,"Testmodul",true,{color.value=it},{icon.value=it})
                    }
                }
            }
        }
        for (isDark in listOf(false,true)) {
            compose.runOnIdle { dark.value=isDark }
            for (key in CatalogRules.colors) {
                compose.onNodeWithTag("bloom-color-" + key).performScrollTo().performClick().assertIsSelected()
                compose.runOnIdle { assertEquals(key,color.value) }
            }
            for (key in CatalogRules.icons) {
                compose.onNodeWithTag("bloom-icon-" + key).performScrollTo().performClick().assertIsSelected()
                compose.runOnIdle { assertEquals(key,icon.value) }
            }
        }
    }

    @Test fun moduleChapterStepNavigationAndUndoAndArchivedReadOnly() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        try {
            val catalog=ModuleCatalog(db)
            val m=ModuleEntity(id="learning-module-test",name="Psychologie",colorKey="mint",iconKey="brain")
            val c=ChapterEntity(id="learning-chapter-test",moduleId=m.id,title="Gedächtnis")
            val s=LearningStepEntity(id="learning-step-test",chapterId=c.id,title="Grundlagen lesen")
            runBlocking { catalog.replaceFromBackup(BackupData(listOf(m),listOf(c),listOf(s),emptyList(),emptyList())) }
            compose.activityRule.scenario.onActivity { activity ->
                activity.setContent { BloomTheme(false) { CatalogScreen(catalog) } }
            }
            compose.waitUntil(10000) { compose.onAllNodesWithTag("module-open-"+m.id).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("learning-list").performScrollToNode(hasTestTag("module-open-"+m.id))
            compose.onNodeWithTag("module-open-"+m.id).performClick()
            compose.onNodeWithTag("learning-list").performScrollToNode(hasTestTag("chapter-open-"+c.id))
            compose.onNodeWithTag("chapter-open-"+c.id).performClick()
            compose.onNodeWithTag("learning-list").performScrollToNode(hasTestTag("step-toggle-"+s.id))
            compose.onNodeWithTag("step-toggle-"+s.id).assertIsOff().performClick()
            compose.waitUntil(10000) { runBlocking { db.dao().findStep(s.id)?.completed == true } }
            compose.onNodeWithTag("step-toggle-"+s.id).assertIsOn()
            compose.onNodeWithText("Rückgängig").performClick()
            compose.waitUntil(10000) { runBlocking { db.dao().findStep(s.id)?.completed == false } }
            compose.onNodeWithTag("step-toggle-"+s.id).assertIsOff()
            runBlocking { catalog.archive(m.id,true) }
            compose.onNodeWithTag("learning-list").performScrollToNode(hasText("Archiviertes Modul · Lernschritte sind schreibgeschützt."))
            compose.onNodeWithText("Archiviertes Modul · Lernschritte sind schreibgeschützt.").assertIsDisplayed()
            compose.onNodeWithTag("learning-list").performScrollToNode(hasTestTag("step-toggle-"+s.id))
            compose.onNodeWithTag("step-toggle-"+s.id).assertIsNotEnabled()
            compose.onNodeWithTag("step-edit-"+s.id).assertDoesNotExist()
        } finally {
            compose.activityRule.scenario.onActivity { it.setContent { Text("Test beendet") } }
            compose.waitForIdle()
            db.close()
        }
    }
}
