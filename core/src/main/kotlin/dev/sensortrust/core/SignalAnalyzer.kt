package dev.sensortrust.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Deterministic window-level quality checks. The score is a heuristic index (0..100),
 * not a probability, calibrated confidence, or universal sensor-quality guarantee.
 */
object SignalAnalyzer {
    fun analyze(
        input: List<SensorSample>,
        expectedIntervalMillis: Double = 20.0
    ): ReliabilityAssessment {
        require(expectedIntervalMillis > 0.0 && expectedIntervalMillis.isFinite()) {
            "expectedIntervalMillis must be finite and positive"
        }

        val valid = input.filter { it.timestampNanos >= 0L && it.isFinite() }
        val invalidCount = input.size - valid.size
        val ordered = valid.sortedBy { it.timestampNanos }
        val intervals = ordered.zipWithNext { a, b ->
            (b.timestampNanos - a.timestampNanos) / 1_000_000.0
        }.filter { it > 0.0 && it.isFinite() }

        val median = median(intervals)
        val jitter = if (median != null && intervals.isNotEmpty()) {
            median(intervals.map { abs(it - median) })?.let { it / median * 100.0 }
        } else null
        val gapLimit = max(expectedIntervalMillis * 2.5, (median ?: expectedIntervalMillis) * 2.5)
        val gaps = intervals.count { it > gapLimit }

        val magnitudes = ordered.map { it.magnitude() }
        val mean = magnitudes.average().takeIf { magnitudes.isNotEmpty() }
        val variance = if (mean != null) magnitudes.sumOf { (it - mean) * (it - mean) } / magnitudes.size else null
        val cv = if (mean != null && mean > 1e-9 && variance != null) sqrt(variance) / mean * 100.0 else null
        val maxDelta = magnitudes.zipWithNext { a, b -> abs(b - a) }.maxOrNull()

        val metrics = QualityMetrics(ordered.size, median, jitter, gaps, invalidCount, cv, maxDelta)
        val reasons = mutableListOf<ReasonCode>()
        if (ordered.size < 8) reasons += ReasonCode.INSUFFICIENT_SAMPLES
        if (invalidCount > 0) reasons += ReasonCode.INVALID_TIMESTAMP
        if (gaps > 0) reasons += ReasonCode.LARGE_GAP
        if (jitter != null && jitter > 25.0) reasons += ReasonCode.IRREGULAR_SAMPLING
        if (cv != null && cv > 35.0) reasons += ReasonCode.HIGH_VARIATION
        if (maxDelta != null && mean != null && maxDelta > max(3.0, mean * 0.75)) reasons += ReasonCode.DISCONTINUITY

        var score = 100
        score -= minOf(40, invalidCount * 12)
        score -= minOf(35, gaps * 12)
        score -= when { jitter == null -> 0; jitter > 50 -> 25; jitter > 25 -> 15; jitter > 12 -> 7; else -> 0 }
        score -= when { ordered.size < 8 -> 45; ordered.size < 16 -> 15; else -> 0 }
        score -= when { cv == null -> 0; cv > 60 -> 20; cv > 35 -> 12; else -> 0 }
        score -= if (ReasonCode.DISCONTINUITY in reasons) 10 else 0
        score = score.coerceIn(0, 100)

        val decision = when {
            ordered.size < 4 || invalidCount > input.size / 2 -> Decision.REJECT
            ordered.size < 8 || gaps >= 3 || (jitter != null && jitter > 60) -> Decision.RECOLLECT
            score < 65 -> Decision.PREPROCESS
            else -> Decision.ACCEPT
        }
        if (reasons.isEmpty()) reasons += ReasonCode.HEALTHY_WINDOW
        val explanation = when (decision) {
            Decision.ACCEPT -> "This window passed the current heuristic checks."
            Decision.PREPROCESS -> "Use only after reviewing and applying an explicit preprocessing step."
            Decision.RECOLLECT -> "The window has insufficient or irregular evidence; collect another window."
            Decision.REJECT -> "The window fails minimum validity requirements and should not be consumed."
        }
        return ReliabilityAssessment(score, decision, metrics, reasons, explanation)
    }

    private fun median(values: List<Double>): Double? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 0) (sorted[mid - 1] + sorted[mid]) / 2.0 else sorted[mid]
    }
}
