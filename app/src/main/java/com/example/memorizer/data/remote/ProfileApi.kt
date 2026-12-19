package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.ProfileForm
import com.example.memorizer.data.remote.model.ProfileView
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

/**
 * API для получения и изменения пользовательского профиля.
 */
interface ProfileApi {

    // Профиль, XP, серия и достижения
    /**
     * Получает информацию о профиле пользователя.
     *
     * @return данные профиля, включая опыт, серию и достижения.
     */
    @GET("api/profile")
    suspend fun getProfile(): Response<ProfileView>

    // Текущие настройки
    /**
     * Получает текущие настройки пользователя.
     *
     * @return настройки профиля.
     */
    @GET("api/profile/settings")
    suspend fun getSettings(): Response<ProfileForm>

    // Сохранение настроек; в ответ приходит обновлённый профиль
    /**
     * Сохраняет обновлённые настройки профиля.
     *
     * @param form новые настройки пользователя.
     * @return обновлённые данные профиля.
     */
    @PUT("api/profile/settings")
    suspend fun updateSettings(
        @Body form: ProfileForm
    ): Response<ProfileView>
}