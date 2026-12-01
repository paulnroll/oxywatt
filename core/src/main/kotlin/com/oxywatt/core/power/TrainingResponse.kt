package com.oxywatt.core.power

import kotlin.math.abs
import kotlin.math.sqrt

enum class TrainingResponseReason {
    COVERAGE,
    STABILITY,
    LIMIT,
}

data class TrainingResponseResult(val bpm: Double, val watts: Double)

/** Incremental descriptive screen of paired, one-second workload observations. */
class TrainingResponse {
    private data class Bin(val second: Long, val watts: Double?, val bpm: Double?)

    private val bins = ArrayDeque<Bin>()
    private var firstSecond: Long? = null
    private var origin = 0L
    private var segment: Long? = null
    private var previous = 0L
    private var covered = false
    private var limited = false

    var result: TrainingResponseResult? = null
        private set

    val reason: TrainingResponseReason
        get() =
            when {
                limited -> TrainingResponseReason.LIMIT
                covered -> TrainingResponseReason.STABILITY
                else -> TrainingResponseReason.COVERAGE
            }

    fun accept(segment: Long, second: Long, watts: Double?, bpm: Double?) {
        val first = firstSecond ?: second.also { firstSecond = it }
        if (second - first >= 21_600) {
            limit()
            return
        }
        if (limited || result != null) return
        if (this.segment != segment || second - previous > 5) {
            this.segment = segment
            bins.clear()
            origin = second
        }
        previous = second
        if (watts != null && bpm != null) bins.addLast(Bin(second, watts, bpm))
        while (bins.firstOrNull()?.let { it.second < second - 304 } == true) bins.removeFirst()
        // Evaluate each grid-aligned window once, even if its final second is absent.
        val end = origin + ((second - origin + 1) / 30) * 30 - 1
        if (end < origin + 299 || second - end >= 5 || end == lastEnd) return
        lastEnd = end
        val start = end - 299
        val lead = bins.filter { it.second in start until start + 120 }
        val block = bins.filter { it.second in (start + 120)..end }
        if (lead.size < 108 || block.size < 162) return
        covered = true
        if (abs(lead.mapNotNull { it.watts }.average() - 150) > 10) return
        val mean = block.mapNotNull { it.watts }.average()
        if (abs(mean - 150) > 3) return
        val variance = block.sumOf { (it.watts!! - mean) * (it.watts - mean) } / block.size
        if (sqrt(variance) / mean > 0.18) return
        val heart = block.mapNotNull { it.bpm }
        val split = heart.size / 2
        if (abs(heart.take(split).average() - heart.drop(split).average()) > 5) return
        result = TrainingResponseResult(heart.average(), mean)
    }

    private var lastEnd = Long.MIN_VALUE

    fun limit() {
        limited = true
        result = null
    }
}
