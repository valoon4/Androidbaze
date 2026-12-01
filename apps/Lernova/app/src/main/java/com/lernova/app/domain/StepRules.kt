package com.lernova.app.domain

object StepRules {
    const val MAX_LENGTH = 500
    fun title(value: String): String = value.trim().also {
        require(it.isNotEmpty()) { "Bitte einen Lernschritt eingeben." }
        require(it.length <= MAX_LENGTH) { "Maximal 500 Zeichen." }
    }
}
