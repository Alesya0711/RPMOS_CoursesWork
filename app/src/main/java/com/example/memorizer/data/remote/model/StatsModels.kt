package com.example.memorizer.data.remote.model

/**
 * Статистические показатели обучения за отдельный день.
 *
 * @property date дата в строковом формате
 * @property label подпись даты для отображения
 * @property reviews количество повторений карточек
 * @property correct количество правильных ответов
 * @property accuracy точность ответов в процентах
 */
data class DailyStat(
    val date: String,
    val label: String,
    val reviews: Long,
    val correct: Long,
    val accuracy: Int
)

/**
 * Статистика обучения по отдельной колоде.
 *
 * @property deckTitle название колоды
 * @property reviews количество повторений карточек
 * @property correct количество правильных ответов
 * @property accuracy точность ответов в процентах
 */
data class DeckStat(
    val deckTitle: String,
    val reviews: Long,
    val correct: Long,
    val accuracy: Int
)

/**
 * Запись журнала повторений учебных карточек.
 *
 * @property reviewedAt дата и время повторения
 * @property deckTitle название колоды
 * @property question вопрос или термин карточки
 * @property userInput ответ, введённый пользователем
 * @property correct признак правильности ответа
 * @property qualityGrade оценка качества ответа
 */
data class JournalRow(
    val reviewedAt: String,
    val deckTitle: String,
    val question: String,
    val userInput: String?,
    val correct: Boolean,
    val qualityGrade: Int
)

/**
 * Вариант колоды для выбора в фильтрах статистики.
 *
 * @property id идентификатор колоды
 * @property title название колоды
 */
data class DeckOption(
    val id: Long,
    val title: String
)

/**
 * Сводный отчёт о результатах обучения пользователя.
 *
 * Содержит общие показатели, статистику по дням и колодам,
 * журнал повторений и доступные параметры фильтрации.
 *
 * @property from начальная дата отчётного периода
 * @property to конечная дата отчётного периода
 * @property deckId идентификатор выбранной колоды
 * @property deckTitle название выбранной колоды
 * @property tag выбранный тег
 * @property totalReviews общее количество повторений
 * @property correctReviews количество правильных ответов
 * @property accuracy общая точность ответов в процентах
 * @property sessions количество учебных занятий
 * @property activeDays количество дней с учебной активностью
 * @property cardsTotal общее количество карточек
 * @property cardsNew количество новых карточек
 * @property cardsLearning количество карточек на этапе изучения
 * @property cardsReview количество карточек на этапе повторения
 * @property learnedPercent процент изученных карточек
 * @property daily статистика обучения по дням
 * @property byDeck статистика обучения по колодам
 * @property journal журнал повторений
 * @property deckOptions список доступных колод для фильтрации
 * @property tagOptions список доступных тегов для фильтрации
 */
data class StatsReport(
    val from: String,
    val to: String,
    val deckId: Long?,
    val deckTitle: String?,
    val tag: String?,
    val totalReviews: Long,
    val correctReviews: Long,
    val accuracy: Int,
    val sessions: Long,
    val activeDays: Long,
    val cardsTotal: Long,
    val cardsNew: Long,
    val cardsLearning: Long,
    val cardsReview: Long,
    val learnedPercent: Int,
    val daily: List<DailyStat>,
    val byDeck: List<DeckStat>,
    val journal: List<JournalRow>,
    val deckOptions: List<DeckOption>,
    val tagOptions: List<String>
)