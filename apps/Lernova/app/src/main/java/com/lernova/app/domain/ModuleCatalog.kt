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

class ModuleCatalog(private val db: LernovaDatabase) {
    private val dao = db.dao()
    val modules = dao.observeAllModules()
    val chapters = dao.observeAllChapters()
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
}
