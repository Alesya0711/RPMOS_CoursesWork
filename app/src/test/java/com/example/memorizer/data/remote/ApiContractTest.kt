package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.DeckForm
import com.example.memorizer.data.remote.model.ProfileForm
import com.example.memorizer.data.remote.model.StudyAnswerRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Контрактные тесты: JSON в тестах повторяет то, что отдаёт сервер (поля DTO из пакетов
 * dto и api на бэке), и проверяется, что клиентские модели и адреса запросов ему соответствуют.
 */
class ApiContractTest {

    private lateinit var server: MockWebServer
    private lateinit var retrofit: Retrofit

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun json(code: Int, body: String) {
        server.enqueue(
            MockResponse()
                .setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body)
        )
    }

    // ---------- Колоды ----------

    @Test
    fun decks_parseServerDeckView() = runBlocking {
        json(
            200,
            """[{"id":3,"title":"Английский","description":null,"publicDeck":true,"systemDeck":false,
                "ownerName":"anna","owned":true,"subscribed":true,"cardCount":12}]"""
        )

        val decks = retrofit.create(DeckApi::class.java).getMyDecks().body()!!

        assertEquals("/api/decks", server.takeRequest().path)
        assertEquals(1, decks.size)
        assertEquals("Английский", decks[0].title)
        assertNull(decks[0].description)
        assertTrue(decks[0].publicDeck)
        assertTrue(decks[0].owned)
        assertEquals(12, decks[0].cardCount)
    }

    @Test
    fun createDeck_sendsFormFieldsServerExpects() = runBlocking {
        json(
            201,
            """{"id":4,"title":"Новая","description":"Описание","publicDeck":false,"systemDeck":false,
                "ownerName":"anna","owned":true,"subscribed":true,"cardCount":0}"""
        )

        val response = retrofit.create(DeckApi::class.java)
            .createDeck(DeckForm("Новая", "Описание", false, false))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/decks", request.path)
        val body = request.body.readUtf8()
        assertTrue(body.contains("\"title\":\"Новая\""))
        assertTrue(body.contains("\"publicDeck\":false"))
        assertTrue(body.contains("\"systemDeck\":false"))
        assertEquals(4L, response.body()!!.id)
    }

    @Test
    fun subscribeAndUnsubscribe_useSameAddressWithDifferentMethods() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))
        server.enqueue(MockResponse().setResponseCode(204))
        val api = retrofit.create(DeckApi::class.java)

        api.subscribe(7)
        api.unsubscribe(7)

        val first = server.takeRequest()
        val second = server.takeRequest()
        assertEquals("POST", first.method)
        assertEquals("DELETE", second.method)
        assertEquals("/api/decks/7/subscribe", first.path)
        assertEquals("/api/decks/7/subscribe", second.path)
    }

    // ---------- Карточки ----------

    @Test
    fun createCard_returnsCardViewWithBody() = runBlocking {
        // После правок бэка POST возвращает 201 и созданную карточку
        json(
            201,
            """{"id":77,"deckId":5,"deckTitle":"География","question":"Столица Франции?",
                "answer":"Париж","expectedAnswer":null,"typeName":"Вопрос - ответ","typed":false,
                "tags":["география","Европа"],"favorite":false}"""
        )

        val response = retrofit.create(CardApi::class.java).createCard(
            5,
            CardForm(1, "Столица Франции?", "Париж", null, "география, Европа", 5)
        )

        val request = server.takeRequest()
        assertEquals("/api/decks/5/cards", request.path)
        assertTrue(request.body.readUtf8().contains("\"cardTypeId\":1"))
        val card = response.body()!!
        assertEquals(77L, card.id)
        assertEquals(listOf("география", "Европа"), card.tags)
        assertFalse(card.favorite)
    }

    @Test
    fun getCardForEdit_isParsedAsCardForm() = runBlocking {
        // GET /api/cards/{id}/edit возвращает форму, а не CardView
        json(
            200,
            """{"cardTypeId":2,"question":"Столица?","answer":"Париж","expectedAnswer":"париж",
                "tags":"география, Европа","deckId":5}"""
        )

        val form = retrofit.create(CardApi::class.java).getCard(77).body()!!

        assertEquals("/api/cards/77/edit", server.takeRequest().path)
        assertEquals(2L, form.cardTypeId)
        assertEquals("париж", form.expectedAnswer)
        assertEquals("география, Европа", form.tags)
    }

    @Test
    fun cardTypes_parseUsageAndProtectedFlag() = runBlocking {
        json(200, """[{"id":1,"name":"Вопрос - ответ","usage":10,"protectedType":true}]""")

        val types = retrofit.create(CardApi::class.java).getCardTypes().body()!!

        assertEquals("/api/cards/types", server.takeRequest().path)
        assertTrue(types[0].protectedType)
        assertEquals(10, types[0].usage)
    }

    // ---------- Обучение ----------

    @Test
    fun overview_parsesCounts() = runBlocking {
        json(200, """{"dueCount":5,"newCount":3}""")

        val overview = retrofit.create(StudyApi::class.java).getOverview().body()!!

        assertEquals("/api/study/overview", server.takeRequest().path)
        assertEquals(5L, overview.dueCount)
        assertEquals(3L, overview.newCount)
    }

    @Test
    fun startStudy_withoutDeck_omitsQueryParameter() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        retrofit.create(StudyApi::class.java).startStudy(null)

        assertEquals("/api/study/start", server.takeRequest().path)
    }

    @Test
    fun startStudy_withDeck_sendsDeckId() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        retrofit.create(StudyApi::class.java).startStudy(9)

        assertEquals("/api/study/start?deckId=9", server.takeRequest().path)
    }

    @Test
    fun currentCard_204MeansSessionIsOver() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        val response = retrofit.create(StudyApi::class.java).getCurrentCard()

        assertTrue(response.isSuccessful)
        assertNull(response.body())
    }

    @Test
    fun answer_parsesGradeAsStringAndSendsRequest() = runBlocking {
        json(
            200,
            """{"correct":true,"grade":"GOOD","correctAnswer":"Париж",
                "nextIntervalText":"через 3 дня","typed":false}"""
        )

        val result = retrofit.create(StudyApi::class.java)
            .submitAnswer(StudyAnswerRequest(cardId = 77, grade = "GOOD"))
            .body()!!

        val body = server.takeRequest().body.readUtf8()
        assertTrue(body.contains("\"cardId\":77"))
        assertTrue(body.contains("\"grade\":\"GOOD\""))
        assertEquals("GOOD", result.grade)
        assertEquals("через 3 дня", result.nextIntervalText)
    }

    @Test
    fun summary_parsesAchievementsList() = runBlocking {
        json(
            200,
            """{"answered":10,"correct":8,"xpEarned":80,"streak":3,"newAchievements":["Первые шаги"]}"""
        )

        val summary = retrofit.create(StudyApi::class.java).finishStudy().body()!!

        assertEquals(8, summary.correct)
        assertEquals(listOf("Первые шаги"), summary.newAchievements)
    }

    // ---------- Профиль ----------

    @Test
    fun profile_parsesAchievementsWithAndWithoutDate() = runBlocking {
        json(
            200,
            """{"username":"anna","email":"anna@example.com","currentStreak":2,"longestStreak":5,
                "xpPoints":120,"achievements":[
                {"title":"Первые шаги","description":"Первое занятие","earned":true,"earnedAt":"2026-11-25T10:15:30Z"},
                {"title":"Марафон","description":null,"earned":false,"earnedAt":null}]}"""
        )

        val profile = retrofit.create(ProfileApi::class.java).getProfile().body()!!

        assertEquals("/api/profile", server.takeRequest().path)
        assertEquals(120, profile.xpPoints)
        assertEquals(2, profile.achievements.size)
        assertEquals("2026-11-25T10:15:30Z", profile.achievements[0].earnedAt)
        assertNull(profile.achievements[1].earnedAt)
    }

    @Test
    fun settings_acceptTimeWithSecondsAndSendShortTime() = runBlocking {
        json(
            200,
            """{"email":"anna@example.com","dailyNewCards":20,"remindersEnabled":true,"reminderTime":"09:00:00"}"""
        )
        json(
            200,
            """{"username":"anna","email":"anna@example.com","currentStreak":0,"longestStreak":0,
                "xpPoints":0,"achievements":[]}"""
        )
        val api = retrofit.create(ProfileApi::class.java)

        val settings = api.getSettings().body()!!
        api.updateSettings(ProfileForm("anna@example.com", 25, true, "08:30"))

        assertEquals("09:00:00", settings.reminderTime)
        assertEquals("/api/profile/settings", server.takeRequest().path)
        val put = server.takeRequest()
        assertEquals("PUT", put.method)
        val body = put.body.readUtf8()
        assertTrue(body.contains("\"dailyNewCards\":25"))
        assertTrue(body.contains("\"reminderTime\":\"08:30\""))
    }

    // ---------- Статистика ----------

    @Test
    fun stats_sendFiltersAndParseReport() = runBlocking {
        json(
            200,
            """{"from":"2026-11-01","to":"2026-11-30","deckId":3,"deckTitle":"Английский","tag":null,
                "totalReviews":40,"correctReviews":30,"accuracy":75,"sessions":4,"activeDays":3,
                "cardsTotal":50,"cardsNew":10,"cardsLearning":15,"cardsReview":25,"learnedPercent":50,
                "daily":[{"date":"2026-11-01","label":"01.11","reviews":10,"correct":8,"accuracy":80}],
                "byDeck":[{"deckTitle":"Английский","reviews":40,"correct":30,"accuracy":75}],
                "journal":[{"reviewedAt":"2026-11-01T09:00:00Z","deckTitle":"Английский",
                "question":"cat","userInput":"кот","correct":true,"qualityGrade":4}],
                "deckOptions":[{"id":3,"title":"Английский"}],"tagOptions":["animals"]}"""
        )

        val report = retrofit.create(StatsApi::class.java)
            .getStats("2026-11-01", "2026-11-30", 3L, null).body()!!

        assertEquals(
            "/api/stats?from=2026-11-01&to=2026-11-30&deckId=3",
            server.takeRequest().path
        )
        assertEquals(75, report.accuracy)
        assertEquals("01.11", report.daily[0].label)
        assertEquals(3L, report.deckOptions[0].id)
        assertEquals(listOf("animals"), report.tagOptions)
        assertNotNull(report.journal[0].userInput)
        assertTrue(report.journal[0].correct)
        assertNull(report.tag)
    }

    // ---------- Авторизация ----------

    @Test
    fun me_returnsUsernameAndRole() = runBlocking {
        json(200, """{"username":"anna","admin":false}""")

        val me = retrofit.create(AuthApi::class.java).me().body()!!

        assertEquals("/api/auth/me", server.takeRequest().path)
        assertEquals("anna", me.username)
        assertFalse(me.admin)
    }
}
