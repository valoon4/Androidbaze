package com.lernova.app.domain

import java.util.Locale

enum class LearningFilter(val label: String) {
    ALL("Alle"), OPEN("Offen"), COMPLETE("Abgeschlossen"), UNPLANNED("Ungeplant")
}
object SearchRules {
    fun matches(query: String, vararg fields: String): Boolean {
        val words = query.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotEmpty() }
        val text = fields.joinToString(" ").lowercase(Locale.ROOT)
        return words.all { it in text }
    }
    fun status(filter: LearningFilter, progress: Progress, complete: Boolean = progress.isComplete): Boolean = when (filter) {
        LearningFilter.ALL -> true
        LearningFilter.OPEN -> progress.total > 0 && !complete
        LearningFilter.COMPLETE -> complete
        LearningFilter.UNPLANNED -> progress.total == 0L
    }
    fun moduleMatches(m: ModuleProgress, query: String, filter: LearningFilter): Boolean =
        status(filter,m.progress,m.complete) && (matches(query,m.module.name) ||
            m.chapters.any { matches(query,m.module.name,it.chapter.title) })
    fun chapterMatches(c: ChapterProgress, moduleName: String, query: String, filter: LearningFilter): Boolean =
        status(filter,c.progress) && matches(query,moduleName,c.chapter.title)
}
