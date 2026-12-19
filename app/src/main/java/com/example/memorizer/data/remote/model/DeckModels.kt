package com.example.memorizer.data.remote.model

/**
 * Модель учебной колоды для отображения в приложении.
 *
 * @property id идентификатор колоды
 * @property title название колоды
 * @property description описание колоды
 * @property publicDeck признак публичной доступности колоды
 * @property systemDeck признак системной колоды
 * @property ownerName имя владельца колоды
 * @property owned признак принадлежности колоды текущему пользователю
 * @property subscribed признак подписки текущего пользователя на колоду
 * @property cardCount количество карточек в колоде
 */
data class DeckView(
    val id: Long,
    val title: String,
    val description: String?,
    val publicDeck: Boolean,
    val systemDeck: Boolean,
    val ownerName: String?,
    val owned: Boolean,
    val subscribed: Boolean,
    val cardCount: Int
)

/**
 * Данные для создания или обновления учебной колоды.
 *
 * @property title название колоды
 * @property description описание колоды
 * @property publicDeck признак публичной доступности колоды
 * @property systemDeck признак системной колоды
 */
data class DeckForm(
    val title: String,
    val description: String?,
    val publicDeck: Boolean,
    val systemDeck: Boolean
)