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
    @Test fun exampleRingRepresentsActualTwelveOfNineteen() {
        val data = DashboardRules.calculate(listOf(a,b,c), chapters, steps("a",6,4) + steps("b",5,3) + steps("c",8,5))
        val arcs = bloomRingArcs(data)
        assertEquals(63, data.progress.percent)
        assertEquals(listOf("a","b","c"), arcs.map { it.moduleId })
        assertEquals(360f * 12f / 19f, arcs.sumOf { it.sweepDegrees.toDouble() }.toFloat(), 0.0001f)
        assertEquals(-90f + 360f * 6f / 19f, arcs[1].startDegrees, 0.0001f)
        assertEquals(-90f + 360f * 11f / 19f, arcs[2].startDegrees, 0.0001f)
    }
    @Test fun noDecorativeMinimumOrGapForTinyProgress() {
        val data = DashboardRules.calculate(listOf(a), chapters, steps("a",10000,1))
        assertEquals(0.036f, bloomRingArcs(data).single().sweepDegrees, 0.000001f)
    }
    @Test fun emptyAndEntirelyOpenAreNeutral() {
        assertTrue(bloomRingArcs(DashboardRules.calculate(listOf(a), chapters, emptyList())).isEmpty())
        assertTrue(bloomRingArcs(DashboardRules.calculate(listOf(a), chapters, steps("a",3,0))).isEmpty())
    }
    @Test fun completeRingAndArchiveExclusion() {
        val data = DashboardRules.calculate(listOf(a,b.copy(archived=true)), chapters, steps("a",3,3) + steps("b",5,0))
        assertEquals(360f, bloomRingArcs(data).single().sweepDegrees, 0.0001f)
        assertEquals(100, data.progress.percent)
    }
}
