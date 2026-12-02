package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class TemplateRulesTest {
    @Test fun lines() { assertEquals(listOf("A","B"),TemplateRules.lines(" A\n\n B ",120)) }
    @Test fun skip() { assertEquals(listOf("B","C"),TemplateRules.append(listOf("A"),listOf("A","B","B","C"),true)) }
    @Test fun keep() { assertEquals(listOf("A","A"),TemplateRules.append(listOf("A"),listOf("A","A"),false)) }
    @Test(expected=IllegalArgumentException::class) fun long() { TemplateRules.lines("x".repeat(121),120) }
}
