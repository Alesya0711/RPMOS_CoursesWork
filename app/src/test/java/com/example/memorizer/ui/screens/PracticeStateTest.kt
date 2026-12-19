package com.example.memorizer.ui.screens

import com.example.memorizer.data.remote.model.CardView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeStateTest {

    private fun card(id: Long) = CardView(
        id = id, deckId = 1, deckTitle = "Колода", question = "Вопрос $id", answer = "Ответ $id",
        expectedAnswer = null, typeName = "Вопрос - ответ", typed = false,
        tags = emptyList(), favorite = false
    )

    private val cards = listOf(card(1), card(2), card(3))

    @Test
    fun newState_startsWithFirstCard() {
        val state = PracticeState(cards)

        assertEquals(3, state.total)
        assertEquals(cards[0], state.current)
        assertFalse(state.finished)
    }

    @Test
    fun answers_moveForwardAndCountKnown() {
        val state = PracticeState(cards)
            .answer(true)
            .answer(false)
            .answer(true)

        assertTrue(state.finished)
        assertNull(state.current)
        assertEquals(2, state.known)
    }

    @Test
    fun answerAfterFinish_changesNothing() {
        val finished = PracticeState(cards).answer(true).answer(true).answer(true)

        assertEquals(finished, finished.answer(true))
        assertEquals(3, finished.known)
    }

    @Test
    fun emptyDeck_isFinishedImmediately() {
        val state = PracticeState(emptyList())

        assertTrue(state.finished)
        assertNull(state.current)
        assertEquals(0, state.total)
    }

    @Test
    fun restart_resetsCountersAndKeepsSameCards() {
        val finished = PracticeState(cards).answer(true).answer(false).answer(true)

        val again = finished.restart()

        assertEquals(0, again.index)
        assertEquals(0, again.known)
        assertEquals(cards.toSet(), again.order.toSet())
        assertFalse(again.finished)
    }
}
