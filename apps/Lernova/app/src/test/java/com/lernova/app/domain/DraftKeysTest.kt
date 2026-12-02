package com.lernova.app.domain
import org.junit.Assert.*
import org.junit.Test
class DraftKeysTest {
    @Test fun distinctTargets() { assertNotEquals(DraftKeys.editor("step","a","b"),DraftKeys.editor("step","b","a")) }
    @Test fun distinctEditorKinds() { assertNotEquals(DraftKeys.editor("chapter","a",null),DraftKeys.editor("step","a",null)) }
    @Test fun delimitersCannotCollide() { assertNotEquals(DraftKeys.editor("x","a:b","c"),DraftKeys.editor("x","a","b:c")) }
}
