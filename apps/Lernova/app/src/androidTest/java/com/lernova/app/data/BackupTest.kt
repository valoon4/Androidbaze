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
class BackupTest {
    @Test fun roundTripAndInvalidImport() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val db=Room.inMemoryDatabaseBuilder(context,LernovaDatabase::class.java).build()
        try {
            val catalog=ModuleCatalog(db)
            val m=ModuleEntity(id="m",name="Psychologie",archived=true)
            val c=ChapterEntity(id="c",moduleId="m",title="Gedächtnis")
            val s=LearningStepEntity(id="s",chapterId="c",title="Text\nmit Umlaut ä",completed=true)
            val t=TemplateEntity(id="t",title="Vorlage")
            val ts=TemplateStepEntity(id="ts",templateId="t",title="Lesen")
            val data=BackupData(listOf(m),listOf(c),listOf(s),listOf(t),listOf(ts),Appearance.DARK)
            assertEquals(data,BackupCodec.decode(BackupCodec.encode(data)))
            catalog.saveModule(null,"Alt","mint","book")
            catalog.replaceFromBackup(data)
            assertEquals(data,catalog.backup(Appearance.DARK))
            try {catalog.replaceFromBackup(data.copy(chapters=emptyList()));fail("invalid import accepted")} catch(_:IllegalArgumentException){}
            assertEquals(data,catalog.backup(Appearance.DARK))
            try {BackupCodec.decode("{}".toByteArray());fail("invalid JSON accepted")} catch(_:Exception){}
            assertEquals(data,catalog.backup(Appearance.DARK))
        } finally {db.close()}
    }
}
