
package com.example.memorizer

// Три варианта оценки ответа
enum class ReviewRating(val score: Int) {
    FORGOT(0),
    DIFFICULT(3),
    REMEMBERED(5)
}

// История одного ответа пользователя
data class ReviewRecord(
    val rating: ReviewRating,
    val reviewedAt: Long = System.currentTimeMillis()
)

// Результат расчёта следующего повторения
data class RepetitionResult(
    val intervalMinutes: Long,
    val successRate: Double,
    val adaptationCoefficient: Double
)

// Адаптивный алгоритм интервального повторения
object RepetitionAlgorithm {

    private const val FIRST_INTERVAL = 30L
    private const val SECOND_INTERVAL = 1440L
    private const val MIN_INTERVAL = 30L
    private const val MAX_INTERVAL = 43200L

    // Нормализация оценки от 0 до 1
    private fun normalizeScore(rating: ReviewRating): Double {
        return rating.score / 5.0
    }

    // Расчёт успешности запоминания по истории ответов
    fun calculateSuccessRate(
        history: List<ReviewRecord>
    ): Double {

        if (history.isEmpty()) return 0.0

        var weightedSum = 0.0
        var weightSum = 0.0

        history.forEachIndexed { index, record ->
            val weight = (index + 1).toDouble()

            weightedSum += weight * normalizeScore(record.rating)
            weightSum += weight
        }

        return weightedSum / weightSum
    }

    // Расчёт коэффициента адаптации
    fun calculateAdaptationCoefficient(
        successRate: Double
    ): Double {
        return 0.85 + 0.3 * successRate
    }

    // Расчёт интервала до следующего повторения
    fun calculateNextInterval(
        history: List<ReviewRecord>,
        rating: ReviewRating,
        previousIntervalMinutes: Long
    ): RepetitionResult {

        val updatedHistory = history + ReviewRecord(rating)

        val successRate = calculateSuccessRate(updatedHistory)

        val coefficient =
            calculateAdaptationCoefficient(successRate)

        val baseInterval = when (history.size) {

            // Первое повторение через 30 минут
            0 -> FIRST_INTERVAL

            // Второе повторение через сутки,
            // если пользователь вспомнил материал
            1 -> {
                if (rating == ReviewRating.FORGOT) {
                    FIRST_INTERVAL
                } else {
                    SECOND_INTERVAL
                }
            }

            // Последующие повторения
            else -> {
                when (rating) {

                    ReviewRating.FORGOT -> FIRST_INTERVAL

                    ReviewRating.DIFFICULT ->
                        (previousIntervalMinutes * 1.2).toLong()

                    ReviewRating.REMEMBERED ->
                        (previousIntervalMinutes * 1.5).toLong()
                }
            }
        }

        val adaptedInterval = if (
            history.size < 2 ||
            rating == ReviewRating.FORGOT
        ) {
            baseInterval
        } else {
            (baseInterval * coefficient).toLong()
        }

        val finalInterval = adaptedInterval.coerceIn(
            MIN_INTERVAL,
            MAX_INTERVAL
        )

        return RepetitionResult(
            intervalMinutes = finalInterval,
            successRate = successRate,
            adaptationCoefficient = coefficient
        )
    }
}
