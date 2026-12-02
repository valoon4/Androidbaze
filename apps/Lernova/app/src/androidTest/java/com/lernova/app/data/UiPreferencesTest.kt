package com.lernova.app.data
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.domain.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class UiPreferencesTest {
    @Test fun appearanceAndRoutePersist() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val prefs=UiPreferences(context)
        val oldAppearance=prefs.appearance.value
        val oldRoute=prefs.readRoute()
        try {
            prefs.setAppearance(Appearance.DARK)
            val route=SavedRoute("modules",CatalogRoute("module","chapter",true))
            prefs.saveRoute(route)
            val reopened=UiPreferences(context)
            assertEquals(Appearance.DARK,reopened.appearance.value)
            assertEquals(route,reopened.readRoute())
            reopened.setAppearance(Appearance.LIGHT)
            assertEquals(Appearance.LIGHT,UiPreferences(context).appearance.value)
        } finally { prefs.setAppearance(oldAppearance); prefs.saveRoute(oldRoute) }
    }
}
