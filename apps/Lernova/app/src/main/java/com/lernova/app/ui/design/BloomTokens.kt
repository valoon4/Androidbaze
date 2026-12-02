package com.lernova.app.ui.design

import kotlin.math.pow

/** sRGB semantic tokens; persisted module keys are not changed. */
internal data class BloomColors(
    val background: Long,
    val surface: Long,
    val surfaceSubtle: Long,
    val surfaceRaised: Long,
    val text: Long,
    val muted: Long,
    val primary: Long,
    val onPrimary: Long,
    val selected: Long,
    val onSelected: Long,
    val outline: Long,
    val track: Long,
    val error: Long,
    val onError: Long,
    val success: Long,
    val warning: Long
)
internal data class ModuleAccent(val brand: Long, val lightTile: Long, val lightInk: Long, val darkInk: Long, val lightOpen: Long, val darkOpen: Long) {
    fun tile(dark: Boolean) = if (dark) BloomTokens.dark.surfaceRaised else lightTile
    fun ink(dark: Boolean) = if (dark) darkInk else lightInk
    // Keep the hue, use accessible foreground tones for the actual progress stroke.
    fun progress(dark: Boolean) = ink(dark)
    // The muted arc keeps the module's hue visible even with no completed steps.
    fun ringOpen(dark: Boolean) = if (dark) darkOpen else lightOpen
}
internal object BloomTokens {
    val light = BloomColors(
        background = 0xFFF8F7FFL,
        surface = 0xFFFFFFFFL,
        surfaceSubtle = 0xFFF1EFF9L,
        surfaceRaised = 0xFFFFFFFFL,
        text = 0xFF25243AL,
        muted = 0xFF656575L,
        primary = 0xFF5140ADL,
        onPrimary = 0xFFFFFFFFL,
        selected = 0xFFEEE8FFL,
        onSelected = 0xFF5140ADL,
        outline = 0xFF777786L,
        track = 0xFFE4E2EBL,
        error = 0xFFA32638L,
        onError = 0xFFFFFFFFL,
        success = 0xFF17685DL,
        warning = 0xFF754715L
    )
    val dark = BloomColors(
        background = 0xFF171724L,
        surface = 0xFF232336L,
        surfaceSubtle = 0xFF1D1D30L,
        surfaceRaised = 0xFF2C2B40L,
        text = 0xFFF6F4FFL,
        muted = 0xFFBEBBD0L,
        primary = 0xFFC9B9FFL,
        onPrimary = 0xFF241940L,
        selected = 0xFF3C315BL,
        onSelected = 0xFFE9DEFFL,
        outline = 0xFFA7A2B9L,
        track = 0xFF414252L,
        error = 0xFFFFB4B9L,
        onError = 0xFF4B0916L,
        success = 0xFF86D9C6L,
        warning = 0xFFFFD09AL
    )
    val moduleAccents = linkedMapOf(
        "lavender" to ModuleAccent(0xFF8873DCL, 0xFFEAE5FCL, 0xFF5940A4L, 0xFFC9B9FFL, 0xFFD9D1F1L, 0xFF5B567AL),
        "mint" to ModuleAccent(0xFF299F90L, 0xFFDDF4EEL, 0xFF17685DL, 0xFF86D9C6L, 0xFFC5E3DDL, 0xFF456167L),
        "apricot" to ModuleAccent(0xFFD28C41L, 0xFFFFF0DAL, 0xFF754715L, 0xFFFFD09AL, 0xFFEEDCC2L, 0xFF6E5E58L),
        "rose" to ModuleAccent(0xFFC96C97L, 0xFFFCE4EFL, 0xFF903A67L, 0xFFF5B0D5L, 0xFFEFD0DFL, 0xFF6A536CL),
        "sky" to ModuleAccent(0xFF5389CFL, 0xFFE2EDFFL, 0xFF2B5797L, 0xFFA5C8FFL, 0xFFCCDBF3L, 0xFF4F5B7AL),
        "coral" to ModuleAccent(0xFFD97569L, 0xFFFFE6E2L, 0xFF9A4037L, 0xFFFFB4AAL, 0xFFF3D2CDL, 0xFF6E545DL),
        "sage" to ModuleAccent(0xFF73965DL, 0xFFE9F1DFL, 0xFF3C642DL, 0xFFC1E5A4L, 0xFFD4E0CAL, 0xFF59655BL),
        "ocean" to ModuleAccent(0xFF398CA9L, 0xFFDFEFF6L, 0xFF246078L, 0xFF93D6EFL, 0xFFC9DEE7L, 0xFF496075L),
        "lilac" to ModuleAccent(0xFFA16AB8L, 0xFFF1E3F8L, 0xFF75428EL, 0xFFE3B8F4L, 0xFFE2D0EBL, 0xFF645677L),
        "honey" to ModuleAccent(0xFFB99A38L, 0xFFFFF4CEL, 0xFF735817L, 0xFFF7DB83L, 0xFFEEE1B8L, 0xFF6B6250L),
        "indigo" to ModuleAccent(0xFF626FB7L, 0xFFE4E7FAL, 0xFF414B96L, 0xFFB7C3FFL, 0xFFD0D4EEL, 0xFF55597AL),
        "slate" to ModuleAccent(0xFF718096L, 0xFFE6EBF2L, 0xFF46566DL, 0xFFC2D0E3L, 0xFFD3D9E2L, 0xFF595E71L)
    )
    fun module(key: String) = moduleAccents[key] ?: moduleAccents.getValue("lavender")
    fun colors(darkMode: Boolean) = if (darkMode) dark else light
    const val screenInset = 16
    const val cardRadius = 20
    const val controlRadius = 14
    const val tileSize = 48
    const val glyphSize = 24
    const val navRadius = 18
    const val cardGap = 12
    const val touchTarget = 48
    const val fabSize = 56
    const val listFabReserve = 88
    const val progressMotionMs = 200
    fun contrast(a: Long, b: Long): Double {
        fun luminance(value: Long): Double {
            fun channel(shift: Int): Double {
                val x = ((value shr shift) and 255L).toDouble() / 255.0
                return if (x <= 0.04045) x / 12.92 else ((x + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
        }
        val l = luminance(a); val r = luminance(b)
        return (maxOf(l, r) + 0.05) / (minOf(l, r) + 0.05)
    }
}
