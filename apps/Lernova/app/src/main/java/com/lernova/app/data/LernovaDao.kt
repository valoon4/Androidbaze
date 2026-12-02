package com.lernova.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LernovaDao {
    @Query("SELECT * FROM modules WHERE archived = 0 ORDER BY sortOrder, id")
    fun observeActiveModules(): Flow<List<ModuleEntity>>
    @Query("SELECT * FROM chapters WHERE moduleId = :moduleId ORDER BY sortOrder, id")
    fun observeChapters(moduleId: String): Flow<List<ChapterEntity>>
    @Query("SELECT * FROM learning_steps WHERE chapterId = :chapterId ORDER BY sortOrder, id")
    fun observeSteps(chapterId: String): Flow<List<LearningStepEntity>>
    @Query("SELECT * FROM templates ORDER BY title, id")
    fun observeTemplates(): Flow<List<TemplateEntity>>
    @Query("SELECT * FROM template_steps WHERE templateId = :templateId ORDER BY sortOrder, id")
    fun observeTemplateSteps(templateId: String): Flow<List<TemplateStepEntity>>
    @Insert suspend fun insertModule(module: ModuleEntity)
    @Insert suspend fun insertChapter(chapter: ChapterEntity)
    @Insert suspend fun insertSteps(steps: List<LearningStepEntity>)
    @Insert suspend fun insertTemplate(template: TemplateEntity)
    @Insert suspend fun insertTemplateSteps(steps: List<TemplateStepEntity>)
    @Query("UPDATE learning_steps SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean): Int
    @Query("UPDATE modules SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean): Int
    @Query("DELETE FROM modules WHERE id = :id")
    suspend fun deleteModule(id: String): Int
    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteTemplate(id: String): Int
    @Query("SELECT * FROM learning_steps WHERE chapterId = :chapterId ORDER BY sortOrder, id")
    suspend fun readSteps(chapterId: String): List<LearningStepEntity>
    @Query("SELECT * FROM modules ORDER BY archived, sortOrder, id")
    fun observeAllModules(): Flow<List<ModuleEntity>>
    @Query("SELECT * FROM chapters ORDER BY sortOrder, id")
    fun observeAllChapters(): Flow<List<ChapterEntity>>
    @Query("SELECT * FROM modules WHERE id = :id")
    suspend fun findModule(id: String): ModuleEntity?
    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun findChapter(id: String): ChapterEntity?
    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM modules")
    suspend fun maxModuleOrder(): Int
    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM chapters WHERE moduleId = :moduleId")
    suspend fun maxChapterOrder(moduleId: String): Int
    @Query("UPDATE modules SET name = :name, colorKey = :color, iconKey = :icon WHERE id = :id")
    suspend fun editModule(id: String, name: String, color: String, icon: String): Int
    @Query("UPDATE chapters SET title = :title WHERE id = :id")
    suspend fun renameChapter(id: String, title: String): Int
    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapter(id: String): Int
    @Query("UPDATE modules SET sortOrder = :order WHERE id = :id")
    suspend fun setModuleOrder(id: String, order: Int): Int
    @Query("UPDATE chapters SET sortOrder = :order WHERE id = :id")
    suspend fun setChapterOrder(id: String, order: Int): Int
    @Query("SELECT * FROM modules WHERE archived = :archived ORDER BY sortOrder, id")
    suspend fun readModules(archived: Boolean): List<ModuleEntity>
    @Query("SELECT * FROM chapters WHERE moduleId = :moduleId ORDER BY sortOrder, id")
    suspend fun readChapters(moduleId: String): List<ChapterEntity>
    @Query("SELECT * FROM learning_steps ORDER BY sortOrder, id")
    fun observeAllSteps(): Flow<List<LearningStepEntity>>
    @Query("SELECT * FROM learning_steps WHERE id = :id")
    suspend fun findStep(id: String): LearningStepEntity?
    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM learning_steps WHERE chapterId = :chapterId")
    suspend fun maxStepOrder(chapterId: String): Int
    @Query("UPDATE learning_steps SET title = :title WHERE id = :id")
    suspend fun renameStep(id: String, title: String): Int
    @Query("UPDATE learning_steps SET sortOrder = :order WHERE id = :id")
    suspend fun setStepOrder(id: String, order: Int): Int
    @Query("DELETE FROM learning_steps WHERE id = :id")
    suspend fun deleteStep(id: String): Int
    @Query("SELECT * FROM template_steps ORDER BY sortOrder, id")
    fun observeAllTemplateSteps(): Flow<List<TemplateStepEntity>>
    @Query("SELECT * FROM templates WHERE id = :id")
    suspend fun findTemplate(id: String): TemplateEntity?
    @Query("SELECT * FROM template_steps WHERE templateId = :id ORDER BY sortOrder, id")
    suspend fun readTemplateSteps(id: String): List<TemplateStepEntity>
    @Query("UPDATE templates SET title = :title WHERE id = :id")
    suspend fun renameTemplate(id: String, title: String): Int
    @Query("DELETE FROM template_steps WHERE templateId = :id")
    suspend fun clearTemplateSteps(id: String)
    @Transaction
    @Query("SELECT * FROM modules ORDER BY archived, sortOrder, id")
    fun observeDashboard(): Flow<List<ModuleSnapshot>>
    @Query("SELECT * FROM modules ORDER BY archived, sortOrder, id")
    suspend fun backupModules(): List<ModuleEntity>
    @Query("SELECT * FROM chapters ORDER BY sortOrder, id")
    suspend fun backupChapters(): List<ChapterEntity>
    @Query("SELECT * FROM learning_steps ORDER BY sortOrder, id")
    suspend fun backupSteps(): List<LearningStepEntity>
    @Query("SELECT * FROM templates ORDER BY title, id")
    suspend fun backupTemplates(): List<TemplateEntity>
    @Query("SELECT * FROM template_steps ORDER BY sortOrder, id")
    suspend fun backupTemplateSteps(): List<TemplateStepEntity>
    @Query("DELETE FROM modules")
    suspend fun clearModules()
    @Query("DELETE FROM templates")
    suspend fun clearTemplates()
}
