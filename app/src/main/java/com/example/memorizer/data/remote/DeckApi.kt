package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.DeckForm
import com.example.memorizer.data.remote.model.DeckView
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * API для управления учебными колодами.
 */
interface DeckApi {

    /**
     * Получает список собственных колод пользователя.
     *
     * @return список колод.
     */
    @GET("api/decks")
    suspend fun getMyDecks(): Response<List<DeckView>>

    /**
     * Получает список публичных колод.
     *
     * @return список публичных колод.
     */
    @GET("api/decks/public")
    suspend fun getPublicDecks(): Response<List<DeckView>>

    /**
     * Получает информацию о выбранной колоде.
     *
     * @param id идентификатор колоды.
     * @return данные колоды.
     */
    @GET("api/decks/{id}")
    suspend fun getDeck(
        @Path("id") id: Long
    ): Response<DeckView>

    /**
     * Создаёт новую учебную колоду.
     *
     * @param request данные создаваемой колоды.
     * @return созданная колода.
     */
    @POST("api/decks")
    suspend fun createDeck(
        @Body request: DeckForm
    ): Response<DeckView>

    /**
     * Обновляет данные существующей колоды.
     *
     * @param id идентификатор колоды.
     * @param request новые данные колоды.
     * @return обновлённая колода.
     */
    @PUT("api/decks/{id}")
    suspend fun updateDeck(
        @Path("id") id: Long,
        @Body request: DeckForm
    ): Response<DeckView>

    /**
     * Удаляет выбранную колоду.
     *
     * @param id идентификатор колоды.
     * @return результат операции.
     */
    @DELETE("api/decks/{id}")
    suspend fun deleteDeck(
        @Path("id") id: Long
    ): Response<Unit>

    /**
     * Подписывает пользователя на публичную колоду.
     *
     * @param id идентификатор колоды.
     * @return результат операции.
     */
    @POST("api/decks/{id}/subscribe")
    suspend fun subscribe(
        @Path("id") id: Long
    ): Response<Unit>

    /**
     * Отменяет подписку пользователя на колоду.
     *
     * @param id идентификатор колоды.
     * @return результат операции.
     */
    @DELETE("api/decks/{id}/subscribe")
    suspend fun unsubscribe(
        @Path("id") id: Long
    ): Response<Unit>
}