package com.lernova.app.domain

import androidx.room.withTransaction
import com.lernova.app.data.*

object CatalogRules {
    val colors = listOf("lavender", "mint", "apricot", "rose", "sky", "coral", "sage", "ocean", "lilac", "honey", "indigo", "slate")
    val icons = listOf("book", "brain", "chart", "leaf", "science", "language", "star")
    fun title(value: String): String = value.trim().also { require(it.isNotEmpty()) { "Bitte einen Namen eingeben." }; require(it.length <= 120) { "Maximal 120 Zeichen." } }
    fun moved(ids: List<String>, id: String, offset: Int): List<String> {
        require(offset == -1 || offset == 1)
        val index = ids.indexOf(id)
        if (index < 0 || index + offset !in ids.indices) return ids
        return ids.toMutableList().apply { add(index + offset, removeAt(index)) }
    }
}

class ModuleCatalog(private val db: LernovaDatabase, private val preference: DefaultTemplatePreference? = null) {
    private val dao = db.dao()
    val dashboardSnapshots = dao.observeDashboard()
    val modules = dao.observeAllModules()
    val chapters = dao.observeAllChapters()
    val steps = dao.observeAllSteps()
    val templates = dao.observeTemplates()
    val templateSteps = dao.observeAllTemplateSteps()
    val defaultTemplateId = preference?.id ?: kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    suspend fun setDefaultTemplate(id: String?) {
        if (id != null) {
            checkNotNull(dao.findTemplate(id))
            require(dao.readTemplateSteps(id).isNotEmpty())
        }
        checkNotNull(preference).set(id)
    }
    suspend fun saveModule(id: String?, name: String, color: String, icon: String) = db.withTransaction {
        val title = CatalogRules.title(name)
        require(color in CatalogRules.colors && icon in CatalogRules.icons)
        if (id == null) dao.insertModule(ModuleEntity(name = title, colorKey = color, iconKey = icon, sortOrder = Math.addExact(dao.maxModuleOrder(), 1)))
        else check(dao.editModule(id, title, color, icon) == 1)
    }
    suspend fun saveChapter(moduleId: String, id: String?, name: String) = db.withTransaction {
        val title = CatalogRules.title(name)
        check(dao.findModule(moduleId)?.archived == false) { "Modul nicht verfügbar." }
        if (id == null) dao.insertChapter(ChapterEntity(moduleId = moduleId, title = title, sortOrder = Math.addExact(dao.maxChapterOrder(moduleId), 1)))
        else {
            check(dao.findChapter(id)?.moduleId == moduleId)
            check(dao.renameChapter(id, title) == 1)
        }
    }
    suspend fun archive(id: String, archived: Boolean) = db.withTransaction { check(dao.setArchived(id, archived) == 1) }
    suspend fun deleteModule(id: String) = db.withTransaction { check(dao.deleteModule(id) == 1) }
    suspend fun deleteChapter(moduleId: String, id: String) = db.withTransaction {
        check(dao.findModule(moduleId)?.archived == false)
        check(dao.findChapter(id)?.moduleId == moduleId)
        check(dao.deleteChapter(id) == 1)
    }
    suspend fun moveModule(id: String, offset: Int) = db.withTransaction {
        val module = checkNotNull(dao.findModule(id))
        val current = dao.readModules(module.archived).map { it.id }
        val next = CatalogRules.moved(current, id, offset)
        if (next != current) next.forEachIndexed { index, key -> check(dao.setModuleOrder(key, index) == 1) }
    }
    suspend fun moveChapter(moduleId: String, id: String, offset: Int) = db.withTransaction {
        check(dao.findModule(moduleId)?.archived == false)
        val current = dao.readChapters(moduleId).map { it.id }
        val next = CatalogRules.moved(current, id, offset)
        if (next != current) next.forEachIndexed { index, key -> check(dao.setChapterOrder(key, index) == 1) }
    }
    private suspend fun requireWritableChapter(chapterId: String) {
        val chapter = checkNotNull(dao.findChapter(chapterId)) { "Kapitel nicht verfügbar." }
        check(dao.findModule(chapter.moduleId)?.archived == false) { "Modul ist archiviert." }
    }
    private suspend fun requireStep(chapterId: String, id: String) {
        check(dao.findStep(id)?.chapterId == chapterId) { "Lernschritt nicht verfügbar." }
    }
    suspend fun saveStep(chapterId: String, id: String?, name: String) = db.withTransaction {
        val title = StepRules.title(name)
        requireWritableChapter(chapterId)
        if (id == null) dao.insertSteps(listOf(LearningStepEntity(chapterId = chapterId, title = title, sortOrder = Math.addExact(dao.maxStepOrder(chapterId), 1))))
        else { requireStep(chapterId, id); check(dao.renameStep(id, title) == 1) }
    }
    suspend fun completeStep(chapterId: String, id: String, completed: Boolean) = db.withTransaction {
        requireWritableChapter(chapterId); requireStep(chapterId, id)
        check(dao.setCompleted(id, completed) == 1)
    }
    suspend fun deleteStep(chapterId: String, id: String) = db.withTransaction {
        requireWritableChapter(chapterId); requireStep(chapterId, id)
        check(dao.deleteStep(id) == 1)
    }
    suspend fun moveStep(chapterId: String, id: String, offset: Int) = db.withTransaction {
        requireWritableChapter(chapterId); requireStep(chapterId, id)
        val current = dao.readSteps(chapterId).map { it.id }
        val next = CatalogRules.moved(current, id, offset)
        if (next != current) next.forEachIndexed { index, key -> check(dao.setStepOrder(key, index) == 1) }
    }
    suspend fun saveTemplate(id: String?, name: String, titles: List<String>) = db.withTransaction {
        val title = CatalogRules.title(name)
        require(titles.size <= TemplateRules.MAX_LINES)
        val clean = titles.map(StepRules::title)
        val key = id ?: TemplateEntity(title = title).let { dao.insertTemplate(it); it.id }
        if (id != null) { check(dao.renameTemplate(key, title) == 1); dao.clearTemplateSteps(key) }
        dao.insertTemplateSteps(clean.mapIndexed { i, text -> TemplateStepEntity(templateId = key, title = text, sortOrder = i) })
    }
    suspend fun deleteTemplate(id: String) {
        db.withTransaction { check(dao.deleteTemplate(id) == 1) }
        if (defaultTemplateId.value == id) preference?.set(null)
    }
    private suspend fun templateTitles(ids: List<String>): List<String> {
        require(ids.distinct().size == ids.size)
        require(ids.size <= TemplateRules.MAX_LINES)
        return ids.flatMap { id ->
            checkNotNull(dao.findTemplate(id))
            dao.readTemplateSteps(id).map { it.title }.also { require(it.isNotEmpty()) { "Leere Vorlage." } }
        }.also { require(it.size <= TemplateRules.MAX_COMBINED_STEPS) }
    }
    private suspend fun appendSteps(chapterId: String, titles: List<String>, skip: Boolean) {
        requireWritableChapter(chapterId)
        val existing = dao.readSteps(chapterId)
        val newTitles = TemplateRules.append(existing.map { it.title }, titles, skip)
        val start = Math.addExact(dao.maxStepOrder(chapterId), 1)
        dao.insertSteps(newTitles.mapIndexed { i, text -> LearningStepEntity(chapterId = chapterId, title = StepRules.title(text), sortOrder = Math.addExact(start,i)) })
    }
    suspend fun applyTemplates(chapterIds: List<String>, templateIds: List<String>, skip: Boolean, expectedTitles: List<String>) = db.withTransaction {
        require(chapterIds.isNotEmpty() && chapterIds.distinct().size == chapterIds.size && templateIds.isNotEmpty())
        val titles = templateTitles(templateIds)
        check(titles == expectedTitles) { "Vorlagen wurden geändert." }
        require(chapterIds.size <= TemplateRules.MAX_LINES)
        require(chapterIds.size.toLong() * titles.size <= TemplateRules.MAX_BATCH_STEPS)
        chapterIds.forEach { appendSteps(it,titles,skip) }
    }
    suspend fun createChapters(moduleId: String, names: List<String>, templateIds: List<String>, skip: Boolean, expectedTitles: List<String>) = db.withTransaction {
        check(dao.findModule(moduleId)?.archived == false)
        require(names.isNotEmpty() && names.size <= TemplateRules.MAX_LINES)
        val clean = names.map(CatalogRules::title)
        val titles = templateTitles(templateIds)
        check(titles == expectedTitles)
        require(clean.size.toLong() * titles.size <= TemplateRules.MAX_BATCH_STEPS)
        val existing = dao.readChapters(moduleId)
        val start = Math.addExact(dao.maxChapterOrder(moduleId),1)
        TemplateRules.append(existing.map { it.title },clean,skip).forEachIndexed { i, title ->
            val chapter = ChapterEntity(moduleId = moduleId, title = title, sortOrder = Math.addExact(start,i))
            dao.insertChapter(chapter)
            appendSteps(chapter.id,titles,skip)
        }
    }
}
