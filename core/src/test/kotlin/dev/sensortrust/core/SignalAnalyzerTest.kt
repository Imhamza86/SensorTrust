package dev.sensortrust.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SignalAnalyzerTest {
    private fun samples(count: Int, stepMs: Long = 20L) = (0 until count).map {
        SensorSample(it * stepMs * 1_000_000L, 0.1, 0.2, 9.8)
    }

    @Test fun regularWindowIsAccepted() {
        val result = SignalAnalyzer.analyze(samples(40))
        assertEquals(Decision.ACCEPT, result.decision)
        assertEquals(100, result.score)
        assertTrue(result.metrics.medianIntervalMillis!! > 19.9)
    }

    @Test fun tooFewSamplesRequiresRecollection() {
        assertEquals(Decision.RECOLLECT, SignalAnalyzer.analyze(samples(6)).decision)
    }

    @Test fun repeatedTimestampsAreNotCountedAsIntervals() {
        val data = samples(12).toMutableList()
        data[5] = data[4]
        val result = SignalAnalyzer.analyze(data)
        assertTrue(result.metrics.medianIntervalMillis != null)
    }

    @Test fun largeGapsReduceQuality() {
        val data = (0 until 20).map {
            val t = if (it < 10) it * 20L else 500L + (it - 10) * 20L
            SensorSample(t * 1_000_000L, 0.1, 0.2, 9.8)
        }
        val result = SignalAnalyzer.analyze(data)
        assertTrue(result.metrics.largeGapCount > 0)
        assertTrue(result.score < 100)
    }

    @Test fun nonFiniteSamplesAreExcluded() {
        val data = samples(12) + SensorSample(300_000_000L, Double.NaN, 0.0, 0.0)
        assertEquals(1, SignalAnalyzer.analyze(data).metrics.invalidSampleCount)
    }
}
