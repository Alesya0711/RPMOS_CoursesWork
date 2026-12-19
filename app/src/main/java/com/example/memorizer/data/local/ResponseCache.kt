
package com.example.memorizer.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.lang.reflect.Type

/**
 * Класс для организации кэширования ответов серверной части приложения.
 *
 * Использует Room для локального хранения ответов сервера в формате JSON
 * и Gson для преобразования объектов в JSON и обратно.
 *
 * При каждом вызове метода load() сначала выполняется сетевой запрос.
 * Если запрос завершается успешно, полученные данные сохраняются в кэше.
 * Если возникает IOException, возвращается последняя сохранённая копия.
 *
 * Ошибки HTTP-ответов сервера, например 400, 403 или 404,
 * не заменяются данными из кэша.
 *
 * Состояние подключения и источник отображаемых данных передаются
 * через объект [ConnectionState].
 *
 * @property dao объект доступа к локальным кэшированным данным.
 */
class ResponseCache internal constructor(private val dao: CacheDao) {

    /**
     * Экземпляр Gson для сериализации и десериализации данных.
     */
    private val gson = Gson()

    /**
     * Загружает данные с сервера с возможностью использования локального кэша.
     *
     * Сначала выполняет переданную сетевую операцию fetch.
     * При успешном получении данных сохраняет результат в Room.
     * При возникновении IOException пытается получить ранее сохранённую копию.
     *
     * Использование reified позволяет автоматически определить тип
     * возвращаемых данных и передать его для последующего преобразования JSON.
     *
     * @param T тип загружаемых данных.
     * @param key уникальный ключ записи в локальном кэше.
     * @param fetch suspend-функция, выполняющая запрос к серверу.
     * @return полученные с сервера данные или восстановленная копия из кэша.
     * @throws IOException если запрос завершился ошибкой соединения
     * и подходящая сохранённая копия отсутствует или не может быть прочитана.
     */
    suspend inline fun <reified T> load(
        key: String,
        noinline fetch: suspend () -> T
    ): T =
        loadTyped(key, object : TypeToken<T>() {}.type, fetch)

    /**
     * Выполняет загрузку данных с использованием явно переданного типа.
     *
     * Используется методом [load] для обработки объектов,
     * включая обобщённые типы, требующие сохранения полной информации о типе.
     *
     * @param T тип возвращаемых данных.
     * @param key уникальный ключ записи в локальном кэше.
     * @param type информация о типе объекта для преобразования Gson.
     * @param fetch suspend-функция для выполнения сетевого запроса.
     * @return результат сетевого запроса или данные из локального кэша.
     * @throws IOException если соединение с сервером недоступно
     * и восстановить данные из кэша не удалось.
     */
    @PublishedApi
    internal suspend fun <T> loadTyped(
        key: String,
        type: Type,
        fetch: suspend () -> T
    ): T {
        val value = try {
            fetch()
        } catch (e: IOException) {
            return fromCache(key, type, e)
        }

        saveQuietly(key, value)
        ConnectionState.report(offline = false)
        return value
    }

    /**
     * Получает и восстанавливает данные из локального кэша.
     *
     * Находит запись по указанному ключу и преобразует сохранённый JSON
     * в объект требуемого типа с помощью Gson.
     * После успешного восстановления обновляет состояние подключения,
     * указывая, что пользователю отображаются локально сохранённые данные.
     *
     * @param T тип восстанавливаемых данных.
     * @param key ключ записи в локальном кэше.
     * @param type информация о типе объекта для десериализации.
     * @param error исходная ошибка сетевого соединения.
     * @return восстановленный объект из локального кэша.
     * @throws IOException исходная ошибка соединения, если запись отсутствует
     * или её содержимое невозможно преобразовать в требуемый тип.
     */
    private suspend fun <T> fromCache(
        key: String,
        type: Type,
        error: IOException
    ): T {
        val entry = dao.get(key) ?: throw error

        val cached: T = try {
            gson.fromJson<T>(entry.json, type)
        } catch (e: Exception) {
            throw error
        } ?: throw error

        ConnectionState.report(
            offline = true,
            cachedAt = entry.updatedAt
        )
        return cached
    }

    /**
     * Сохраняет полученные данные в локальном кэше.
     *
     * Преобразует объект в JSON и записывает его в Room.
     * Время сохранения фиксируется в миллисекундах с начала эпохи Unix.
     *
     * Ошибки сохранения не прерывают выполнение успешного сетевого запроса.
     * При этом CancellationException повторно выбрасывается,
     * чтобы не нарушать механизм отмены корутин.
     *
     * @param key уникальный ключ записи в локальном кэше.
     * @param value объект, предназначенный для сохранения.
     */
    private suspend fun saveQuietly(key: String, value: Any?) {
        try {
            dao.put(
                CacheEntry(
                    key,
                    gson.toJson(value),
                    System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Ошибка сохранения кэша не влияет на выполнение онлайн-запроса.
        }
    }

    /**
     * Удаляет все сохранённые копии данных из локального кэша.
     *
     * Используется при выходе пользователя из аккаунта и при новом входе,
     * чтобы исключить смешивание кэшированных данных разных пользователей.
     *
     * После очистки устанавливается состояние подключения по умолчанию.
     */
    suspend fun clear() {
        dao.clear()
        ConnectionState.report(offline = false)
    }

    /**
     * Содержит статические свойства и методы для получения экземпляра ResponseCache.
     */
    companion object {

        /**
         * Единственный экземпляр менеджера кэширования.
         *
         * Аннотация @Volatile обеспечивает корректную видимость
         * изменений переменной между потоками.
         */
        @Volatile
        private var instance: ResponseCache? = null

        /**
         * Возвращает общий экземпляр ResponseCache.
         *
         * Если экземпляр ещё не создан, метод получает объект доступа
         * к базе данных Room через [AppDatabase] и инициализирует
         * менеджер кэширования.
         *
         * Для предотвращения одновременного создания нескольких экземпляров
         * используется синхронизация.
         *
         * @param context контекст приложения.
         * @return единственный экземпляр ResponseCache.
         */
        fun get(context: Context): ResponseCache {
            return instance ?: synchronized(this) {
                instance ?: ResponseCache(
                    AppDatabase.get(context.applicationContext).cacheDao()
                ).also {
                    instance = it
                }
            }
        }
    }
}
