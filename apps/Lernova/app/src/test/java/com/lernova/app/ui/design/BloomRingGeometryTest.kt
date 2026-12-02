package com.lernova.app.ui.design

import com.lernova.app.data.*
import com.lernova.app.domain.DashboardRules
import org.junit.Assert.*
import org.junit.Test

class BloomRingGeometryTest {
    private val a = ModuleEntity(id = "a", name = "Psychologie")
    private val b = ModuleEntity(id = "b", name = "Statistik", colorKey = "mint")
    private val c = ModuleEntity(id = "c", name = "Biologie", colorKey = "sage")
    private val chapters = listOf(a,b,c).map { ChapterEntity(id = "chapter-" + it.id, moduleId = it.id, title = it.name) }
    private fun steps(module: String, count: Int, done: Int) = List(count) { i ->
        LearningStepEntity(id = module + i, chapterId = "chapter-" + module, title = "Schritt " + i, completed = i < done)
    }
    private fun assertGeometry(arcs: List<BloomRingArc>) {
        var next = -90f
        for (arc in arcs) {
            assertEquals(next, arc.startDegrees, 0.0001f)
            assertTrue(arc.totalSweepDegrees > 0f)
            assertTrue(arc.completedSweepDegrees in 0f..arc.totalSweepDegrees)
            next += arc.totalSweepDegrees
        }
        if (arcs.isNotEmpty()) assertEquals(270f, next, 0.0001f)
    }
    @Test fun exampleRingRepresentsActualTwelveOfNineteen() {
        val data = DashboardRules.calculate(listOf(a,b,c), chapters, steps("a",6,4) + steps("b",5,3) + steps("c",8,5))
        val arcs = bloomRingArcs(data)
        assertEquals(63, data.progress.percent)
        assertEquals(listOf("a","b","c"), arcs.map { it.moduleId })
        assertEquals(360f * 12f / 19f, arcs.sumOf { it.completedSweepDegrees.toDouble() }.toFloat(), 0.0001f)
        for ((i, counts) in listOf(6 to 4,5 to 3,8 to 5).withIndex()) {
            assertEquals(360f * counts.first / 19f, arcs[i].totalSweepDegrees, 0.0001f)
            assertEquals(360f * counts.second / 19f, arcs[i].completedSweepDegrees, 0.0001f)
        }
        assertGeometry(arcs)
    }
    @Test fun noDecorativeMinimumOrGapForTinyProgress() {
        val data = DashboardRules.calculate(listOf(a,b), chapters, steps("a",9999,1) + steps("b",1,0))
        val arcs = bloomRingArcs(data)
        assertEquals(0.036f, arcs.first().completedSweepDegrees, 0.000001f)
        assertEquals(0.036f, arcs.last().totalSweepDegrees, 0.000001f)
        assertEquals(0f, arcs.last().completedSweepDegrees, 0f)
        assertGeometry(arcs)
    }
    @Test fun emptyIsNeutralButEntirelyOpenKeepsModuleColors() {
        assertTrue(bloomRingArcs(DashboardRules.calculate(listOf(a), chapters, emptyList())).isEmpty())
        val open = bloomRingArcs(DashboardRules.calculate(listOf(a,b), chapters, steps("a",3,0) + steps("b",1,0)))
        assertEquals(listOf(270f,90f), open.map { it.totalSweepDegrees })
        assertEquals(listOf(0f,0f), open.map { it.completedSweepDegrees })
        assertGeometry(open)
    }
    @Test fun completeRingAndArchiveExclusion() {
        val data = DashboardRules.calculate(listOf(a,b.copy(archived=true)), chapters, steps("a",3,3) + steps("b",5,0))
        val arc = bloomRingArcs(data).single()
        assertEquals(360f, arc.totalSweepDegrees, 0.0001f)
        assertEquals(360f, arc.completedSweepDegrees, 0.0001f)
        assertEquals(100, data.progress.percent)
    }
    @Test fun completionChangesOnlyTheCompletedPortionAndUndoRestoresIt() {
        fun ring(done: Int) = bloomRingArcs(DashboardRules.calculate(listOf(a,b), chapters, steps("a",6,done) + steps("b",4,0)))
        val before = ring(1)
        val after = ring(2)
        assertEquals(before.map { it.copy(completedSweepDegrees=0f) }, after.map { it.copy(completedSweepDegrees=0f) })
        assertEquals(36f, after.first().completedSweepDegrees-before.first().completedSweepDegrees, 0.0001f)
        assertEquals(before, ring(1))
    }
    @Test fun unplannedModulesAndChaptersDoNotOwnAnArc() {
        val data = DashboardRules.calculate(listOf(a,b,c), chapters + ChapterEntity(id="extra",moduleId=a.id,title="Offen"),
            steps("a",2,1) + steps("c",2,0))
        val arcs = bloomRingArcs(data)
        assertEquals(listOf("a","c"), arcs.map { it.moduleId })
        assertEquals(listOf(180f,180f), arcs.map { it.totalSweepDegrees })
        assertEquals(2, data.unplanned)
        assertGeometry(arcs)
    }
    @Test fun changingPlannedWorkReallocatesExactlyAndSameColorsRemainSeparateInGeometry() {
        val same = b.copy(colorKey=a.colorKey)
        val data = DashboardRules.calculate(listOf(a,same), chapters, steps("a",1,0) + steps("b",3,0))
        val arcs = bloomRingArcs(data)
        assertEquals(listOf("a","b"), arcs.map { it.moduleId })
        assertEquals(listOf(90f,270f), arcs.map { it.totalSweepDegrees })
        assertEquals(arcs[0].colorKey, arcs[1].colorKey)
        assertGeometry(arcs)
    }
}
