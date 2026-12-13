package com.muazdev26.androidaiseries

sealed interface QuizDestination {
    data object Categories : QuizDestination
    data object Question : QuizDestination
    data object Result : QuizDestination
}

data class QuizUiState(
    val destination: QuizDestination = QuizDestination.Categories,
    val selectedCategory: String = "Pakistan History",
    val customTopic: String = "",
    val isLoading: Boolean = false,
    val error: AiRequestState.Error? = null,
    val questions: List<Question> = emptyList(),
    val questionIndex: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val usedFiftyFifty: Boolean = false,
    val usedAskFriend: Boolean = false,
    val isFriendHintLoading: Boolean = false,
    val friendHintError: AiRequestState.Error? = null,
    val eliminatedAnswerIndexes: Set<Int> = emptySet(),
    val friendHint: String? = null,
    val correctAnswers: Int = 0,
    val questionsAttempted: Int = 0,
    val reportedQuestion: Boolean = false,
    val reportMessage: String? = null,
    val lastIncorrectQuestion: QuizQuestion? = null,
    val lastSelectedAnswer: String? = null,
    val prizeWon: Long = 0L
)

typealias QuizQuestion = Question

data class ReportedQuizQuestion(
    val topic: String,
    val question: Question
)