package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.ProfileForm
import com.example.memorizer.data.remote.model.ProfileView

/**
 * Репозиторий для получения и изменения профиля пользователя.
 *
 * Выполняет запросы к API и использует кэш для хранения данных профиля
 * и пользовательских настроек.
 */
class ProfileRepository(context: Context) {

    private val api = RetrofitClient.createProfileApi(context)
    private val cache = ResponseCache.get(context)

    /**
     * Получает данные профиля пользователя с использованием кэша.
     *
     * @return данные профиля
     */
    suspend fun getProfile(): ProfileView =
        cache.load("profile") { fetchGetProfile() }

    /**
     * Загружает данные профиля пользователя с сервера.
     *
     * @return данные профиля
     */
    private suspend fun fetchGetProfile(): ProfileView {
        val response = api.getProfile()

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось загрузить профиль"))
        }

        return response.body() ?: throw Exception("Сервер не вернул профиль")
    }

    /**
     * Получает настройки пользователя с использованием кэша.
     *
     * @return настройки профиля
     */
    suspend fun getSettings(): ProfileForm =
        cache.load("profile:settings") { fetchGetSettings() }

    /**
     * Загружает настройки пользователя с сервера.
     *
     * @return настройки профиля
     */
    private suspend fun fetchGetSettings(): ProfileForm {
        val response = api.getSettings()

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось загрузить настройки"))
        }

        return response.body() ?: throw Exception("Сервер не вернул настройки")
    }

    /**
     * Обновляет настройки пользователя.
     *
     * @param form новые значения настроек профиля
     * @return обновлённые данные профиля
     */
    suspend fun updateSettings(form: ProfileForm): ProfileView {
        val response = api.updateSettings(form)

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось сохранить настройки"))
        }

        return response.body() ?: throw Exception("Сервер не вернул обновлённый профиль")
    }
}