package com.lernova.app.domain

import com.lernova.app.data.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.ByteArrayOutputStream

data class BackupData(
    val modules: List<ModuleEntity>, val chapters: List<ChapterEntity>,
    val steps: List<LearningStepEntity>, val templates: List<TemplateEntity>,
    val templateSteps: List<TemplateStepEntity>,
    val appearance: Appearance = Appearance.SYSTEM, val defaultTemplateId: String? = null
)

object BackupRules {
    const val MAX_BYTES = 16 * 1024 * 1024
    const val MAX_ROWS = 100_000
    fun validate(data: BackupData): BackupData {
        require(listOf(data.modules.size,data.chapters.size,data.steps.size,data.templates.size,data.templateSteps.size).sumOf { it.toLong() } <= MAX_ROWS) { "Zu viele Einträge." }
        fun ids(values: List<String>): Set<String> {
            require(values.all { it.isNotBlank() && it.length <= 128 })
            return values.toSet().also { require(it.size == values.size) { "Doppelte ID." } }
        }
        val modules=ids(data.modules.map { it.id }); val chapters=ids(data.chapters.map { it.id }); ids(data.steps.map { it.id })
        val templates=ids(data.templates.map { it.id }); ids(data.templateSteps.map { it.id })
        fun order(value: Int) { require(value in 0..Int.MAX_VALUE-1) }
        data.modules.forEach { CatalogRules.title(it.name); require(it.colorKey in CatalogRules.colors && it.iconKey in CatalogRules.icons); order(it.sortOrder) }
        data.chapters.forEach { require(it.moduleId in modules); CatalogRules.title(it.title); order(it.sortOrder) }
        data.steps.forEach { require(it.chapterId in chapters); StepRules.title(it.title); order(it.sortOrder) }
        data.templates.forEach { CatalogRules.title(it.title) }
        data.templateSteps.forEach { require(it.templateId in templates); StepRules.title(it.title); order(it.sortOrder) }
        require(data.templateSteps.groupingBy { it.templateId }.eachCount().values.all { it <= TemplateRules.MAX_LINES })
        require(data.defaultTemplateId == null || data.defaultTemplateId in templates && data.templateSteps.any { it.templateId == data.defaultTemplateId })
        return data
    }
    fun readBounded(input: InputStream): ByteArray {
        val out=ByteArrayOutputStream()
        val buffer=ByteArray(8192)
        while(true) {
            val n=input.read(buffer)
            if(n<0) break
            require(out.size().toLong()+n<=MAX_BYTES) { "Sicherung zu groß." }
            out.write(buffer,0,n)
        }
        return out.toByteArray()
    }
}
object BackupCodec {
    // Android JSONObject accepts several nonstandard forms. Reject ambiguous input
    // and excessive nesting before constructing the object tree.
    private fun strictJson(text: String) {
        android.util.JsonReader(java.io.StringReader(text)).use { reader ->
            reader.isLenient = false
            fun visit(depth: Int) {
                require(depth <= 8) { "Sicherung zu tief verschachtelt." }
                when (reader.peek()) {
                    android.util.JsonToken.BEGIN_OBJECT -> {
                        reader.beginObject()
                        val keys = mutableSetOf<String>()
                        while (reader.hasNext()) {
                            require(keys.size < 32 && keys.add(reader.nextName())) { "Mehrdeutige Sicherung." }
                            visit(depth+1)
                        }
                        reader.endObject()
                    }
                    android.util.JsonToken.BEGIN_ARRAY -> {
                        reader.beginArray()
                        var count = 0
                        while (reader.hasNext()) {
                            require(++count <= BackupRules.MAX_ROWS)
                            visit(depth+1)
                        }
                        reader.endArray()
                    }
                    android.util.JsonToken.STRING, android.util.JsonToken.NUMBER -> reader.nextString()
                    android.util.JsonToken.BOOLEAN -> reader.nextBoolean()
                    android.util.JsonToken.NULL -> reader.nextNull()
                    else -> throw IllegalArgumentException("Ungültiges JSON.")
                }
            }
            visit(0)
            require(reader.peek() == android.util.JsonToken.END_DOCUMENT)
        }
    }

    private fun obj(vararg pairs: Pair<String,Any?>) = JSONObject().apply { pairs.forEach { (k,v) -> put(k,v ?: JSONObject.NULL) } }
    private fun <T> array(list: List<T>, encode: (T)->JSONObject) = JSONArray().apply { list.forEach { put(encode(it)) } }
    private fun JSONObject.string(key: String) = get(key).let { require(it is String); it }
    private fun JSONObject.bool(key: String) = get(key).let { require(it is Boolean); it }
    private fun JSONObject.integer(key: String): Int = get(key).let { require(it is Int || it is Long); (it as Number).toLong().also { n -> require(n in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) }.toInt() }
    private fun <T> JSONObject.rows(key: String, decode: (JSONObject)->T): List<T> {
        val a=getJSONArray(key); require(a.length()<=BackupRules.MAX_ROWS)
        return List(a.length()) { decode(a.getJSONObject(it)) }
    }
    fun encode(data: BackupData): ByteArray {
        BackupRules.validate(data)
        return obj("format" to "lernova-backup","version" to 1,
            "modules" to array(data.modules) { obj("id" to it.id,"name" to it.name,"color" to it.colorKey,"icon" to it.iconKey,"order" to it.sortOrder,"archived" to it.archived) },
            "chapters" to array(data.chapters) { obj("id" to it.id,"moduleId" to it.moduleId,"title" to it.title,"order" to it.sortOrder) },
            "steps" to array(data.steps) { obj("id" to it.id,"chapterId" to it.chapterId,"title" to it.title,"order" to it.sortOrder,"completed" to it.completed) },
            "templates" to array(data.templates) { obj("id" to it.id,"title" to it.title) },
            "templateSteps" to array(data.templateSteps) { obj("id" to it.id,"templateId" to it.templateId,"title" to it.title,"order" to it.sortOrder) },
            "appearance" to data.appearance.name,"defaultTemplateId" to data.defaultTemplateId
        ).toString().toByteArray(Charsets.UTF_8).also { require(it.size<=BackupRules.MAX_BYTES) }
    }
    fun decode(bytes: ByteArray): BackupData {
        require(bytes.size in 1..BackupRules.MAX_BYTES)
        val text=Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        strictJson(text)
        val tokener=org.json.JSONTokener(text)
        val root=tokener.nextValue() as JSONObject
        require(tokener.nextClean() == 0.toChar())
        require(root.string("format")=="lernova-backup" && root.integer("version")==1) { "Unbekanntes Sicherungsformat." }
        require(root.has("defaultTemplateId"))
        return BackupRules.validate(BackupData(
            root.rows("modules") { ModuleEntity(it.string("id"),it.string("name"),it.string("color"),it.string("icon"),it.integer("order"),it.bool("archived")) },
            root.rows("chapters") { ChapterEntity(it.string("id"),it.string("moduleId"),it.string("title"),it.integer("order")) },
            root.rows("steps") { LearningStepEntity(it.string("id"),it.string("chapterId"),it.string("title"),it.integer("order"),it.bool("completed")) },
            root.rows("templates") { TemplateEntity(it.string("id"),it.string("title")) },
            root.rows("templateSteps") { TemplateStepEntity(it.string("id"),it.string("templateId"),it.string("title"),it.integer("order")) },
            Appearance.valueOf(root.string("appearance")),if(root.isNull("defaultTemplateId")) null else root.string("defaultTemplateId")
        ))
    }
}
