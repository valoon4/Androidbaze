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
class LearningStepsTest {
    @Test fun checklistLifecycle() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, LernovaDatabase::class.java).build()
        try {
            val c = ModuleCatalog(db)
            c.saveModule(null,"Lernen","lavender","book")
            val m = c.modules.first().single()
            c.saveChapter(m.id,null,"Thema")
            c.saveChapter(m.id,null,"Anderes Thema")
            val chapters = c.chapters.first()
            val a = chapters.first().id
            val b = chapters.last().id
            c.saveStep(a,null," Lesen ")
            c.saveStep(a,null,"Podcast")
            c.saveStep(b,null,"Karteikarten")
            val s = db.dao().readSteps(a).first()
            val t = db.dao().readSteps(a).last()
            assertEquals("Lesen", s.title)
            assertFalse(s.completed)
            c.completeStep(a,s.id,true)
            c.saveStep(a,s.id,"Lesen und markieren")
            assertTrue(db.dao().findStep(s.id)!!.completed)
            c.moveStep(a,t.id,-1)
            assertEquals(listOf(t.id,s.id),db.dao().readSteps(a).map { it.id })
            c.completeStep(a,s.id,false)
            assertFalse(db.dao().findStep(s.id)!!.completed)
            try { c.deleteStep(b,s.id); fail("Cross-chapter deletion") } catch (_: IllegalStateException) {}
            c.archive(m.id,true)
            try { c.completeStep(a,s.id,true); fail("Archived write") } catch (_: IllegalStateException) {}
            try { c.saveStep(a,null,"Blocked"); fail("Archived insert") } catch (_: IllegalStateException) {}
            assertFalse(db.dao().findStep(s.id)!!.completed)
            c.archive(m.id,false)
            c.deleteStep(a,s.id)
            assertEquals(listOf(t.id),db.dao().readSteps(a).map { it.id })
            assertEquals(1,db.dao().readSteps(b).size)
            c.deleteChapter(m.id,a)
            assertTrue(db.dao().readSteps(a).isEmpty())
        } finally { db.close() }
    }
}
