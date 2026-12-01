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
    @Test fun halfRoundsUp() { assertEquals(13, Progress(1,8).percent) }
    @Test fun emptyAggregate() { assertNull(Progress.aggregate(emptyList()).percent) }
    @Test(expected = IllegalArgumentException::class) fun negativeTotal() { Progress(0,-1) }
    @Test(expected = ArithmeticException::class) fun overflowRejected() { Progress.aggregate(listOf(Progress(0,Long.MAX_VALUE),Progress(0,1))) }
}
