package com.lernova.app.ui.design

import com.lernova.app.domain.Dashboard
import com.lernova.app.domain.DashboardRules

internal data class BloomRingArc(
    val moduleId: String,
    val colorKey: String,
    val startDegrees: Float,
    val totalSweepDegrees: Float,
    val completedSweepDegrees: Float
)

/** Each planned module owns its full proportional arc even at zero completion.
 * Completed steps fill the arc from its start. No gaps or minimum arc length.
 */
internal fun bloomRingArcs(data: Dashboard): List<BloomRingArc> =
    DashboardRules.segments(data).map { segment ->
        BloomRingArc(segment.moduleId, segment.colorKey,
            -90f + (segment.start * 360.0).toFloat(),
            (segment.size * 360.0).toFloat(),
            (segment.completedSize * 360.0).toFloat())
    }
