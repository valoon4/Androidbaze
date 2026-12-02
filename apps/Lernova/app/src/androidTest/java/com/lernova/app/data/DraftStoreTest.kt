package com.lernova.app.data
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
@RunWith(AndroidJUnit4::class)
class DraftStoreTest {
    @Test fun draftPersistenceAndIsolation() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val key=DraftKeys.editor("step",UUID.randomUUID().toString(),null)
        val other=key+"-other"
        val store=DraftStore(context)
        try {
            store.write(key,"old","new\ntext")
            assertEquals("new\ntext",DraftStore(context).read(key,"old"))
            assertNull(store.read(key,"changed"))
            assertNull(store.read(other,"old"))
            store.clear(key)
            assertNull(DraftStore(context).read(key,"old"))
        } finally { store.clear(key); store.clear(other) }
    }
}
