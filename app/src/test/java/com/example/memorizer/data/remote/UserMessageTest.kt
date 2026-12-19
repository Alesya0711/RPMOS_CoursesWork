package com.example.memorizer.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UserMessageTest {

    @Test
    fun networkProblems_getFriendlyText() {
        listOf(
            IOException("boom"),
            UnknownHostException("localhost"),
            ConnectException("Connection refused"),
            SocketTimeoutException("timeout")
        ).forEach {
            assertEquals("Нет подключения к серверу", it.userMessage("Ошибка"))
        }
    }

    @Test
    fun otherErrors_keepTheirMessage() {
        assertEquals("Колода не найдена", Exception("Колода не найдена").userMessage("Ошибка"))
    }

    @Test
    fun errorWithoutMessage_usesDefault() {
        assertEquals("Не удалось сохранить", Exception().userMessage("Не удалось сохранить"))
    }
}
