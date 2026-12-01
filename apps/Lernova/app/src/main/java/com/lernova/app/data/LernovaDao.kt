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
}
