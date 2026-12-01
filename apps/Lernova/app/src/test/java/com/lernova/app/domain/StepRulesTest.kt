package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class StepRulesTest {
    @Test fun trims() { assertEquals("Podcast anhören", StepRules.title("  Podcast anhören  ")) }
    @Test fun acceptsLongText() { assertEquals(500, StepRules.title("x".repeat(500)).length) }
    @Test(expected = IllegalArgumentException::class) fun blankRejected() { StepRules.title(" \n ") }
    @Test(expected = IllegalArgumentException::class) fun longRejected() { StepRules.title("x".repeat(501)) }
}
