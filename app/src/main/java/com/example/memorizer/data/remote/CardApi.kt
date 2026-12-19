package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.CardView
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * API для работы с учебными карточками.
 */
interface CardApi {

    // Получение карточек конкретной колоды
    /**
     * Получает список карточек выбранной колоды.
     *
     * @param deckId идентификатор колоды.
     * @return список карточек.
     */
    @GET("api/decks/{deckId}/cards")
    suspend fun getCards(
        @Path("deckId") deckId: Long
    ): Response<List<CardView>>

    // Получение всех избранных карточек
    /**
     * Получает список избранных карточек пользователя.
     *
     * @return список избранных карточек.
     */
    @GET("api/cards/favorites")
    suspend fun getFavorites(): Response<List<CardView>>

    // Получение доступных типов карточек
    /**
     * Получает список доступных типов карточек.
     *
     * @return список типов карточек.
     */
    @GET("api/cards/types")
    suspend fun getCardTypes(): Response<List<CardTypeView>>

    // Создание карточки
    /**
     * Создаёт новую карточку в выбранной колоде.
     *
     * @param deckId идентификатор колоды.
     * @param request данные создаваемой карточки.
     * @return созданная карточка.
     */
    @POST("api/decks/{deckId}/cards")
    suspend fun createCard(
        @Path("deckId") deckId: Long,
        @Body request: CardForm
    ): Response<CardView>

    // Получение данных карточки для редактирования
    /**
     * Получает данные карточки для редактирования.
     *
     * @param id идентификатор карточки.
     * @return данные карточки.
     */
    @GET("api/cards/{id}/edit")
    suspend fun getCard(
        @Path("id") id: Long
    ): Response<CardForm>

    // Обновление карточки
    /**
     * Обновляет существующую карточку.
     *
     * @param id идентификатор карточки.
     * @param request новые данные карточки.
     * @return обновлённая карточка.
     */
    @PUT("api/cards/{id}")
    suspend fun updateCard(
        @Path("id") id: Long,
        @Body request: CardForm
    ): Response<CardView>

    // Удаление карточки
    /**
     * Удаляет карточку.
     *
     * @param id идентификатор карточки.
     * @return результат выполнения операции.
     */
    @DELETE("api/cards/{id}")
    suspend fun deleteCard(
        @Path("id") id: Long
    ): Response<Unit>

    // Добавление или удаление карточки из избранного
    /**
     * Изменяет состояние избранного для карточки.
     *
     * @param id идентификатор карточки.
     * @return результат выполнения операции.
     */
    @POST("api/cards/{id}/favorite")
    suspend fun toggleFavorite(
        @Path("id") id: Long
    ): Response<Unit>
}