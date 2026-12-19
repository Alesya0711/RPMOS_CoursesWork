package com.example.memorizer.data.remote.model

/**
 * Модель учебной карточки для отображения в приложении.
 *
 * @property id идентификатор карточки
 * @property deckId идентификатор колоды
 * @property deckTitle название колоды
 * @property question вопрос или термин
 * @property answer ответ или определение
 * @property expectedAnswer ожидаемый ответ для проверки
 * @property typeName название типа карточки
 * @property typed признак необходимости ввода ответа
 * @property tags список тегов карточки
 * @property favorite признак добавления карточки в избранное
 */
data class CardView(
    val id: Long,
    val deckId: Long,
    val deckTitle: String,
    val question: String,
    val answer: String,
    val expectedAnswer: String?,
    val typeName: String,
    val typed: Boolean,
    val tags: List<String>,
    val favorite: Boolean
)

/**
 * Данные для создания или обновления учебной карточки.
 *
 * @property cardTypeId идентификатор типа карточки
 * @property question текст вопроса или термина
 * @property answer текст ответа или определения
 * @property expectedAnswer ожидаемый ответ для проверки
 * @property tags строка с тегами карточки
 * @property deckId идентификатор колоды
 */
data class CardForm(
    val cardTypeId: Long,
    val question: String,
    val answer: String,
    val expectedAnswer: String?,
    val tags: String?,
    val deckId: Long?
)

/**
 * Информация о типе учебной карточки.
 *
 * @property id идентификатор типа
 * @property name название типа карточки
 * @property usage количество карточек данного типа
 * @property protectedType признак защищённого системного типа
 */
data class CardTypeView(
    val id: Long,
    val name: String,
    val usage: Int,
    val protectedType: Boolean
)