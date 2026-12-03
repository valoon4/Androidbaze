package com.lernova.app.ui.design

import org.junit.Assert.*
import org.junit.Test

class BloomLearningActionsTest {
    @Test fun destructiveAndNonDestructiveActionsUseDistinctIcons() {
        assertEquals(listOf("edit","duplicate","archive","unarchive","delete"),
            listOf("Bearbeiten","Duplizieren","Archivieren","Wiederherstellen","Löschen").map(::bloomActionGlyph))
        assertNull(bloomActionGlyph("Unbekannt"))
    }
    @Test fun templateActionsShareTheTemplateIcon() {
        for(label in listOf("Vorlagen anwenden","Vorlage anwenden","Standardvorlage verwenden","Standardvorlage anwenden","Als Vorlage speichern"))
            assertEquals("templates",bloomActionGlyph(label))
    }
}
