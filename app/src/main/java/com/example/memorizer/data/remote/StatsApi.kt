package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.StatsReport
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Streaming

/**
 * API для получения и экспорта статистики обучения.
 */
interface StatsApi {

    // Статистика за период; пустые параметры означают «без ограничения»
    /**
     * Получает статистику обучения с учётом заданных фильтров.
     *
     * @param from начальная дата периода.
     * @param to конечная дата периода.
     * @param deckId идентификатор колоды.
     * @param tag название тега.
     * @return отчёт со статистическими данными.
     */
    @GET("api/stats")
    suspend fun getStats(
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("deckId") deckId: Long?,
        @Query("tag") tag: String?
    ): Response<StatsReport>

    // Выгрузка отчётов: те же адреса, что использует сайт (работают по той же сессии)
    /**
     * Экспортирует статистический отчёт в формате PDF.
     *
     * @param from начальная дата периода.
     * @param to конечная дата периода.
     * @param deckId идентификатор колоды.
     * @param tag название тега.
     * @return содержимое PDF-файла.
     */
    @Streaming
    @GET("stats/export/pdf")
    suspend fun exportPdf(
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("deckId") deckId: Long?,
        @Query("tag") tag: String?
    ): Response<ResponseBody>

    /**
     * Экспортирует статистический отчёт в формате XLSX.
     *
     * @param from начальная дата периода.
     * @param to конечная дата периода.
     * @param deckId идентификатор колоды.
     * @param tag название тега.
     * @return содержимое Excel-файла.
     */
    @Streaming
    @GET("stats/export/xlsx")
    suspend fun exportExcel(
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("deckId") deckId: Long?,
        @Query("tag") tag: String?
    ): Response<ResponseBody>
}