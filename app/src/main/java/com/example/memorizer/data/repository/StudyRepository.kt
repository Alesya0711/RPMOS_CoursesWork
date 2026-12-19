package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.AnswerResult
import com.example.memorizer.data.remote.model.SessionSummary
import com.example.memorizer.data.remote.model.StudyAnswerRequest
import com.example.memorizer.data.remote.model.StudyCard
import com.example.memorizer.data.remote.model.StudyOverview

/**
 * Репозиторий для управления учебными занятиями.
 *
 * Выполняет запросы к API для получения учебной статистики,
 * работы с карточками и завершения занятий.
 */
class StudyRepository(context: Context) {

    private val api = RetrofitClient.createStudyApi(context)
    private val cache = ResponseCache.get(context)

    /**
     * Получает общую информацию об обучении с использованием кэша.
     *
     * @return сводная информация об обучении
     */
    suspend fun getOverview(): StudyOverview =
        cache.load("study:overview") { fetchGetOverview() }

    /**
     * Загружает общую статистику обучения с сервера.
     *
     * @return сводная информация об обучении
     */
    private suspend fun fetchGetOverview(): StudyOverview {
        val response = api.getOverview()

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось загрузить статистику"))
        }

        return response.body()
            ?: throw Exception("Сервер не вернул статистику")
    }

    /**
     * Начинает учебное занятие.
     *
     * @param deckId идентификатор колоды; null — обучение без выбора конкретной колоды
     * @return первая учебная карточка или null, если карточка отсутствует
     */
    suspend fun startStudy(deckId: Long? = null): StudyCard? {
        val response = api.startStudy(deckId)

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось начать обучение"))
        }

        return response.body()
    }

    /**
     * Получает текущую карточку активного учебного занятия.
     *
     * @return текущая карточка или null, если карточка отсутствует
     */
    suspend fun getCurrentCard(): StudyCard? {
        val response = api.getCurrentCard()

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось получить карточку"))
        }

        return response.body()
    }

    /**
     * Отправляет ответ пользователя на текущую учебную карточку.
     *
     * @param request данные ответа на карточку
     * @return результат обработки ответа сервером
     */
    suspend fun submitAnswer(request: StudyAnswerRequest): AnswerResult {
        val response = api.submitAnswer(request)

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось отправить ответ"))
        }

        return response.body()
            ?: throw Exception("Сервер не вернул результат ответа")
    }

    /**
     * Завершает текущее учебное занятие.
     *
     * @return сводка результатов завершённого занятия
     */
    suspend fun finishStudy(): SessionSummary {
        val response = api.finishStudy()

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось завершить обучение"))
        }

        return response.body()
            ?: throw Exception("Сервер не вернул итоги занятия")
    }
}