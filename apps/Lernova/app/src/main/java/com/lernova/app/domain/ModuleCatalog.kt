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
    // Undo restores only the explicitly captured change, never a whole database snapshot.
    suspend fun restoreStep(step: LearningStepEntity) = db.withTransaction {
        requireWritableChapter(step.chapterId)
        check(dao.findStep(step.id) == null)
        val current = dao.readSteps(step.chapterId)
        val position = current.indexOfFirst { it.sortOrder >= step.sortOrder }.let { if (it < 0) current.size else it }
        dao.insertSteps(listOf(step))
        current.toMutableList().apply { add(position,step) }.forEachIndexed { index, item ->
            check(dao.setStepOrder(item.id,index) == 1)
        }
    }
    suspend fun undoCompletion(chapterId: String, id: String, expected: Boolean, previous: Boolean) = db.withTransaction {
        requireWritableChapter(chapterId)
        requireStep(chapterId,id)
        check(dao.findStep(id)?.completed == expected)
        check(dao.setCompleted(id,previous) == 1)
    }
    suspend fun duplicateStep(chapterId: String, id: String) = db.withTransaction {
        requireWritableChapter(chapterId); requireStep(chapterId,id)
        val source = checkNotNull(dao.findStep(id))
        dao.insertSteps(listOf(LearningStepEntity(chapterId=chapterId,title=source.title,sortOrder=Math.addExact(dao.maxStepOrder(chapterId),1))))
    }
    suspend fun duplicateChapter(moduleId: String, id: String) = db.withTransaction {
        check(dao.findModule(moduleId)?.archived == false)
        val source = checkNotNull(dao.findChapter(id))
        check(source.moduleId == moduleId)
        val copy = ChapterEntity(moduleId=moduleId,title=CopyRules.name(source.title),sortOrder=Math.addExact(dao.maxChapterOrder(moduleId),1))
        dao.insertChapter(copy)
        dao.insertSteps(dao.readSteps(id).mapIndexed { index,s -> LearningStepEntity(chapterId=copy.id,title=s.title,sortOrder=index) })
    }
    suspend fun duplicateModule(id: String) = db.withTransaction {
        val source = checkNotNull(dao.findModule(id))
        val copy = ModuleEntity(name=CopyRules.name(source.name),colorKey=source.colorKey,iconKey=source.iconKey,sortOrder=Math.addExact(dao.maxModuleOrder(),1))
        dao.insertModule(copy)
        dao.readChapters(id).forEachIndexed { index,c ->
            val chapter = ChapterEntity(moduleId=copy.id,title=c.title,sortOrder=index)
            dao.insertChapter(chapter)
            dao.insertSteps(dao.readSteps(c.id).mapIndexed { i,s -> LearningStepEntity(chapterId=chapter.id,title=s.title,sortOrder=i) })
        }
    }
    suspend fun duplicateTemplate(id: String) = db.withTransaction {
        val source = checkNotNull(dao.findTemplate(id))
        val copy = TemplateEntity(title=CopyRules.name(source.title))
        dao.insertTemplate(copy)
        dao.insertTemplateSteps(dao.readTemplateSteps(id).mapIndexed { index,s -> TemplateStepEntity(templateId=copy.id,title=s.title,sortOrder=index) })
    }
    suspend fun deleteStepWithSnapshot(chapterId: String, id: String): LearningStepEntity = db.withTransaction {
        requireWritableChapter(chapterId); requireStep(chapterId,id)
        val snapshot = checkNotNull(dao.findStep(id))
        check(dao.deleteStep(id) == 1)
        snapshot
    }
    suspend fun backup(appearance: Appearance): BackupData = db.withTransaction {
        val templates = dao.backupTemplates()
        val templateSteps = dao.backupTemplateSteps()
        val defaultId = defaultTemplateId.value?.takeIf { id -> templates.any { it.id == id } && templateSteps.any { it.templateId == id } }
        BackupData(dao.backupModules(),dao.backupChapters(),dao.backupSteps(),templates,templateSteps,appearance,defaultId)
    }
    suspend fun replaceFromBackup(data: BackupData, expectedCurrent: BackupData? = null) {
        BackupRules.validate(data)
        db.withTransaction {
            if (expectedCurrent != null) check(backup(expectedCurrent.appearance) == expectedCurrent) { "Daten seit der Sicherung geändert." }
            dao.clearModules()
            dao.clearTemplates()
            data.modules.forEach { dao.insertModule(it) }
            data.chapters.forEach { dao.insertChapter(it) }
            data.steps.chunked(500).forEach { dao.insertSteps(it) }
            data.templates.forEach { dao.insertTemplate(it) }
            data.templateSteps.chunked(500).forEach { dao.insertTemplateSteps(it) }
        }
        preference?.set(data.defaultTemplateId)
    }
}
