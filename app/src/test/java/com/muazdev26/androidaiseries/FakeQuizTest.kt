package com.muazdev26.androidaiseries

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeQuizTest {
    @Test
    fun questionsAreValidAndShufflingPreservesTheCorrectChoice() {
        assertEquals(QUESTION_COUNT, quizPreviewQuestions.size)
        assertTrue(quizPreviewQuestions.isValid())

        val question = quizPreviewQuestions.first()
        val shuffled = question.shuffled()
        assertEquals(question.answers[question.correctAnswerIndex], shuffled.answers[shuffled.correctAnswerIndex])
        assertTrue(shuffled.isValid())
    }

    @Test
    fun seventhPrizeIsOneLakhAndTopPrizeUsesPakistaniGrouping() {
        assertEquals(100_000L, prizes[6])
        assertEquals("1,00,000", formatRupees(prizes[6]))
        assertEquals(10_000_000L, prizes.last())
        assertEquals("1,00,00,000", formatRupees(prizes.last()))
    }
}