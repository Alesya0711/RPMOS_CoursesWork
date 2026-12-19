
package com.example.memorizer.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Основной класс локальной базы данных приложения.
 *
 * Реализует доступ к базе данных Room, используемой для локального
 * хранения кэшированных данных приложения.
 *
 * База данных содержит сущность [CacheEntry] и предоставляет
 * доступ к операциям с ней через [CacheDao].
 *
 * Для создания экземпляра используется шаблон Singleton,
 * обеспечивающий повторное использование одного объекта базы данных.
 *
 * @property cacheDao предоставляет доступ к операциям с кэшем.
 */
@Database(
    entities = [CacheEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Предоставляет объект доступа к локальным кэшированным данным.
     *
     * Room автоматически генерирует реализацию данного метода
     * при компиляции приложения.
     *
     * @return объект CacheDao для выполнения операций с CacheEntry.
     */
    abstract fun cacheDao(): CacheDao

    /**
     * Содержит статические свойства и методы для управления
     * экземпляром локальной базы данных.
     */
    companion object {

        /**
         * Единственный экземпляр локальной базы данных.
         *
         * Аннотация @Volatile обеспечивает корректную видимость
         * изменений переменной между потоками.
         */
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Возвращает экземпляр локальной базы данных.
         *
         * Если база данных ещё не создана, метод выполняет её
         * инициализацию с помощью Room.databaseBuilder().
         * Для предотвращения создания нескольких экземпляров
         * одновременно используется синхронизация.
         *
         * База данных сохраняется в файле `memora.db`.
         * При изменении её схемы применяется стратегия
         * destructive migration, допускающая пересоздание базы
         * без сохранения ранее накопленных кэшированных данных.
         *
         * @param context контекст приложения, используемый
         * для создания базы данных.
         * @return единственный экземпляр AppDatabase.
         */
        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "memora.db"
                )
                    // Кэш можно безболезненно пересоздать, поэтому миграции не нужны
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
