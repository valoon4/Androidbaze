package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class CatalogRulesTest {
    @Test fun trims() { assertEquals("Statistik", CatalogRules.title("  Statistik ")) }
    @Test(expected = IllegalArgumentException::class) fun rejectsBlank() { CatalogRules.title("   ") }
    @Test(expected = IllegalArgumentException::class) fun rejectsLong() { CatalogRules.title("x".repeat(121)) }
    @Test fun moves() { assertEquals(listOf("b","a","c"), CatalogRules.moved(listOf("a","b","c"),"b",-1)) }
    @Test fun boundary() { assertEquals(listOf("a","b"), CatalogRules.moved(listOf("a","b"),"a",-1)) }
    @Test fun missing() { assertEquals(listOf("a"), CatalogRules.moved(listOf("a"),"z",1)) }
}
