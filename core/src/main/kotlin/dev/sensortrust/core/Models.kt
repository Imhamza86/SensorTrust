package dev.sensortrust.core

enum class SensorKind { ACCELEROMETER, GYROSCOPE }
enum class Decision { ACCEPT, PREPROCESS, RECOLLECT, REJECT }
enum class ReasonCode {
    INSUFFICIENT_SAMPLES, INVALID_TIMESTAMP, LARGE_GAP, IRREGULAR_SAMPLING,
    HIGH_VARIATION, DISCONTINUITY, HEALTHY_WINDOW
}

data class SensorSample(
    val timestampNanos: Long,
    val x: Double,
    val y: Double,
    val z: Double
) {
    fun isFinite(): Boolean = x.isFinite() && y.isFinite() && z.isFinite()
    fun magnitude(): Double = kotlin.math.sqrt(x * x + y * y + z * z)
}

data class QualityMetrics(
    val sampleCount: Int,
    val medianIntervalMillis: Double?,
    val intervalJitterPercent: Double?,
    val largeGapCount: Int,
    val invalidSampleCount: Int,
    val magnitudeCoefficientOfVariation: Double?,
    val maxAdjacentMagnitudeDelta: Double?
)

data class ReliabilityAssessment(
    val score: Int,
    val decision: Decision,
    val metrics: QualityMetrics,
    val reasons: List<ReasonCode>,
    val explanation: String
)
