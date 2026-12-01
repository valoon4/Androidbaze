package com.lernova.app.data
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.ModuleCatalog
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ModuleCatalogTest {
    @Test fun catalogLifecycle() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, LernovaDatabase::class.java).build()
        try {
            val c = ModuleCatalog(db)
            c.saveModule(null," Psychologie ","lavender","brain")
            c.saveModule(null,"Statistik","mint","chart")
            val a = c.modules.first().first()
            val b = c.modules.first().last()
            c.moveModule(b.id,-1)
            assertEquals(listOf(b.id,a.id), c.modules.first().map { it.id })
            c.saveModule(a.id,"Psycho","rose","book")
            c.saveChapter(a.id,null,"Gedächtnis")
            c.saveChapter(a.id,null,"Aufmerksamkeit")
            val chapters = c.chapters.first()
            val first = chapters.first()
            c.moveChapter(a.id,chapters.last().id,-1)
            assertEquals(first.id,c.chapters.first().last().id)
            c.saveChapter(a.id,first.id,"Erinnerung")
            db.dao().insertSteps(listOf(LearningStepEntity(chapterId=first.id,title="Lesen")))
            c.archive(a.id,true)
            assertTrue(c.modules.first().first { it.id==a.id }.archived)
            assertEquals(2,c.chapters.first().size)
            c.archive(a.id,false)
            c.deleteChapter(a.id,first.id)
            assertTrue(db.dao().readSteps(first.id).isEmpty())
            c.deleteModule(a.id)
            assertTrue(c.chapters.first().isEmpty())
            assertEquals(b.id,c.modules.first().single().id)
        } finally { db.close() }
    }
}
