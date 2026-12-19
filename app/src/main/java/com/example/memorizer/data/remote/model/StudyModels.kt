package com.example.memorizer.data.remote.model

/**
 * Модель карточки, отображаемой во время учебной сессии.
 *
 * @property cardId идентификатор карточки.
 * @property question вопрос или термин карточки.
 * @property answer ответ или определение карточки.
 * @property typed признак необходимости ввода ответа пользователем.
 * @property deckTitle название колоды, к которой относится карточка.
 * @property number порядковый номер карточки в текущей сессии.
 * @property total общее количество карточек в текущей сессии.
 */
data class StudyCard(
    val cardId: Long,
    val question: String,
    val answer: String?,
    val typed: Boolean,
    val deckTitle: String,
    val number: Int,
    val total: Int
)

/**
 * Результат проверки ответа пользователя на учебную карточку.
 *
 * @property correct признак правильности ответа.
 * @property grade оценка ответа, переданная сервером.
 * @property correctAnswer правильный ответ на карточку.
 * @property nextIntervalText текстовое описание интервала до следующего повторения.
 * @property typed признак того, что ответ вводился пользователем вручную.
 */
data class AnswerResult(
    val correct: Boolean,
    val grade: String,
    val correctAnswer: String,
    val nextIntervalText: String,
    val typed: Boolean
)

/**
 * Итоговая информация о завершённой учебной сессии.
 *
 * @property answered количество карточек, на которые пользователь ответил.
 * @property correct количество правильных ответов.
 * @property xpEarned количество полученного опыта.
 * @property streak текущая серия правильных ответов.
 * @property newAchievements список названий новых достижений пользователя.
 */
data class SessionSummary(
    val answered: Int,
    val correct: Int,
    val xpEarned: Int,
    val streak: Int,
    val newAchievements: List<String>
)

/**
 * Краткая сводка учебной активности пользователя.
 *
 * @property dueCount количество карточек, ожидающих повторения.
 * @property newCount количество новых карточек, доступных для изучения.
 */
data class StudyOverview(
    val dueCount: Long,
    val newCount: Long
)

/**
 * Запрос на отправку ответа пользователя по учебной карточке.
 *
 * @property cardId идентификатор карточки.
 * @property grade оценка ответа пользователя.
 * @property input текст ответа, введённый пользователем.
 */
data class StudyAnswerRequest(
    val cardId: Long,
    val grade: String? = null,
    val input: String? = null
)