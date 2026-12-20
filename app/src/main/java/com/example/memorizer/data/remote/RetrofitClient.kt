package com.example.memorizer.data.remote

import android.content.Context
import android.os.Build
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Объект для настройки и предоставления экземпляра Retrofit,
 * используемого для взаимодействия мобильного приложения с серверной частью.
 *
 * Обеспечивает:
 * - определение адреса сервера в зависимости от типа устройства;
 * - настройку HTTP-клиента OkHttp;
 * - сохранение пользовательской сессии с помощью CookieJar;
 * - создание экземпляров API-интерфейсов;
 * - очистку данных сессии при выходе пользователя из аккаунта.
 *
 * Для эмулятора Android используется адрес `10.0.2.2`,
 * для физического устройства — `localhost` при условии настройки
 * перенаправления порта с помощью команды `adb reverse`.
 */
object RetrofitClient {

    /**
     * Хранилище cookie, используемое для сохранения пользовательской сессии.
     */
    @Volatile
    private var cookieJar: SessionCookieJar? = null

    /**
     * Общий экземпляр Retrofit для выполнения сетевых запросов.
     *
     * Создаётся при первом обращении и повторно используется
     * всеми API-интерфейсами приложения.
     */
    @Volatile
    private var retrofit: Retrofit? = null

    /**
     * Адрес сервера, который подставляют тесты интерфейса вместо настоящего.
     *
     * Если равен `null`, адрес определяется по типу устройства (см. [getBaseUrl]).
     */
    @Volatile
    private var baseUrlOverride: String? = null

    /**
     * Определяет базовый URL серверной части приложения.
     *
     * Для эмулятора Android используется специальный адрес `10.0.2.2`,
     * позволяющий обращаться к локальному серверу компьютера.
     * Для физического устройства используется `localhost`,
     * если предварительно настроено перенаправление порта.
     * Если тест интерфейса задал свой адрес (см. [overrideBaseUrl]),
     * возвращается он.
     *
     * @return базовый URL сервера с завершающим символом `/`.
     */
    private fun getBaseUrl(): String {
        baseUrlOverride?.let { return it }

        return if (isEmulator()) {
            "http://10.0.2.2:8080/"
        } else {
            "http://localhost:8080/"
        }
    }

    /**
     * Проверяет, запущено ли приложение в среде эмулятора Android.
     *
     * Для определения типа устройства анализируются характеристики
     * сборки операционной системы и аппаратной платформы.
     *
     * @return `true`, если приложение запущено на эмуляторе,
     * иначе `false`.
     */
    private fun isEmulator(): Boolean {
        return (
                Build.FINGERPRINT.startsWith("generic") ||
                        Build.FINGERPRINT.contains("emulator") ||
                        Build.MODEL.contains("Emulator", ignoreCase = true) ||
                        Build.MODEL.contains("Android SDK", ignoreCase = true) ||
                        Build.HARDWARE.contains("goldfish") ||
                        Build.HARDWARE.contains("ranchu") ||
                        Build.PRODUCT.startsWith("sdk_gphone")
                )
    }

    /**
     * Возвращает общий экземпляр Retrofit.
     *
     * При первом вызове выполняется создание клиента.
     * Для предотвращения одновременной инициализации используется
     * синхронизация. В последующих вызовах возвращается уже созданный объект.
     *
     * @param context контекст приложения, используемый для создания
     * хранилища пользовательской сессии.
     * @return настроенный экземпляр Retrofit.
     */
    private fun retrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            retrofit ?: buildRetrofit(context.applicationContext).also {
                retrofit = it
            }
        }
    }

    /**
     * Создаёт и настраивает экземпляр Retrofit.
     *
     * В процессе настройки:
     * - создаётся хранилище cookie;
     * - подключается HTTP-логирование;
     * - устанавливаются тайм-ауты соединения и чтения;
     * - настраивается преобразование JSON с помощью Gson;
     * - задаётся базовый адрес серверной части.
     *
     * @param context контекст приложения.
     * @return настроенный экземпляр Retrofit.
     */
    private fun buildRetrofit(context: Context): Retrofit {
        val jar = SessionCookieJar(context)
        cookieJar = jar

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .cookieJar(jar)
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(getBaseUrl())
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Очищает сохранённые данные пользовательской сессии.
     *
     * Метод используется при выходе пользователя из аккаунта.
     *
     * @param context контекст приложения.
     */
    fun clearSession(context: Context) {
        retrofit(context)
        cookieJar?.clear()
    }

    /**
     * Направляет запросы приложения на другой адрес. Используется только в тестах интерфейса,
     * где вместо настоящего сервера отвечает заглушка.
     *
     * Созданный ранее клиент сбрасывается, поэтому следующий запрос строит его заново
     * уже с новым адресом.
     *
     * @param url адрес заглушки или `null`, чтобы вернуть обычный адрес сервера.
     */
    internal fun overrideBaseUrl(url: String?) {
        synchronized(this) {
            baseUrlOverride = url
            retrofit = null
            cookieJar = null
        }
    }

    /**
     * Создаёт API-интерфейс для выполнения запросов авторизации.
     *
     * @param context контекст приложения.
     * @return экземпляр AuthApi.
     */
    fun createAuthApi(context: Context): AuthApi =
        retrofit(context).create(AuthApi::class.java)

    /**
     * Создаёт API-интерфейс для работы с учебными колодами.
     *
     * @param context контекст приложения.
     * @return экземпляр DeckApi.
     */
    fun createDeckApi(context: Context): DeckApi =
        retrofit(context).create(DeckApi::class.java)

    /**
     * Создаёт API-интерфейс для работы с учебными карточками.
     *
     * @param context контекст приложения.
     * @return экземпляр CardApi.
     */
    fun createCardApi(context: Context): CardApi =
        retrofit(context).create(CardApi::class.java)

    /**
     * Создаёт API-интерфейс для управления учебными сессиями.
     *
     * @param context контекст приложения.
     * @return экземпляр StudyApi.
     */
    fun createStudyApi(context: Context): StudyApi =
        retrofit(context).create(StudyApi::class.java)

    /**
     * Создаёт API-интерфейс для работы с пользовательским профилем.
     *
     * @param context контекст приложения.
     * @return экземпляр ProfileApi.
     */
    fun createProfileApi(context: Context): ProfileApi =
        retrofit(context).create(ProfileApi::class.java)

    /**
     * Создаёт API-интерфейс для получения статистики обучения.
     *
     * @param context контекст приложения.
     * @return экземпляр StatsApi.
     */
    fun createStatsApi(context: Context): StatsApi =
        retrofit(context).create(StatsApi::class.java)

    /**
     * Создаёт API-интерфейс для выполнения административных запросов.
     *
     * @param context контекст приложения.
     * @return экземпляр AdminApi.
     */
    fun createAdminApi(context: Context): AdminApi =
        retrofit(context).create(AdminApi::class.java)
}