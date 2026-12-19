package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.AchievementForm
import com.example.memorizer.data.remote.model.CardTypeForm
import com.example.memorizer.data.remote.model.PasswordRequest
import com.example.memorizer.data.remote.model.RoleRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class AdminApiContractTest {

    private lateinit var server: MockWebServer
    private lateinit var api: AdminApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AdminApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun json(code: Int, body: String) {
        server.enqueue(
            MockResponse().setResponseCode(code)
                .setHeader("Content-Type", "application/json").setBody(body)
        )
    }

    private fun empty(code: Int) {
        server.enqueue(MockResponse().setResponseCode(code))
    }

    // ---------- Пользователи

    @Test
    fun users_parseServerView() = runBlocking {
        json(
            200,
            """[{"id":5,"username":"anna","email":"anna@example.com","role":"ROLE_USER","admin":false,
                "active":true,"xpPoints":120,"streak":3,"lastActivity":"2026-11-25"},
                {"id":6,"username":"boris","email":"b@example.com","role":"ROLE_ADMIN","admin":true,
                "active":false,"xpPoints":0,"streak":0,"lastActivity":null}]"""
        )

        val users = api.getUsers().body()!!

        assertEquals("/api/admin/users", server.takeRequest().path)
        assertEquals(2, users.size)
        assertEquals("ROLE_USER", users[0].role)
        assertEquals("2026-11-25", users[0].lastActivity)
        assertTrue(users[1].admin)
        assertFalse(users[1].active)
        assertNull(users[1].lastActivity)
    }

    @Test
    fun blockAndUnblock_usePostToDifferentPaths() = runBlocking {
        empty(204)
        empty(204)

        api.blockUser(7)
        api.unblockUser(7)

        val block = server.takeRequest()
        val unblock = server.takeRequest()
        assertEquals("POST", block.method)
        assertEquals("/api/admin/users/7/block", block.path)
        assertEquals("/api/admin/users/7/unblock", unblock.path)
    }

    @Test
    fun changeRole_sendsRoleName() = runBlocking {
        empty(204)

        api.changeRole(7, RoleRequest("ROLE_ADMIN"))

        val request = server.takeRequest()
        assertEquals("/api/admin/users/7/role", request.path)
        assertTrue(request.body.readUtf8().contains("\"role\":\"ROLE_ADMIN\""))
    }

    @Test
    fun resetPassword_sendsNewPassword() = runBlocking {
        empty(204)

        api.resetPassword(7, PasswordRequest("secret123"))

        val request = server.takeRequest()
        assertEquals("/api/admin/users/7/reset-password", request.path)
        assertTrue(request.body.readUtf8().contains("\"newPassword\":\"secret123\""))
    }

    @Test
    fun serverError_isAvailableForErrorMessage() = runBlocking {
        json(400, """{"message":"Нельзя заблокировать самого себя"}""")

        val response = api.blockUser(1)

        assertFalse(response.isSuccessful)
        assertEquals("Нельзя заблокировать самого себя", response.errorMessage("Ошибка"))
    }

    @Test
    fun forbidden_withoutBody_givesPermissionMessage() = runBlocking {
        empty(403)

        val response = api.getUsers()

        assertEquals("Недостаточно прав для этого действия", response.errorMessage("Ошибка"))
    }

    // ---------- Типы карточек

    @Test
    fun cardTypes_listCreateRenameDelete() = runBlocking {
        json(200, """[{"id":1,"name":"Вопрос - ответ","usage":10,"protectedType":true}]""")
        empty(201)
        empty(204)
        empty(204)

        val types = api.getCardTypes().body()!!
        api.createCardType(CardTypeForm("Определение"))
        api.renameCardType(3, CardTypeForm("Термин"))
        api.deleteCardType(3)

        assertTrue(types[0].protectedType)
        assertEquals("/api/admin/card-types", server.takeRequest().path)

        val create = server.takeRequest()
        assertEquals("POST", create.method)
        assertTrue(create.body.readUtf8().contains("\"name\":\"Определение\""))

        val rename = server.takeRequest()
        assertEquals("PUT", rename.method)
        assertEquals("/api/admin/card-types/3", rename.path)

        val delete = server.takeRequest()
        assertEquals("DELETE", delete.method)
        assertEquals("/api/admin/card-types/3", delete.path)
    }

    // ---------- Достижения

    @Test
    fun achievements_parseListAndConditions() = runBlocking {
        json(
            200,
            """[{"id":2,"title":"Марафон","description":"30 дней","iconUrl":null,
                "conditionType":"STREAK","threshold":30,"earnedCount":4}]"""
        )
        json(
            200,
            """[{"value":"STREAK","label":"Серия дней подряд"},
                {"value":"XP","label":"Очки опыта (XP)"},
                {"value":"CARDS_REVIEWED","label":"Число повторённых карточек"}]"""
        )

        val achievements = api.getAchievements().body()!!
        val conditions = api.getConditions().body()!!

        assertEquals("STREAK", achievements[0].conditionType)
        assertEquals(4L, achievements[0].earnedCount)
        assertNull(achievements[0].iconUrl)
        assertEquals("/api/admin/achievements", server.takeRequest().path)
        assertEquals("/api/admin/achievements/conditions", server.takeRequest().path)
        assertEquals(3, conditions.size)
        assertEquals("Очки опыта (XP)", conditions[1].label)
    }

    @Test
    fun achievement_createAndUpdate_sendFormFields() = runBlocking {
        empty(201)
        empty(204)
        val form = AchievementForm("Марафон", "30 дней", null, "STREAK", 30)

        api.createAchievement(form)
        api.updateAchievement(2, form)

        val create = server.takeRequest()
        assertEquals("POST", create.method)
        val body = create.body.readUtf8()
        assertTrue(body.contains("\"title\":\"Марафон\""))
        assertTrue(body.contains("\"conditionType\":\"STREAK\""))
        assertTrue(body.contains("\"threshold\":30"))

        val update = server.takeRequest()
        assertEquals("PUT", update.method)
        assertEquals("/api/admin/achievements/2", update.path)
    }

    @Test
    fun achievement_delete_usesDeleteMethod() = runBlocking {
        empty(204)

        api.deleteAchievement(2)

        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/api/admin/achievements/2", request.path)
    }

    // ---------- Отчёт об активности

    @Test
    fun report_sendsPeriodAndParsesRows() = runBlocking {
        json(
            200,
            """{"from":"2026-11-01","to":"2026-11-10","rows":[
                {"username":"anna","email":"anna@example.com","role":"ROLE_USER","active":true,
                "sessions":4,"reviews":40,"correct":30,"accuracy":75,"xpPoints":120,"streak":3,
                "lastActivity":null}]}"""
        )

        val report = api.getReport("2026-11-01", "2026-11-10").body()!!

        assertEquals("/api/admin/reports?from=2026-11-01&to=2026-11-10", server.takeRequest().path)
        assertEquals("2026-11-10", report.to)
        assertEquals(1, report.rows.size)
        assertEquals(40L, report.rows[0].reviews)
        assertEquals(75, report.rows[0].accuracy)
        assertNull(report.rows[0].lastActivity)
    }

    @Test
    fun exports_useWebAddressesWithSamePeriod() = runBlocking {
        empty(200)
        empty(200)

        api.exportReportPdf("2026-11-01", "2026-11-10")
        api.exportReportExcel("2026-11-01", "2026-11-10")

        assertEquals(
            "/admin/reports/export/pdf?from=2026-11-01&to=2026-11-10",
            server.takeRequest().path
        )
        assertEquals(
            "/admin/reports/export/xlsx?from=2026-11-01&to=2026-11-10",
            server.takeRequest().path
        )
    }

    // ---------- Напоминания

    @Test
    fun reminders_statusAndRun() = runBlocking {
        json(200, """{"enabled":true,"intervalMinutes":5,"nowUtc":"09:05"}""")
        json(200, """{"sent":3}""")

        val status = api.getReminderStatus().body()!!
        val result = api.runReminders().body()!!

        assertTrue(status.enabled)
        assertEquals(5L, status.intervalMinutes)
        assertEquals("09:05", status.nowUtc)
        assertEquals(3, result.sent)
        assertEquals("/api/admin/reminders", server.takeRequest().path)
        val run = server.takeRequest()
        assertEquals("POST", run.method)
        assertEquals("/api/admin/reminders/run", run.path)
    }
}
