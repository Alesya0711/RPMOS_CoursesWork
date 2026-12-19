package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.AnswerResult
import com.example.memorizer.data.remote.model.SessionSummary
import com.example.memorizer.data.remote.model.StudyAnswerRequest
import com.example.memorizer.data.remote.model.StudyCard
import com.example.memorizer.data.remote.model.StudyOverview
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * API для управления процессом обучения.
 */
interface StudyApi {

    // Получение информации о доступных карточках
    /**
     * Получает информацию о карточках, доступных для повторения.
     *
     * @return обзор текущего состояния обучения.
     */
    @GET("api/study/overview")
    suspend fun getOverview(): Response<StudyOverview>

    // Начало занятия
    /**
     * Начинает новое учебное занятие.
     *
     * @param deckId идентификатор колоды (необязательный).
     * @return первая карточка занятия.
     */
    @POST("api/study/start")
    suspend fun startStudy(
        @Query("deckId") deckId: Long? = null
    ): Response<StudyCard>

    // Получение текущей карточки
    /**
     * Получает текущую карточку активного занятия.
     *
     * @return данные текущей карточки.
     */
    @GET("api/study/current")
    suspend fun getCurrentCard(): Response<StudyCard>

    // Отправка ответа пользователя
    /**
     * Отправляет ответ пользователя на проверку.
     *
     * @param request данные ответа на карточку.
     * @return результат проверки ответа.
     */
    @POST("api/study/answer")
    suspend fun submitAnswer(
        @Body request: StudyAnswerRequest
    ): Response<AnswerResult>

    // Завершение занятия
    /**
     * Завершает текущее занятие.
     *
     * @return итоговая информация о занятии.
     */
    @POST("api/study/finish")
    suspend fun finishStudy(): Response<SessionSummary>
}