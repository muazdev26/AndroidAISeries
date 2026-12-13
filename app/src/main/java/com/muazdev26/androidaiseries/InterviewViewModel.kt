package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.ai.type.GenerateContentResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface InterviewRoute {
    data object Setup : InterviewRoute
    data object Interview : InterviewRoute
    data object Scorecard : InterviewRoute
}

data class InterviewMessage(
    val text: String,
    val isInterviewer: Boolean
)

data class InterviewScorecard(
    val reply: String,
    val usage: Usage,
    val feedback: InterviewFeedback?
)

data class InterviewUiState(
    val route: InterviewRoute = InterviewRoute.Setup,
    val topic: String = "Compose",
    val level: String = "Mid",
    val questionNumber: Int = 1,
    val answersSubmitted: Int = 0,
    val messages: List<InterviewMessage> = emptyList(),
    val answer: String = "",
    val isWaiting: Boolean = false,
    val error: AiRequestState.Error? = null,
    val totalUsage: Usage = Usage(),
    val requestInputTokens: List<Long> = emptyList(),
    val fullMemoryScorecard: InterviewScorecard? = null,
    val lastThreeScorecard: InterviewScorecard? = null
)

class InterviewViewModel : ViewModel() {
    private var interview: Interview? = null
    private var requestJob: Job? = null
    private var pendingFullMemoryResult: PendingFullMemoryResult? = null

    private val _uiState = MutableStateFlow(InterviewUiState())
    val uiState = _uiState.asStateFlow()

    fun selectTopic(topic: String) {
        _uiState.update { it.copy(topic = topic) }
    }

    fun selectLevel(level: String) {
        _uiState.update { it.copy(level = level) }
    }

    fun onAnswerChange(answer: String) {
        if (pendingFullMemoryResult?.answer != answer.trim()) pendingFullMemoryResult = null
        _uiState.update { it.copy(answer = answer) }
    }

    fun start(topic: String, level: String) {
        if (requestJob?.isActive == true) return

        interview = null
        pendingFullMemoryResult = null
        _uiState.value = InterviewUiState(
            route = InterviewRoute.Interview,
            topic = topic,
            level = level
        )
        requestInitialQuestion()
    }

    fun submit(answer: String) {
        val state = _uiState.value
        val cleanAnswer = answer.trim()
        if (state.route != InterviewRoute.Interview || state.isWaiting || cleanAnswer.isEmpty()) return

        _uiState.update { it.copy(answer = answer, error = null) }
        launchRequest {
            val currentInterview = getInterview()
            val answerNumber = _uiState.value.answersSubmitted + 1
            val message = "Answer $answerNumber of $QUESTION_COUNT: $cleanAnswer"

            if (answerNumber == QUESTION_COUNT) {
                val fullMemory = pendingFullMemoryResult
                    ?.takeIf { it.answer == cleanAnswer }
                    ?.scorecard
                    ?: ask(message, Memory.FULL).also {
                        pendingFullMemoryResult = PendingFullMemoryResult(cleanAnswer, it)
                    }
                val lastThree = ask(message, Memory.LAST_3)

                _uiState.update {
                    it.copy(
                        route = InterviewRoute.Scorecard,
                        messages = it.messages + InterviewMessage(cleanAnswer, isInterviewer = false),
                        answer = "",
                        answersSubmitted = answerNumber,
                        fullMemoryScorecard = fullMemory,
                        lastThreeScorecard = lastThree
                    )
                }
            } else {
                val result = ask(message, Memory.FULL)
                currentInterview.remember(message, result.reply)
                _uiState.update {
                    it.copy(
                        messages = it.messages +
                            InterviewMessage(cleanAnswer, isInterviewer = false) +
                            InterviewMessage(result.reply, isInterviewer = true),
                        answer = "",
                        answersSubmitted = answerNumber,
                        questionNumber = answerNumber + 1
                    )
                }
            }
        }
    }

    fun retry() {
        val state = _uiState.value
        if (state.route != InterviewRoute.Interview || state.isWaiting) return
        if (state.messages.isEmpty()) {
            requestInitialQuestion()
        } else {
            submit(state.answer)
        }
    }

    fun newInterview() {
        requestJob?.cancel()
        interview = null
        pendingFullMemoryResult = null
        _uiState.value = InterviewUiState()
    }

    private fun requestInitialQuestion() {
        launchRequest {
            val currentInterview = getInterview()
            val prompt = "I'm ready. Ask question 1."
            val result = ask(prompt, Memory.FULL)
            currentInterview.remember(prompt, result.reply)
            _uiState.update {
                it.copy(messages = listOf(InterviewMessage(result.reply, isInterviewer = true)))
            }
        }
    }

    private fun launchRequest(action: suspend () -> Unit) {
        if (requestJob?.isActive == true) return
        _uiState.update { it.copy(isWaiting = true, error = null) }
        requestJob = viewModelScope.launch {
            try {
                action()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val aiError = exception.toAiError()
                _uiState.update {
                    it.copy(error = AiRequestState.Error(aiError.message))
                }
            } finally {
                _uiState.update { it.copy(isWaiting = false) }
                requestJob = null
            }
        }
    }

    private fun getInterview(): Interview = interview ?: Interview(
        modelFor(_uiState.value.topic, _uiState.value.level)
    ).also { interview = it }

    private suspend fun ask(message: String, memory: Memory): InterviewScorecard {
        val response: GenerateContentResponse = getInterview().ask(message, memory)
        val usage = response.usage()

        _uiState.update {
            it.copy(
                totalUsage = it.totalUsage + usage,
                requestInputTokens = it.requestInputTokens + usage.input
            )
        }
        val reply = response.text?.takeIf(String::isNotBlank)
            ?: throw IllegalStateException("The interviewer returned an empty reply.")
        return InterviewScorecard(reply, usage, parseInterviewFeedback(reply))
    }

    private data class PendingFullMemoryResult(
        val answer: String,
        val scorecard: InterviewScorecard
    )

    private companion object {
        const val QUESTION_COUNT = 5
    }
}