package com.lernova.app.domain
import com.lernova.app.data.*
import org.junit.Assert.*
import org.junit.Test
class DashboardTest {
    private val a = ModuleEntity(id="a",name="A")
    private val b = ModuleEntity(id="b",name="B",colorKey="mint")
    private val c = ChapterEntity(id="c",moduleId="a",title="C")
    private val d = ChapterEntity(id="d",moduleId="b",title="D")
    private fun step(id: String, chapter: String, done: Boolean) = LearningStepEntity(id=id,chapterId=chapter,title=id,completed=done)
    @Test fun weighted() {
        val data=DashboardRules.calculate(listOf(a,b),listOf(c,d),listOf(step("1","c",true))+ (2..10).map { step(it.toString(),"d",false) })
        assertEquals(10,data.progress.percent)
        assertEquals(9L,data.openSteps)
        val segments=DashboardRules.segments(data)
        assertEquals(.1,segments[0].size,.000001)
        assertEquals(.1,segments[0].completedSize,.000001)
        assertEquals(.1,segments[1].start,.000001)
        assertEquals(.9,segments[1].size,.000001)
    }
    @Test fun archiveExcluded() {
        val data=DashboardRules.calculate(listOf(a,b.copy(archived=true)),listOf(c,d),listOf(step("1","c",true),step("2","d",false)))
        assertEquals(100,data.progress.percent)
        assertEquals(1,data.modules.size)
    }
    @Test fun unplannedNotComplete() {
        val data=DashboardRules.calculate(listOf(a),listOf(c,ChapterEntity(moduleId="a",title="Unplanned")),listOf(step("1","c",true)))
        assertEquals(100,data.progress.percent)
        assertEquals(1,data.unplanned)
        assertFalse(data.modules.single().complete)
        assertEquals("Offen",data.modules.single().status)
    }
    @Test fun empty() {
        val data=DashboardRules.calculate(listOf(a),listOf(c),emptyList())
        assertNull(data.progress.percent)
        assertEquals("Noch nicht geplant",data.modules.single().status)
        assertTrue(DashboardRules.segments(data).isEmpty())
    }
    @Test fun completed() {
        val data=DashboardRules.calculate(listOf(a),listOf(c),listOf(step("1","c",true)))
        assertEquals(1,data.completeModules)
    }
}
