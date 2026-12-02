package com.lernova.app.data
import androidx.room.Embedded
import androidx.room.Relation

data class ChapterSnapshot(
    @Embedded val chapter: ChapterEntity,
    @Relation(parentColumn = "id", entityColumn = "chapterId")
    val steps: List<LearningStepEntity>
)
data class ModuleSnapshot(
    @Embedded val module: ModuleEntity,
    @Relation(entity = ChapterEntity::class, parentColumn = "id", entityColumn = "moduleId")
    val chapters: List<ChapterSnapshot>
)
