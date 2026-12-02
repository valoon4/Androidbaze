package com.lernova.app.domain

object TemplateRules {
    const val MAX_LINES = 200
    const val MAX_COMBINED_STEPS = 1000
    const val MAX_BATCH_STEPS = 10000L
    fun lines(text: String, maxLength: Int): List<String> {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        require(lines.size <= MAX_LINES) { "Maximal 200 Einträge pro Vorgang." }
        require(lines.all { it.length <= maxLength }) { "Ein Eintrag ist zu lang." }
        return lines
    }
    fun append(existing: List<String>, incoming: List<String>, skipDuplicates: Boolean): List<String> {
        if (!skipDuplicates) return incoming
        val seen = existing.map { it.trim() }.toMutableSet()
        return incoming.filter { seen.add(it.trim()) }
    }
}
