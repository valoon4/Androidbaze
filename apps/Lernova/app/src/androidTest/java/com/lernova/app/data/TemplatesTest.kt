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
class TemplatesTest {
    @Test fun copiesAndAtomicity() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,LernovaDatabase::class.java).build()
        try {
            val c = ModuleCatalog(db)
            c.saveModule(null,"M","lavender","book")
            val m = c.modules.first().single()
            c.saveTemplate(null,"Standard",listOf("Lesen","Üben"))
            val t = c.templates.first().single()
            c.createChapters(m.id,listOf("A","B","A"),listOf(t.id),true,listOf("Lesen","Üben"))
            val chapters = c.chapters.first()
            assertEquals(2,chapters.size)
            val a = chapters.first().id
            val b = chapters.last().id
            val first = db.dao().readSteps(a).first()
            c.completeStep(a,first.id,true)
            c.applyTemplates(listOf(a,b),listOf(t.id),true,listOf("Lesen","Üben"))
            assertEquals(2,db.dao().readSteps(a).size)
            assertTrue(db.dao().findStep(first.id)!!.completed)
            c.saveTemplate(t.id,"Geändert",listOf("Neu"))
            assertEquals(2,db.dao().readSteps(b).size)
            try { c.applyTemplates(listOf(a,"missing"),listOf(t.id),false,listOf("Neu")); fail("Must roll back") } catch (_: IllegalStateException) {}
            assertEquals(2,db.dao().readSteps(a).size)
            c.deleteTemplate(t.id)
            assertEquals(2,db.dao().readSteps(a).size)
        } finally { db.close() }
    }
}
