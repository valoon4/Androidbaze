package com.lernova.app.domain
import com.lernova.app.data.*
import org.junit.Assert.*
import org.junit.Test
class BackupRulesTest {
    private val module=ModuleEntity(id="m",name="Modul")
    private val chapter=ChapterEntity(id="c",moduleId="m",title="Kapitel")
    private val step=LearningStepEntity(id="s",chapterId="c",title="Lesen",completed=true)
    private val data=BackupData(listOf(module),listOf(chapter),listOf(step),emptyList(),emptyList())
    @Test fun validHierarchy() {assertEquals(data,BackupRules.validate(data))}
    @Test(expected=IllegalArgumentException::class) fun orphanRejected(){BackupRules.validate(data.copy(modules=emptyList()))}
    @Test(expected=IllegalArgumentException::class) fun duplicateIdRejected(){BackupRules.validate(data.copy(steps=listOf(step,step)))}
    @Test(expected=IllegalArgumentException::class) fun invalidDefaultRejected(){BackupRules.validate(data.copy(defaultTemplateId="missing"))}
    @Test(expected=IllegalArgumentException::class) fun invalidColorRejected(){BackupRules.validate(data.copy(modules=listOf(module.copy(colorKey="wrong"))))}
    @Test(expected=IllegalArgumentException::class) fun invalidOrderRejected(){BackupRules.validate(data.copy(chapters=listOf(chapter.copy(sortOrder=-1))))}
    @Test fun emptyBackupValid(){BackupRules.validate(BackupData(emptyList(),emptyList(),emptyList(),emptyList(),emptyList()))}
}
