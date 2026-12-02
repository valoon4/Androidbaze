package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class UiPreferencesRulesTest {
    @Test fun systemFollowsDevice() { assertTrue(Appearance.SYSTEM.dark(true)); assertFalse(Appearance.SYSTEM.dark(false)) }
    @Test fun explicitOverridesDevice() { assertTrue(Appearance.DARK.dark(false)); assertFalse(Appearance.LIGHT.dark(true)) }
    @Test fun invalidSettingsFallback() { assertEquals(Appearance.SYSTEM,Appearance.parse("unknown")); assertEquals("overview",SavedRoute("unknown").normalized().tab) }
    @Test fun orphanChapterRemoved() { assertNull(CatalogRoute(chapterId="orphan").normalized().chapterId) }
    @Test fun validRouteRetained() { val route=SavedRoute("modules",CatalogRoute("m","c",true)); assertEquals(route,route.normalized()) }
}
