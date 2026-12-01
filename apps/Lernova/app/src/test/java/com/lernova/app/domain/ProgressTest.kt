package com.lernova.app.domain

import org.junit.Assert.*
import org.junit.Test

class ProgressTest {
    @Test fun emptyIsUnplanned() { assertNull(Progress(0,0).percent); assertFalse(Progress(0,0).isComplete) }
    @Test fun zeroAndFull() { assertEquals(0, Progress(0,4).percent); assertEquals(100, Progress(4,4).percent); assertTrue(Progress(4,4).isComplete) }
    @Test fun weightedBySteps() { assertEquals(45, Progress.aggregate(listOf(Progress(5,5), Progress(1,10), Progress(3,5))).percent) }
    @Test fun nearCompleteNeverRoundsTo100() { assertEquals(99, Progress(999,1000).percent) }
    @Test fun newStepReducesProgress() { assertEquals(80, Progress(4,5).percent) }
    @Test(expected = IllegalArgumentException::class) fun invalidCountsRejected() { Progress(2,1) }
}
