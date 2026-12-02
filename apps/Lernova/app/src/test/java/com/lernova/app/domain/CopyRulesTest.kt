package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class CopyRulesTest {
    @Test fun suffix() { assertEquals("Kapitel (Kopie)",CopyRules.name("Kapitel")) }
    @Test fun length() { assertTrue(CopyRules.name("x".repeat(120)).length<=120) }
}
