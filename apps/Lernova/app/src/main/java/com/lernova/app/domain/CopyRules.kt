package com.lernova.app.domain

object CopyRules {
    fun name(original: String): String = original.trim().take(112).trimEnd() + " (Kopie)"
}
