package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface QuizAiService {
    suspend fun newGame(topic: String): List<Question>?
    suspend fun askFriend(question: Question): String?
}

private object FirebaseQuizAiService : QuizAiService {
    override suspend fun newGame(topic: String): List<Question>? =
        com.muazdev26.androidaiseries.newGame(topic)

    override suspend fun askFriend(question: Question): String? =
        com.muazdev26.androidaiseries.askFriend(question)
}

class QuizViewModel(
    private val aiService: QuizAiService = FirebaseQuizAiService
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState = _uiState.asStateFlow()

    private val mutableReportedQuestions = mutableListOf<ReportedQuizQuestion>()
    val reportedQuestions: List<ReportedQuizQuestion>
        get() = mutableReportedQuestions.toList()

    private var generationJob: Job? = null
    private var friendHintJob: Job? = null

    fun selectCategory(category: String) {
        _uiState.update {
            if (it.isLoading) it else it.copy(selectedCategory = category, customTopic = "", error = null)
        }
    }

    fun onCustomTopicChange(topic: String) {
        _uiState.update { if (it.isLoading) it else it.copy(customTopic = topic, error = null) }
    }

    fun start(topic: String) {
        val normalizedTopic = topic.trim()
        if (normalizedTopic.isBlank() || _uiState.value.isLoading || generationJob?.isActive == true) return

        _uiState.update { it.startQuiz(normalizedTopic) }
        generationJob = viewModelScope.launch {
            try {
                val questions = aiService.newGame(normalizedTopic)
                if (questions == null || !questions.isValid()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = AiRequestState.Error("Those questions didn't pass our checks. Try again.")
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            destination = QuizDestination.Question,
                            questions = questions,
                            isLoading = false,
                            error = null
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val aiError = exception.toAiError()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = AiRequestState.Error(aiError.message)
                    )
                }
            }
        }
    }

    fun startSelectedTopic() {
        val state = _uiState.value
        start(state.customTopic.trim().ifBlank { state.selectedCategory })
    }

    fun answer(index: Int) {
        val state = _uiState.value
        val question = state.questions.getOrNull(state.questionIndex) ?: return
        if (state.destination != QuizDestination.Question || state.isLoading) return

        _uiState.update { current ->
            if (current.questions.getOrNull(current.questionIndex) != question) current
            else current.selectAnswer(question, index)
        }
    }

    fun fiftyFifty() {
        _uiState.update { state ->
            val question = state.questions.getOrNull(state.questionIndex) ?: return@update state
            if (state.destination != QuizDestination.Question || state.selectedAnswerIndex != null || state.usedFiftyFifty) {
                state
            } else {
                state.copy(usedFiftyFifty = true, eliminatedAnswerIndexes = question.fiftyFifty())
            }
        }
    }

    fun askFriend() {
        val state = _uiState.value
        val question = state.questions.getOrNull(state.questionIndex) ?: return
        if (
            state.destination != QuizDestination.Question || state.selectedAnswerIndex != null ||
            state.usedAskFriend || state.isFriendHintLoading || friendHintJob?.isActive == true
        ) return

        _uiState.update { current ->
            if (current.questions.getOrNull(current.questionIndex) != question) current
            else current.copy(isFriendHintLoading = true, friendHintError = null)
        }
        friendHintJob = viewModelScope.launch {
            try {
                val hint = aiService.askFriend(question)
                if (hint.isNullOrBlank()) throw IllegalStateException("No safe hint was returned")
                _uiState.update { current ->
                    if (current.questions.getOrNull(current.questionIndex) != question) current
                    else current.copy(
                        isFriendHintLoading = false,
                        usedAskFriend = true,
                        friendHint = hint,
                        friendHintError = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val aiError = exception.toAiError()
                _uiState.update { current ->
                    if (current.questions.getOrNull(current.questionIndex) != question) current
                    else current.copy(
                        isFriendHintLoading = false,
                        friendHintError = AiRequestState.Error(aiError.message)
                    )
                }
            }
        }
    }

    fun continueAfterAnswer() {
        _uiState.update(QuizUiState::continueAfterAnswer)
    }

    fun reportIncorrectQuestion() {
        val state = _uiState.value
        val question = state.questions.getOrNull(state.questionIndex) ?: return
        if (state.reportedQuestion || state.destination != QuizDestination.Question) return

        mutableReportedQuestions += ReportedQuizQuestion(state.selectedCategory, question)
        _uiState.update {
            if (it.questions.getOrNull(it.questionIndex) != question || it.reportedQuestion) it
            else it.copy(
                reportedQuestion = true,
                reportMessage = "Thanks for letting us know."
            )
        }
    }

    fun shareText(): String {
        val state = _uiState.value
        return "I reached Rs. ${formatRupees(state.prizeWon)} on Baazi-e-Ilm 💰 " +
            "Topic: ${state.selectedCategory} Can you beat me? #31DaysOfAndroidAI"
    }

    fun playAgain() {
        val category = _uiState.value.selectedCategory
        _uiState.value = QuizUiState(selectedCategory = category)
    }
}