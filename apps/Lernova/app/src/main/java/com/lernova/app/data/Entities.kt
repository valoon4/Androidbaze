package com.lernova.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "modules")
data class ModuleEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(), val name: String, val colorKey: String = "lavender", val iconKey: String = "book", val sortOrder: Int = 0, val archived: Boolean = false)

@Entity(tableName = "chapters", foreignKeys = [ForeignKey(entity = ModuleEntity::class, parentColumns = ["id"], childColumns = ["moduleId"], onDelete = ForeignKey.CASCADE)], indices = [Index("moduleId")])
data class ChapterEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(), val moduleId: String, val title: String, val sortOrder: Int = 0)

@Entity(tableName = "learning_steps", foreignKeys = [ForeignKey(entity = ChapterEntity::class, parentColumns = ["id"], childColumns = ["chapterId"], onDelete = ForeignKey.CASCADE)], indices = [Index("chapterId")])
data class LearningStepEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(), val chapterId: String, val title: String, val sortOrder: Int = 0, val completed: Boolean = false)

@Entity(tableName = "templates")
data class TemplateEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(), val title: String)

@Entity(tableName = "template_steps", foreignKeys = [ForeignKey(entity = TemplateEntity::class, parentColumns = ["id"], childColumns = ["templateId"], onDelete = ForeignKey.CASCADE)], indices = [Index("templateId")])
data class TemplateStepEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(), val templateId: String, val title: String, val sortOrder: Int = 0)
