package com.lernova.app.domain

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Appearance { SYSTEM, LIGHT, DARK;
    fun dark(systemDark: Boolean): Boolean = when(this) { SYSTEM -> systemDark; LIGHT -> false; DARK -> true }
    companion object { fun parse(value: String?): Appearance = entries.firstOrNull { it.name == value } ?: SYSTEM }
}
data class CatalogRoute(val moduleId: String? = null, val chapterId: String? = null, val archived: Boolean = false) {
    fun normalized() = if (moduleId == null) copy(chapterId = null) else this
}
data class SavedRoute(val tab: String = "overview", val catalog: CatalogRoute = CatalogRoute()) {
    fun normalized() = copy(tab = if (tab in listOf("overview","modules","templates")) tab else "overview", catalog = catalog.normalized())
}
class UiPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("lernova_preferences",Context.MODE_PRIVATE)
    private val mutableAppearance = MutableStateFlow(Appearance.parse(prefs.getString("appearance",null)))
    val appearance = mutableAppearance.asStateFlow()
    fun setAppearance(value: Appearance) {
        prefs.edit().putString("appearance",value.name).apply()
        mutableAppearance.value = value
    }
    fun readRoute(): SavedRoute = SavedRoute(
        prefs.getString("last_tab","overview") ?: "overview",
        CatalogRoute(prefs.getString("last_module",null),prefs.getString("last_chapter",null),prefs.getBoolean("last_archive",false))
    ).normalized()
    fun saveRoute(route: SavedRoute) {
        val r = route.normalized()
        prefs.edit().putString("last_tab",r.tab).putString("last_module",r.catalog.moduleId)
            .putString("last_chapter",r.catalog.chapterId).putBoolean("last_archive",r.catalog.archived).apply()
    }
}
