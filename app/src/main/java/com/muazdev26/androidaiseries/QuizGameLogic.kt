package com.muazdev26.androidaiseries

fun QuizUiState.startQuiz(topic: String): QuizUiState = copy(
    destination = QuizDestination.Categories,
    selectedCategory = topic.trim(),
    customTopic = "",
    isLoading = true,
    error = null,
    questions = emptyList(),
    questionIndex = 0,
    selectedAnswerIndex = null,
    usedFiftyFifty = false,
    usedAskFriend = false,
    isFriendHintLoading = false,
    friendHintError = null,
    eliminatedAnswerIndexes = emptySet(),
    friendHint = null,
    correctAnswers = 0,
    questionsAttempted = 0,
    reportedQuestion = false,
    reportMessage = null,
    lastIncorrectQuestion = null,
    lastSelectedAnswer = null,
    prizeWon = 0L
)

fun QuizUiState.selectAnswer(question: QuizQuestion, answerIndex: Int): QuizUiState {
    if (
        selectedAnswerIndex != null ||
        answerIndex !in question.answers.indices ||
        answerIndex in eliminatedAnswerIndexes
    ) return this

    val correct = answerIndex == question.correctAnswerIndex
    val updatedCorrectAnswers = correctAnswers + if (correct) 1 else 0
    return copy(
        selectedAnswerIndex = answerIndex,
        correctAnswers = updatedCorrectAnswers,
        questionsAttempted = questionsAttempted + 1,
        prizeWon = when {
            correct && questionIndex == questions.lastIndex -> prizes.last()
            correct -> prizes[questionIndex]
            updatedCorrectAnswers >= 5 -> prizes[4]
            else -> 0L
        },
        lastIncorrectQuestion = if (correct) null else question,
        lastSelectedAnswer = if (correct) null else question.answers[answerIndex]
    )
}

fun QuizUiState.useFiftyFifty(question: QuizQuestion): QuizUiState {
    if (usedFiftyFifty || selectedAnswerIndex != null) return this

    return copy(
        usedFiftyFifty = true,
        eliminatedAnswerIndexes = question.fiftyFifty()
    )
}

fun QuizUiState.continueAfterAnswer(): QuizUiState {
    val question = questions.getOrNull(questionIndex) ?: return this
    val answeredCorrectly = selectedAnswerIndex == question.correctAnswerIndex
    if (answeredCorrectly && questionIndex < questions.lastIndex) {
        return copy(
            questionIndex = questionIndex + 1,
            selectedAnswerIndex = null,
            eliminatedAnswerIndexes = emptySet(),
            friendHint = null,
            friendHintError = null,
            isFriendHintLoading = false,
            reportedQuestion = false,
            reportMessage = null
        )
    }

    return copy(
        destination = QuizDestination.Result,
        prizeWon = if (answeredCorrectly) prizes.last() else prizeWon
    )
}