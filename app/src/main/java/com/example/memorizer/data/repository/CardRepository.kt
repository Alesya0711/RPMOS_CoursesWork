package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.CardView

/**
 * Репозиторий для работы с учебными карточками.
 *
 * Выполняет запросы к API и использует кэш для хранения полученных данных.
 */
class CardRepository(context: Context) {

    private val api = RetrofitClient.createCardApi(context)
    private val cache = ResponseCache.get(context)

    /**
     * Получает список карточек выбранной колоды с использованием кэша.
     *
     * @param deckId идентификатор колоды
     * @return список карточек
     */
    suspend fun getCards(deckId: Long): List<CardView> =
        cache.load("cards:deck:$deckId") { fetchGetCards(deckId) }

    /**
     * Выполняет запрос списка карточек колоды к серверу.
     *
     * @param deckId идентификатор колоды
     * @return список карточек
     */
    private suspend fun fetchGetCards(deckId: Long): List<CardView> {
        val response = api.getCards(deckId)

        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        }

        throw Exception(
            response.errorMessage("Не удалось загрузить карточки")
        )
    }

    /**
     * Получает список избранных карточек с использованием кэша.
     *
     * @return список избранных карточек
     */
    suspend fun getFavorites(): List<CardView> =
        cache.load("cards:favorites") { fetchGetFavorites() }

    /**
     * Выполняет запрос избранных карточек к серверу.
     *
     * @return список избранных карточек
     */
    private suspend fun fetchGetFavorites(): List<CardView> {
        val response = api.getFavorites()

        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        }

        throw Exception(
            response.errorMessage("Не удалось загрузить избранное")
        )
    }

    /**
     * Получает список доступных типов карточек с использованием кэша.
     *
     * @return список типов карточек
     */
    suspend fun getCardTypes(): List<CardTypeView> =
        cache.load("cards:types") { fetchGetCardTypes() }

    /**
     * Выполняет запрос типов карточек к серверу.
     *
     * @return список типов карточек
     */
    private suspend fun fetchGetCardTypes(): List<CardTypeView> {
        val response = api.getCardTypes()

        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        }

        throw Exception(
            response.errorMessage("Не удалось загрузить типы карточек")
        )
    }

    /**
     * Создаёт новую карточку в указанной колоде.
     *
     * @param deckId идентификатор колоды
     * @param form данные создаваемой карточки
     * @return созданная карточка
     */
    suspend fun createCard(
        deckId: Long,
        form: CardForm
    ): CardView {
        val response = api.createCard(deckId, form)

        if (response.isSuccessful) {
            return response.body()
                ?: throw Exception("Сервер не вернул созданную карточку")
        }

        throw Exception(
            response.errorMessage("Не удалось создать карточку")
        )
    }

    /**
     * Получает данные карточки по её идентификатору.
     *
     * @param id идентификатор карточки
     * @return данные карточки в форме CardForm
     */
    suspend fun getCard(id: Long): CardForm {
        val response = api.getCard(id)

        if (response.isSuccessful) {
            return response.body()
                ?: throw Exception("Сервер не вернул карточку")
        }

        throw Exception(
            response.errorMessage("Не удалось загрузить карточку")
        )
    }

    /**
     * Обновляет данные существующей карточки.
     *
     * @param id идентификатор карточки
     * @param form новые данные карточки
     * @return обновлённая карточка
     */
    suspend fun updateCard(
        id: Long,
        form: CardForm
    ): CardView {
        val response = api.updateCard(id, form)

        if (response.isSuccessful) {
            return response.body()
                ?: throw Exception("Сервер не вернул обновлённую карточку")
        }

        throw Exception(
            response.errorMessage("Не удалось обновить карточку")
        )
    }

    /**
     * Удаляет карточку по её идентификатору.
     *
     * @param id идентификатор карточки
     */
    suspend fun deleteCard(id: Long) {
        val response = api.deleteCard(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось удалить карточку")
            )
        }
    }

    /**
     * Изменяет статус избранного для указанной карточки.
     *
     * @param id идентификатор карточки
     */
    suspend fun toggleFavorite(id: Long) {
        val response = api.toggleFavorite(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось изменить избранное")
            )
        }
    }
}