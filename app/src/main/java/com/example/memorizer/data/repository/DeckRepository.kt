package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.DeckForm
import com.example.memorizer.data.remote.model.DeckView

/**
 * Репозиторий для работы с учебными колодами.
 *
 * Выполняет запросы к API, получает данные колод и использует кэш
 * для хранения результатов запросов на чтение.
 */
class DeckRepository(context: Context) {

    private val api = RetrofitClient.createDeckApi(context)
    private val cache = ResponseCache.get(context)

    /**
     * Получает список колод текущего пользователя с использованием кэша.
     *
     * @return список личных колод
     */
    suspend fun getMyDecks(): List<DeckView> =
        cache.load("decks:my") { fetchGetMyDecks() }

    /**
     * Загружает список личных колод с сервера.
     *
     * @return список личных колод
     */
    private suspend fun fetchGetMyDecks(): List<DeckView> {
        val response = api.getMyDecks()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось загрузить колоды")
            )
        }

        return response.body()
            ?: throw Exception("Сервер вернул пустой список колод")
    }

    /**
     * Получает список публичных колод с использованием кэша.
     *
     * @return список публичных колод
     */
    suspend fun getPublicDecks(): List<DeckView> =
        cache.load("decks:public") { fetchGetPublicDecks() }

    /**
     * Загружает список публичных колод с сервера.
     *
     * @return список публичных колод
     */
    private suspend fun fetchGetPublicDecks(): List<DeckView> {
        val response = api.getPublicDecks()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось загрузить публичные колоды")
            )
        }

        return response.body()
            ?: throw Exception("Сервер вернул пустой список публичных колод")
    }

    /**
     * Получает информацию о колоде по её идентификатору с использованием кэша.
     *
     * @param id идентификатор колоды
     * @return данные колоды
     */
    suspend fun getDeck(id: Long): DeckView =
        cache.load("deck:$id") { fetchGetDeck(id) }

    /**
     * Загружает информацию о колоде с сервера.
     *
     * @param id идентификатор колоды
     * @return данные колоды
     */
    private suspend fun fetchGetDeck(id: Long): DeckView {
        val response = api.getDeck(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось загрузить колоду")
            )
        }

        return response.body()
            ?: throw Exception("Сервер не вернул данные колоды")
    }

    /**
     * Создаёт новую учебную колоду.
     *
     * @param form данные создаваемой колоды
     * @return созданная колода
     */
    suspend fun createDeck(form: DeckForm): DeckView {
        val response = api.createDeck(form)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось создать колоду")
            )
        }

        return response.body()
            ?: throw Exception("Сервер не вернул созданную колоду")
    }

    /**
     * Обновляет информацию о существующей колоде.
     *
     * @param id идентификатор колоды
     * @param form новые данные колоды
     * @return обновлённая колода
     */
    suspend fun updateDeck(id: Long, form: DeckForm): DeckView {
        val response = api.updateDeck(id, form)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось обновить колоду")
            )
        }

        return response.body()
            ?: throw Exception("Сервер не вернул обновлённую колоду")
    }

    /**
     * Удаляет колоду по её идентификатору.
     *
     * @param id идентификатор колоды
     */
    suspend fun deleteDeck(id: Long) {
        val response = api.deleteDeck(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось удалить колоду")
            )
        }
    }

    /**
     * Оформляет подписку текущего пользователя на публичную колоду.
     *
     * @param id идентификатор колоды
     */
    suspend fun subscribe(id: Long) {
        val response = api.subscribe(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось подписаться на колоду")
            )
        }
    }

    /**
     * Отменяет подписку текущего пользователя на колоду.
     *
     * @param id идентификатор колоды
     */
    suspend fun unsubscribe(id: Long) {
        val response = api.unsubscribe(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorMessage("Не удалось отменить подписку")
            )
        }
    }
}