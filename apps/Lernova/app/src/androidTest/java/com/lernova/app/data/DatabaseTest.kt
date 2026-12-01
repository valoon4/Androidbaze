package com.lernova.app.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    @Test fun hierarchyAndCascade() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, LernovaDatabase::class.java).build()
        try {
            val dao = db.dao()
            val m = ModuleEntity(name = "Psychologie")
            val c = ChapterEntity(moduleId = m.id, title = "Gedächtnis")
            val s = LearningStepEntity(chapterId = c.id, title = "Podcast")
            dao.insertModule(m); dao.insertChapter(c); dao.insertSteps(listOf(s))
            assertEquals(1, dao.observeActiveModules().first().size)
            assertEquals(1, dao.setCompleted(s.id, true))
            assertTrue(dao.readSteps(c.id).single().completed)
            dao.setArchived(m.id, true)
            assertTrue(dao.observeActiveModules().first().isEmpty())
            dao.setArchived(m.id, false)
            assertEquals(1, dao.observeActiveModules().first().size)
            dao.deleteModule(m.id)
            assertTrue(dao.readSteps(c.id).isEmpty())
            assertTrue(dao.observeChapters(m.id).first().isEmpty())
        } finally { db.close() }
    }
}
