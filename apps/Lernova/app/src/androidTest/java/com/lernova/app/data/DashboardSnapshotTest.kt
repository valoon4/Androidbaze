package com.lernova.app.data
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.ModuleCatalog
import com.lernova.app.ui.dashboardFromSnapshots
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardSnapshotTest {
    @Test fun observesProgressAndArchive() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,LernovaDatabase::class.java).build()
        try {
            val catalog=ModuleCatalog(db)
            catalog.saveModule(null,"M","lavender","book")
            val m=catalog.modules.first().single()
            catalog.saveChapter(m.id,null,"C")
            val c=catalog.chapters.first().single()
            catalog.saveStep(c.id,null,"Lesen")
            val s=catalog.steps.first().single()
            assertEquals(0,dashboardFromSnapshots(catalog.dashboardSnapshots.first()).progress.percent)
            catalog.completeStep(c.id,s.id,true)
            assertEquals(100,dashboardFromSnapshots(catalog.dashboardSnapshots.first()).progress.percent)
            catalog.archive(m.id,true)
            assertNull(dashboardFromSnapshots(catalog.dashboardSnapshots.first()).progress.percent)
            catalog.archive(m.id,false)
            assertEquals(100,dashboardFromSnapshots(catalog.dashboardSnapshots.first()).progress.percent)
        } finally { db.close() }
    }
}
