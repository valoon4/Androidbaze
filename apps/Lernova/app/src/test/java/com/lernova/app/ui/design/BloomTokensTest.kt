package com.lernova.app.ui.design

import com.lernova.app.domain.CatalogRules
import org.junit.Assert.*
import org.junit.Test

class BloomTokensTest {
    @Test fun preservesStoredColorKeysAndOrder() {
        assertEquals(CatalogRules.colors, BloomTokens.moduleAccents.keys.toList())
        assertEquals(BloomTokens.module("lavender"), BloomTokens.module("unknown"))
    }
    @Test fun moduleIconsMeetContrastInBothThemes() {
        for ((key,accent) in BloomTokens.moduleAccents) for (dark in listOf(false,true)) {
            assertTrue(key + " icon contrast " + dark, BloomTokens.contrast(accent.tile(dark),accent.ink(dark)) >= 4.5)
        }
    }
    @Test fun progressContrastInBothThemes() {
        for ((key,accent) in BloomTokens.moduleAccents) for (dark in listOf(false,true)) {
            val t=BloomTokens.colors(dark)
            assertTrue(key + " progress vs track", BloomTokens.contrast(accent.progress(dark), t.track) >= 3.0)
            assertTrue(key + " progress vs surface", BloomTokens.contrast(accent.progress(dark), t.surface) >= 3.0)
        }
    }
    @Test fun spectrumOpenColorsAreDistinctAndCompletedContrastInBothThemes() {
        for (dark in listOf(false,true)) {
            val accents=BloomTokens.moduleAccents.values
            assertEquals(12, accents.map { it.ringOpen(dark) }.toSet().size)
            for ((key,accent) in BloomTokens.moduleAccents) {
                assertTrue(key + " completed vs open", BloomTokens.contrast(accent.progress(dark),accent.ringOpen(dark)) >= 3.0)
                assertTrue(key + " open vs surface", BloomTokens.contrast(accent.ringOpen(dark),BloomTokens.colors(dark).surface) >= 1.25)
            }
        }
    }
    @Test fun semanticTextContrast() {
        for (t in listOf(BloomTokens.light,BloomTokens.dark)) {
            for ((a,b) in listOf(t.text to t.background,t.text to t.surface,t.muted to t.background,t.muted to t.surface,t.primary to t.onPrimary,t.selected to t.onSelected,t.error to t.onError,t.error to t.surface,t.success to t.surface,t.warning to t.surface)) {
                assertTrue("text contrast",BloomTokens.contrast(a,b)>=4.5)
            }
            assertTrue(BloomTokens.contrast(t.outline,t.surface)>=3.0)
        }
    }
    @Test fun requiredTouchAndSpacing() {
        assertTrue(BloomTokens.touchTarget>=48)
        assertTrue(BloomTokens.tileSize>=48)
        assertTrue(BloomTokens.fabSize>=56)
        assertTrue(BloomTokens.listFabReserve>=88)
    }
}
