package com.example.mustacho

import kotlin.math.pow
import kotlin.math.roundToInt

data class WeightEntry(
    val id: Long = 0L,
    val weightKg: Double,
    val timestampMillis: Long
)

data class WeightStats(
    val count: Int,
    val latestWeightKg: Double?,
    val bmi: Double?,
    val minWeightKg: Double?,
    val maxWeightKg: Double?,
    val meanWeightKg: Double?,
    val medianWeightKg: Double?,
    val modeRoundedKg: Double?,
    val targetWeightAtBmi22: Double?
)

object WeightCalculator {

    fun calculateBmi(weightKg: Double, heightCm: Double): Double? {
        if (weightKg <= 0.0 || heightCm <= 0.0) return null
        val heightMeters = heightCm / 100.0
        return weightKg / heightMeters.pow(2)
    }

    fun weightForTargetBmi(targetBmi: Double, heightCm: Double): Double? {
        if (targetBmi <= 0.0 || heightCm <= 0.0) return null
        val heightMeters = heightCm / 100.0
        return targetBmi * heightMeters.pow(2)
    }

    fun calculateMedian(values: List<Double>): Double? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[mid]
        } else {
            (sorted[mid - 1] + sorted[mid]) / 2.0
        }
    }

    fun calculateModeRoundedToTenth(values: List<Double>): Double? {
        if (values.isEmpty()) return null
        val grouped = values.groupingBy { (it * 10.0).roundToInt() / 10.0 }.eachCount()
        val maxFreq = grouped.values.maxOrNull() ?: return null
        if (maxFreq <= 1) return null
        return grouped.filterValues { it == maxFreq }.keys.maxOrNull()
    }

    fun computeStats(entries: List<WeightEntry>, heightCm: Double?): WeightStats {
        if (entries.isEmpty()) {
            return WeightStats(
                count = 0,
                latestWeightKg = null,
                bmi = null,
                minWeightKg = null,
                maxWeightKg = null,
                meanWeightKg = null,
                medianWeightKg = null,
                modeRoundedKg = null,
                targetWeightAtBmi22 = heightCm?.let { weightForTargetBmi(22.0, it) }
            )
        }

        val sortedByTime = entries.sortedBy { it.timestampMillis }
        val weights = sortedByTime.map { it.weightKg }
        val latest = sortedByTime.last().weightKg

        return WeightStats(
            count = entries.size,
            latestWeightKg = latest,
            bmi = heightCm?.let { calculateBmi(latest, it) },
            minWeightKg = weights.minOrNull(),
            maxWeightKg = weights.maxOrNull(),
            meanWeightKg = weights.average(),
            medianWeightKg = calculateMedian(weights),
            modeRoundedKg = calculateModeRoundedToTenth(weights),
            targetWeightAtBmi22 = heightCm?.let { weightForTargetBmi(22.0, it) }
        )
    }
}
