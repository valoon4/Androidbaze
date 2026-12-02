package com.lernova.app.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupIntegrityTest {
    private val module=ModuleEntity(id="old",name="Original",archived=true)
    private val chapter=ChapterEntity(id="old-c",moduleId="old",title="Kapitel")
    private val step=LearningStepEntity(id="old-s",chapterId="old-c",title="Erledigt",completed=true)
    private val template=TemplateEntity(id="old-t",title="Vorlage")
    private val templateStep=TemplateStepEntity(id="old-ts",templateId="old-t",title="Schritt")
    private val original=BackupData(listOf(module),listOf(chapter),listOf(step),listOf(template),listOf(templateStep),Appearance.DARK)
    private fun rejected(bytes: ByteArray) {
        val result=runCatching { BackupCodec.decode(bytes) }
        assertTrue("Malformed input accepted",result.isFailure)
    }
    @Test fun malformedFilesRejected() {
        val valid=BackupCodec.encode(original).toString(Charsets.UTF_8)
        rejected(valid.dropLast(1).toByteArray())
        rejected((valid+"{}").toByteArray())
        rejected(valid.replace("\"version\":1","\"version\":2").toByteArray())
        rejected(valid.replace("\"version\":1","\"version\":1,\"version\":1").toByteArray())
        rejected(valid.replace("\"completed\":true","\"completed\":\"true\"").toByteArray())
        rejected(valid.replace("\"defaultTemplateId\":null","\"unknown\":null").toByteArray())
        rejected(byteArrayOf(0xc3.toByte(),0x28))
        rejected(("[".repeat(40)+"0"+"]".repeat(40)).toByteArray())
        rejected(valid.replace("\"moduleId\":\"old\"","\"moduleId\":\"missing\"").toByteArray())
    }
    @Test fun rollbackAfterDeletionAndPartialInsertion() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val db=Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        try {
            val catalog=ModuleCatalog(db)
            catalog.replaceFromBackup(original)
            val snapshot=catalog.backup(Appearance.DARK)
            val incoming=BackupData(listOf(ModuleEntity(id="new",name="Neu")),listOf(ChapterEntity(id="fail",moduleId="new",title="Fehler")),emptyList(),emptyList(),emptyList())
            db.openHelper.writableDatabase.execSQL("CREATE TRIGGER reject_chapter BEFORE INSERT ON chapters WHEN NEW.id = 'fail' BEGIN SELECT RAISE(ABORT, 'forced restore failure'); END")
            val failure=runCatching { catalog.replaceFromBackup(incoming,snapshot) }.exceptionOrNull()
            assertNotNull(failure)
            assertTrue(failure.toString().contains("forced restore failure"))
            assertEquals(snapshot,catalog.backup(Appearance.DARK))
            db.openHelper.writableDatabase.execSQL("DROP TRIGGER reject_chapter")
            catalog.replaceFromBackup(incoming,snapshot)
            assertEquals(incoming.copy(appearance=Appearance.DARK),catalog.backup(Appearance.DARK))
        } finally {db.close()}
    }
    @Test fun changedDataCannotBeOverwrittenWithStaleSafetyCopy() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val db=Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        try {
            val catalog=ModuleCatalog(db)
            catalog.replaceFromBackup(original)
            val previous=catalog.backup(Appearance.DARK)
            catalog.saveModule(null,"Zusätzlich","mint","book")
            val changed=catalog.backup(Appearance.DARK)
            assertTrue(runCatching { catalog.replaceFromBackup(original,previous) }.isFailure)
            assertEquals(changed,catalog.backup(Appearance.DARK))
        } finally {db.close()}
    }
}
