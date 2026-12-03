package com.lernova.app.ui.design

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.MainActivity
import com.lernova.app.data.*
import com.lernova.app.domain.*
import com.lernova.app.ui.BackupDialog
import com.lernova.app.ui.TemplatesScreen
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.UUID
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BloomDialogsUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun stopContent() {
        compose.activityRule.scenario.onActivity { it.setContent { Text("Test beendet") } }
        compose.waitForIdle()
    }

    @Test fun appearanceChoicesAndBackupEntryInBothThemes() {
        val appearance = mutableStateOf(Appearance.SYSTEM)
        val show = mutableStateOf(true)
        var backupOpened = false
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                BloomTheme(appearance.value.dark(false)) {
                    if (show.value) BloomSettingsDialog(appearance.value, { appearance.value=it },
                        onBackup={backupOpened=true;show.value=false}, onClose={show.value=false})
                }
            }
        }
        compose.onNodeWithTag("appearance-SYSTEM").assertIsSelected()
        for (value in listOf(Appearance.DARK, Appearance.LIGHT, Appearance.SYSTEM)) {
            compose.onNodeWithTag("appearance-" + value.name).performScrollTo().performClick().assertIsSelected()
            compose.runOnIdle { assertEquals(value,appearance.value) }
        }
        compose.onNodeWithTag("settings-backup").performScrollTo().performClick()
        compose.runOnIdle { assertTrue(backupOpened) }
        compose.onNodeWithText("Erscheinungsbild").assertDoesNotExist()
    }

    @Test fun realTemplateEditorDraftReopenSaveDefaultAndCancelDelete() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val db=Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        val pref=DefaultTemplatePreference(context)
        val oldDefault=pref.id.value
        val id="ui-template-" + UUID.randomUUID().toString()
        val draftKey=DraftKeys.editor("template",null,id)
        try {
            val catalog=ModuleCatalog(db,pref)
            runBlocking { catalog.replaceFromBackup(BackupData(emptyList(),emptyList(),emptyList(),
                listOf(TemplateEntity(id=id,title="Vorlage Test")),
                listOf(TemplateStepEntity(templateId=id,title="Lesen")))) }
            compose.activityRule.scenario.onActivity { activity ->
                activity.setContent { BloomTheme(false) { TemplatesScreen(catalog,onBack={}) } }
            }
            val list=compose.onNodeWithTag("learning-list")
            fun edit() {
                list.performScrollToNode(hasTestTag("template-edit-"+id))
                compose.onNodeWithTag("template-edit-"+id).performClick()
            }
            edit()
            compose.onNodeWithTag("template-name").performTextReplacement("Entwurf Test")
            compose.onNodeWithTag("template-steps").performTextReplacement("Lesen\nWiederholen")
            compose.onNodeWithTag("draft-later").performScrollTo().performClick()
            assertEquals("Vorlage Test",runBlocking { db.dao().findTemplate(id)?.title })
            assertEquals(1,runBlocking { db.dao().readTemplateSteps(id).size })
            edit()
            compose.onNodeWithTag("template-name").assertTextContains("Entwurf Test")
            compose.onNodeWithTag("template-steps").assertTextContains("Lesen\nWiederholen")
            compose.onNodeWithText("Speichern").performClick()
            compose.waitUntil(10000) { runBlocking { db.dao().findTemplate(id)?.title == "Entwurf Test" } }
            assertEquals(listOf("Lesen","Wiederholen"),runBlocking { db.dao().readTemplateSteps(id).map { it.title } })
            compose.waitUntil(10000) { compose.onAllNodesWithText("Vorlage bearbeiten").fetchSemanticsNodes().isEmpty() }
            assertNull(DraftStore(context).read(draftKey,"12:Vorlage TestLesen"))
            list.performScrollToNode(hasTestTag("template-default-"+id))
            compose.onNodeWithTag("template-default-"+id).performClick()
            compose.waitUntil(10000) { pref.id.value==id }
            list.performScrollToNode(hasText("Standardvorlage"))
            compose.onNodeWithText("Standardvorlage").assertIsDisplayed()
            list.performScrollToNode(hasTestTag("template-delete-"+id))
            compose.onNodeWithTag("template-delete-"+id).performClick()
            compose.onNodeWithText("Vorlage löschen?").assertIsDisplayed()
            compose.onNodeWithText("Abbrechen").performClick()
            assertNotNull(runBlocking { db.dao().findTemplate(id) })
        } finally {
            stopContent()
            pref.set(oldDefault)
            DraftStore(context).clear(draftKey)
            db.close()
        }
    }

    /** Dispatch a real ActivityResult through the production launchers, without opening a device file picker. */
    private class TestDocuments : ActivityResultRegistryOwner {
        var next: Uri? = null
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I,O> onLaunch(requestCode: Int, contract: ActivityResultContract<I,O>, input: I,
                options: ActivityOptionsCompat?) {
                val uri=next
                Handler(Looper.getMainLooper()).post {
                    dispatchResult(requestCode, if (uri==null) Activity.RESULT_CANCELED else Activity.RESULT_OK,
                        Intent().apply { data=uri })
                }
            }
        }
    }

    @Test fun realBackupDialogCorruptionSafetyExportAndCancelKeepData() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val db=Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        val directory=File(context.cacheDir,"bloom-backup-" + UUID.randomUUID()).apply { mkdirs() }
        val invalid=File(directory,"invalid.json").apply { writeText("{broken") }
        val incoming=File(directory,"incoming.json")
        val safety=File(directory,"safety.json")
        val documents=TestDocuments()
        try {
            val catalog=ModuleCatalog(db)
            val preferences=UiPreferences(context)
            val existing=BackupData(listOf(ModuleEntity(id="original",name="Original")),emptyList(),emptyList(),emptyList(),emptyList(),
                appearance=preferences.appearance.value)
            val imported=BackupData(listOf(ModuleEntity(id="incoming",name="Import")),emptyList(),emptyList(),emptyList(),emptyList())
            incoming.writeBytes(BackupCodec.encode(imported))
            runBlocking { catalog.replaceFromBackup(existing) }
            val before=runBlocking { catalog.backup(preferences.appearance.value) }
            var restored=false
            compose.activityRule.scenario.onActivity { activity ->
                activity.setContent {
                    CompositionLocalProvider(LocalActivityResultRegistryOwner provides documents) {
                        BloomTheme(false) { BackupDialog(catalog,preferences,onClose={},onRestored={restored=true}) }
                    }
                }
            }
            fun choose(tag:String,file:File) {
                compose.runOnIdle { documents.next=Uri.fromFile(file) }
                compose.onNodeWithTag(tag).performScrollTo().performClick()
            }
            fun awaitText(value:String) {
                compose.waitUntil(10000) { compose.onAllNodesWithText(value,substring=true).fetchSemanticsNodes().isNotEmpty() }
            }
            choose("backup-import",invalid)
            awaitText("Ungültige, beschädigte oder nicht unterstützte Sicherung.")
            assertEquals(before,runBlocking { catalog.backup(preferences.appearance.value) })
            choose("backup-import",incoming)
            awaitText("Wiederherstellung bestätigen")
            compose.onNodeWithTag("backup-confirm").assertIsNotEnabled()
            choose("backup-safety-export",incoming)
            awaitText("Export fehlgeschlagen.")
            compose.onNodeWithTag("backup-confirm").assertIsNotEnabled()
            assertEquals(imported,BackupCodec.decode(incoming.readBytes()))
            choose("backup-safety-export",safety)
            compose.waitUntil(10000) { compose.onAllNodes(hasTestTag("backup-confirm") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(before,BackupCodec.decode(safety.readBytes()))
            compose.onNodeWithText("Abbrechen").performClick()
            compose.onNodeWithText("Datensicherung").assertIsDisplayed()
            compose.runOnIdle { assertFalse(restored) }
            assertEquals(before,runBlocking { catalog.backup(preferences.appearance.value) })
        } finally {
            stopContent()
            directory.deleteRecursively()
            db.close()
        }
    }

    @Test fun restoreConfirmationRejectsBusyAndUnverifiedInBothThemes() {
        val verified=mutableStateOf(false)
        val busy=mutableStateOf(false)
        val dark=mutableStateOf(false)
        var calls=0
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                BloomTheme(dark.value) { BloomDialog("error",{},title={Text("Wiederherstellung bestätigen")},
                    text={Text("Test der Freigabebedingung")},confirmButton={
                        BloomBackupConfirm(true,busy.value,verified.value,{calls++})
                    }) }
            }
        }
        for (isDark in listOf(false,true)) {
            compose.runOnIdle { dark.value=isDark;verified.value=false;busy.value=false }
            compose.onNodeWithTag("backup-confirm").assertIsNotEnabled()
            compose.runOnIdle { verified.value=true;busy.value=true }
            compose.onNodeWithTag("backup-confirm").assertIsNotEnabled()
            compose.runOnIdle { busy.value=false }
            compose.onNodeWithTag("backup-confirm").assertIsEnabled().performClick()
        }
        compose.runOnIdle { assertEquals(2,calls) }
    }
}
