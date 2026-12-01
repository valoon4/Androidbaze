package com.lernova.app.domain
import kotlin.math.roundToInt

data class Progress(val completed: Long, val total: Long) {
    init { require(total >= 0 && completed in 0..total) }
    val percent: Int? get() = when {
        total == 0L -> null
        completed == total -> 100
        else -> (completed.toDouble() / total * 100).roundToInt().coerceIn(0, 99)
    }
    val isComplete: Boolean get() = total > 0 && completed == total
    companion object {
        fun aggregate(values: Iterable<Progress>): Progress =
            values.fold(Progress(0, 0)) { a, b -> Progress(Math.addExact(a.completed, b.completed), Math.addExact(a.total, b.total)) }
    }
}
