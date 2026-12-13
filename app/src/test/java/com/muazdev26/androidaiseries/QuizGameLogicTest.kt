package com.muazdev26.androidaiseries

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizGameLogicTest {
    @Test
    fun fiftyFiftyRemovesTwoWrongAnswersAndCannotBeReused() {
        val question = quizPreviewQuestions.first()
        val used = QuizUiState(questions = quizPreviewQuestions).useFiftyFifty(question)

        assertTrue(used.usedFiftyFifty)
        assertEquals(2, used.eliminatedAnswerIndexes.size)
        assertFalse(question.correctAnswerIndex in used.eliminatedAnswerIndexes)
        assertEquals(used, used.useFiftyFifty(quizPreviewQuestions[1]))
    }

    @Test
    fun answerSelectionLocksTheQuestionAndTracksIncorrectResponse() {
        val question = quizPreviewQuestions.first()
        val initial = QuizUiState(questions = quizPreviewQuestions)
        val wrongAnswer = (question.correctAnswerIndex + 1) % question.answers.size
        val answered = initial.selectAnswer(question, wrongAnswer)

        assertEquals(answered, answered.selectAnswer(question, question.correctAnswerIndex))
        assertEquals(1, answered.questionsAttempted)
        assertEquals(question, answered.lastIncorrectQuestion)
        assertEquals(question.answers[wrongAnswer], answered.lastSelectedAnswer)
    }

    @Test
    fun correctAnswerAdvancesAndResetsPerQuestionLifelineEffects() {
        val question = quizPreviewQuestions[2]
        val state = QuizUiState(
            questionIndex = 2,
            questions = quizPreviewQuestions,
            usedAskFriend = true,
            friendHint = "A preview hint"
        )
            .useFiftyFifty(question)
            .selectAnswer(question, question.correctAnswerIndex)
            .continueAfterAnswer()

        assertEquals(3, state.questionIndex)
        assertNull(state.selectedAnswerIndex)
        assertTrue(state.eliminatedAnswerIndexes.isEmpty())
        assertNull(state.friendHint)
        assertTrue(state.usedFiftyFifty)
        assertTrue(state.usedAskFriend)
        assertEquals(1, state.correctAnswers)
    }

    @Test
    fun incorrectAnswerShowsResultAndAwardsSafePrizeWhenReached() {
        val question = quizPreviewQuestions[5]
        val wrongAnswer = (question.correctAnswerIndex + 1) % question.answers.size
        val result = QuizUiState(
            questionIndex = 5,
            correctAnswers = 5,
            questions = quizPreviewQuestions
        )
            .selectAnswer(question, wrongAnswer)
            .continueAfterAnswer()

        assertEquals(QuizDestination.Result, result.destination)
        assertEquals(25_000L, result.prizeWon)
        assertEquals(question, result.lastIncorrectQuestion)
        assertEquals(question.answers[wrongAnswer], result.lastSelectedAnswer)
    }

    @Test
    fun allTenCorrectAnswersWinOneCrore() {
        var state = QuizUiState(questions = quizPreviewQuestions)
        repeat(QUESTION_COUNT) {
            val question = state.questions[state.questionIndex]
            state = state.selectAnswer(question, question.correctAnswerIndex)
            if (state.questionIndex < state.questions.lastIndex) {
                state = state.continueAfterAnswer()
            }
        }

        val result = state.continueAfterAnswer()

        assertEquals(QUESTION_COUNT, result.correctAnswers)
        assertEquals(QuizDestination.Result, result.destination)
        assertEquals(10_000_000L, result.prizeWon)
    }

    @Test
    fun startQuizUsesCustomTopicAndResetsProgress() {
        val state = QuizUiState(
            selectedCategory = "Pakistan History",
            questionIndex = 6,
            correctAnswers = 4,
            questionsAttempted = 6,
            usedAskFriend = true
        ).startQuiz("  Cricket  ")

        assertEquals("Cricket", state.selectedCategory)
        assertEquals(0, state.questionIndex)
        assertEquals(0, state.correctAnswers)
        assertEquals(0, state.questionsAttempted)
        assertFalse(state.usedAskFriend)
        assertTrue(state.isLoading)
    }
}