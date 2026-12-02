package com.lernova.app.data
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.DefaultTemplatePreference
import com.lernova.app.domain.ModuleCatalog
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultTemplateTest {
    @Test fun preferencePersistsAndCopiesAreIndependent() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val pref = DefaultTemplatePreference(ctx)
        val old = pref.id.value
        val db = Room.inMemoryDatabaseBuilder(ctx,LernovaDatabase::class.java).build()
        try {
            val c = ModuleCatalog(db,pref)
            c.saveTemplate(null,"Standard",listOf("Lesen"))
            val t = c.templates.first().single()
            c.setDefaultTemplate(t.id)
            assertEquals(t.id,DefaultTemplatePreference(ctx).id.value)
            c.saveModule(null,"M","lavender","book")
            val m = c.modules.first().single()
            c.createChapters(m.id,listOf("A"),listOf(t.id),true,listOf("Lesen"))
            val a = c.chapters.first().single()
            c.deleteTemplate(t.id)
            assertNull(c.defaultTemplateId.value)
            assertNull(DefaultTemplatePreference(ctx).id.value)
            assertEquals("Lesen",db.dao().readSteps(a.id).single().title)
        } finally { pref.set(old); db.close() }
    }
}
