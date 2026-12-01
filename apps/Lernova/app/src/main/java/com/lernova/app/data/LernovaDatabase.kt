package com.lernova.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ModuleEntity::class, ChapterEntity::class, LearningStepEntity::class, TemplateEntity::class, TemplateStepEntity::class], version = 1, exportSchema = true)
abstract class LernovaDatabase : RoomDatabase() {
    abstract fun dao(): LernovaDao
    companion object {
        fun open(context: Context): LernovaDatabase =
            Room.databaseBuilder(context.applicationContext, LernovaDatabase::class.java, "lernova.db").build()
    }
}
