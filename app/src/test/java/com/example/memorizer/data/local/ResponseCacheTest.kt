package com.example.memorizer.data.local

import com.example.memorizer.data.remote.model.DeckView
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class ResponseCacheTest {

    /** Хранилище в памяти вместо Room. */
    private class FakeCacheDao : CacheDao {
        val entries = mutableMapOf<String, CacheEntry>()

        override suspend fun get(key: String): CacheEntry? = entries[key]

        override suspend fun put(entry: CacheEntry) {
            entries[entry.cacheKey] = entry
        }

        override suspend fun clear() {
            entries.clear()
        }
    }

    private lateinit var dao: FakeCacheDao
    private lateinit var cache: ResponseCache

    private fun deck(id: Long, title: String) = DeckView(
        id = id, title = title, description = null, publicDeck = false, systemDeck = false,
        ownerName = "anna", owned = true, subscribed = true, cardCount = 3
    )

    @Before
    fun setUp() {
        dao = FakeCacheDao()
        cache = ResponseCache(dao)
        ConnectionState.report(offline = false)
    }

    @Test
    fun onlineResponse_isReturnedAndSaved() = runBlocking {
        val decks = listOf(deck(1, "Английский"))

        val result = cache.load("decks:my") { decks }

        assertEquals(decks, result)
        assertNotNull(dao.entries["decks:my"])
        assertFalse(ConnectionState.status.value.offline)
    }

    @Test
    fun noConnection_returnsSavedCopyAndMarksOffline() = runBlocking {
        val decks = listOf(deck(1, "Английский"), deck(2, "География"))
        cache.load("decks:my") { decks }

        val result: List<DeckView> = cache.load("decks:my") { throw IOException("no network") }

        assertEquals(decks, result)
        val status = ConnectionState.status.value
        assertTrue(status.offline)
        assertNotNull(status.cachedAt)
    }

    @Test
    fun timeout_isTreatedAsNoConnection() = runBlocking {
        cache.load("deck:1") { deck(1, "Английский") }

        val result: DeckView = cache.load("deck:1") { throw SocketTimeoutException() }

        assertEquals("Английский", result.title)
        assertTrue(ConnectionState.status.value.offline)
    }

    @Test
    fun noConnectionAndNoCopy_rethrowsOriginalError() = runBlocking {
        try {
            cache.load<List<DeckView>>("decks:public") { throw IOException("no network") }
            fail("Ожидалась ошибка связи")
        } catch (e: IOException) {
            assertEquals("no network", e.message)
        }

        assertFalse(ConnectionState.status.value.offline)
    }

    @Test
    fun serverError_isNotReplacedByCachedCopy() = runBlocking {
        cache.load("deck:1") { deck(1, "Английский") }

        try {
            cache.load<DeckView>("deck:1") { throw Exception("Колода не найдена") }
            fail("Ошибка сервера должна дойти до пользователя")
        } catch (e: Exception) {
            assertEquals("Колода не найдена", e.message)
        }

        assertFalse(ConnectionState.status.value.offline)
    }

    @Test
    fun successAfterOffline_clearsOfflineFlag() = runBlocking {
        cache.load("deck:1") { deck(1, "Английский") }
        cache.load<DeckView>("deck:1") { throw IOException() }
        assertTrue(ConnectionState.status.value.offline)

        cache.load("deck:1") { deck(1, "Английский") }

        assertFalse(ConnectionState.status.value.offline)
        assertNull(ConnectionState.status.value.cachedAt)
    }

    @Test
    fun freshResponse_replacesOldCopy() = runBlocking {
        cache.load("decks:my") { listOf(deck(1, "Старое название")) }
        cache.load("decks:my") { listOf(deck(1, "Новое название")) }

        val offline: List<DeckView> = cache.load("decks:my") { throw IOException() }

        assertEquals("Новое название", offline[0].title)
    }

    @Test
    fun differentKeysDoNotMix() = runBlocking {
        cache.load("cards:deck:1") { listOf("а") }
        cache.load("cards:deck:2") { listOf("б") }

        val first: List<String> = cache.load("cards:deck:1") { throw IOException() }

        assertEquals(listOf("а"), first)
    }

    @Test
    fun corruptedCopy_fallsBackToOriginalError() = runBlocking {
        dao.put(CacheEntry("decks:my", "{это не json", 1L))

        try {
            cache.load<List<DeckView>>("decks:my") { throw IOException("no network") }
            fail("Ожидалась ошибка связи")
        } catch (e: IOException) {
            assertEquals("no network", e.message)
        }
    }

    @Test
    fun clear_removesCopiesAndResetsOfflineFlag() = runBlocking {
        cache.load("decks:my") { listOf(deck(1, "Английский")) }
        cache.load<List<DeckView>>("decks:my") { throw IOException() }
        assertTrue(ConnectionState.status.value.offline)

        cache.clear()

        assertTrue(dao.entries.isEmpty())
        assertFalse(ConnectionState.status.value.offline)
    }
}
