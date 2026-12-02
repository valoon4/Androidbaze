package com.lernova.app.domain
import com.lernova.app.data.*
import org.junit.Assert.*
import org.junit.Test
class SearchRulesTest {
    private val module=ModuleEntity(id="m",name="Psychologie")
    private val c=ChapterEntity(id="c",moduleId="m",title="Gedächtnis")
    private val empty=ChapterEntity(id="e",moduleId="m",title="Motivation")
    @Test fun caseAndWhitespace() { assertTrue(SearchRules.matches("  PSYCHO  gedächtnis ",module.name,c.title)); assertFalse(SearchRules.matches("Biologie",module.name,c.title)) }
    @Test fun emptyQuery() { assertTrue(SearchRules.matches("   ","A")) }
    @Test fun childSearch() { val m=ModuleProgress(module,listOf(ChapterProgress(c,Progress(0,1)))); assertTrue(SearchRules.moduleMatches(m,"gedächtnis",LearningFilter.OPEN)); assertFalse(SearchRules.moduleMatches(m,"gedächtnis",LearningFilter.COMPLETE)) }
    @Test fun emptyUnplanned() { assertTrue(SearchRules.status(LearningFilter.UNPLANNED,Progress(0,0))); assertFalse(SearchRules.status(LearningFilter.COMPLETE,Progress(0,0))); assertFalse(SearchRules.status(LearningFilter.OPEN,Progress(0,0))) }
    @Test fun partialOpen() { assertTrue(SearchRules.status(LearningFilter.OPEN,Progress(2,3))); assertFalse(SearchRules.status(LearningFilter.COMPLETE,Progress(2,3))) }
    @Test fun fullyPlannedComplete() { assertTrue(SearchRules.status(LearningFilter.COMPLETE,Progress(3,3))); assertFalse(SearchRules.status(LearningFilter.OPEN,Progress(3,3))) }
    @Test fun mixedModuleOpenAt100() { val m=ModuleProgress(module,listOf(ChapterProgress(c,Progress(1,1)),ChapterProgress(empty,Progress(0,0)))); assertTrue(SearchRules.moduleMatches(m,"",LearningFilter.OPEN)); assertFalse(SearchRules.moduleMatches(m,"",LearningFilter.COMPLETE)) }
    @Test fun chapterFilter() { val p=ChapterProgress(c,Progress(1,1)); assertTrue(SearchRules.chapterMatches(p,module.name,"psycho gedächtnis",LearningFilter.COMPLETE)); assertFalse(SearchRules.chapterMatches(p,module.name,"motivation",LearningFilter.ALL)) }
}
