
package com.example.memorizer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Интерфейс доступа к локальному кэшу приложения.
 *
 * Содержит SQL-запросы для получения, сохранения и удаления
 * кэшированных записей из таблицы `cache_entries`.
 *
 * Room автоматически генерирует реализацию данного интерфейса
 * при компиляции приложения.
 */
@Dao
interface CacheDao {

    /**
     * Получает запись из кэша по её ключу.
     *
     * Выполняет SQL-запрос к таблице `cache_entries`
     * и возвращает соответствующую запись, если она существует.
     *
     * @param key уникальный ключ кэшированной записи.
     * @return объект CacheEntry, если запись найдена,
     * или null, если запись отсутствует.
     */
    @Query("SELECT * FROM cache_entries WHERE cacheKey = :key")
    suspend fun get(key: String): CacheEntry?

    /**
     * Сохраняет запись в локальном кэше.
     *
     * Если запись с таким первичным ключом уже существует,
     * она заменяется новой благодаря стратегии REPLACE.
     *
     * @param entry объект CacheEntry, предназначенный для сохранения.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entry: CacheEntry)

    /**
     * Удаляет все записи из локального кэша.
     *
     * Используется для полной очистки таблицы `cache_entries`.
     */
    @Query("DELETE FROM cache_entries")
    suspend fun clear()
}
