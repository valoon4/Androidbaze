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
class CopyUndoTest {
    @Test fun copiesAndUndo() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,LernovaDatabase::class.java).build()
        try {
            val c=ModuleCatalog(db)
            c.saveModule(null,"M","lavender","book")
            val m=c.modules.first().single()
            c.saveChapter(m.id,null,"C")
            val chapter=c.chapters.first().single()
            c.saveStep(chapter.id,null,"A")
            c.saveStep(chapter.id,null,"B")
            val step=db.dao().readSteps(chapter.id).first()
            c.completeStep(chapter.id,step.id,true)
            c.undoCompletion(chapter.id,step.id,true,false)
            assertFalse(db.dao().findStep(step.id)!!.completed)
            c.completeStep(chapter.id,step.id,true)
            val removed=c.deleteStepWithSnapshot(chapter.id,step.id)
            assertNull(db.dao().findStep(step.id))
            c.restoreStep(removed)
            assertEquals(step.id,db.dao().readSteps(chapter.id).first().id)
            assertTrue(db.dao().findStep(step.id)!!.completed)
            c.duplicateStep(chapter.id,step.id)
            assertFalse(db.dao().readSteps(chapter.id).last().completed)
            c.duplicateChapter(m.id,chapter.id)
            val copy=c.chapters.first().last()
            assertEquals(3,db.dao().readSteps(copy.id).size)
            assertTrue(db.dao().readSteps(copy.id).none { it.completed })
            c.duplicateModule(m.id)
            val moduleCopy=c.modules.first().last()
            assertEquals(2,db.dao().readChapters(moduleCopy.id).size)
            assertTrue(db.dao().readChapters(moduleCopy.id).all { x -> db.dao().readSteps(x.id).none { it.completed } })
            c.saveTemplate(null,"T",listOf("A"))
            val template=c.templates.first().single()
            c.duplicateTemplate(template.id)
            assertEquals(2,c.templates.first().size)
            c.archive(m.id,true)
            try { c.duplicateChapter(m.id,chapter.id); fail("Archive guard") } catch (_: IllegalStateException) {}
        } finally { db.close() }
    }
}
