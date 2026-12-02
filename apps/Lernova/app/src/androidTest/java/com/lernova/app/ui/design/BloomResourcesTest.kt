package com.lernova.app.ui.design

import android.graphics.Paint
import android.graphics.Typeface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lernova.app.R
import com.lernova.app.domain.CatalogRules
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BloomResourcesTest {
    @Test fun allVectorResourcesAndModuleKeysLoad() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(CatalogRules.icons.toSet(), BloomIcons.moduleKeys)
        assertEquals(R.drawable.bloom_book,BloomIcons.moduleResource("unknown"))
        for ((key,id) in BloomIcons.resources) assertNotNull(key,context.getDrawable(id))
        assertEquals(BloomIcons.resources.size,BloomIcons.resources.values.toSet().size)
    }
    @Test fun bundledFontAndLicenseLoadOffline() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fontBytes = context.resources.openRawResource(R.font.plus_jakarta_sans).use { it.readBytes() }
        assertEquals(176288, fontBytes.size)
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(fontBytes)
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        assertEquals("89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8", digest)
        val font = context.resources.getFont(R.font.plus_jakarta_sans)
        for (weight in listOf(400,500,600,700)) {
            val paint = Paint().apply { typeface=Typeface.create(font,weight,false); textSize=20f }
            for (glyph in listOf("Ä","Ö","Ü","ä","ö","ü","ß","0","9","%")) assertTrue(glyph,paint.hasGlyph(glyph))
            assertTrue(paint.measureText("Lernova")>0f)
        }
        val license=context.assets.open("licenses/plus_jakarta_sans_ofl.txt").bufferedReader().use { it.readText() }
        assertTrue(license.contains("SIL OPEN FONT LICENSE Version 1.1"))
    }
}
