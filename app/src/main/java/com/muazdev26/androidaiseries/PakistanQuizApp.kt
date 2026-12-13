package com.muazdev26.androidaiseries

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PakistanQuizApp(viewModel: QuizViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
            when (state.destination) {
                QuizDestination.Categories -> CategoryScreen(
                    state = state,
                    onCategorySelected = viewModel::selectCategory,
                    onTopicChanged = viewModel::onCustomTopicChange,
                    onStartQuiz = viewModel::startSelectedTopic
                )

                QuizDestination.Question -> {
                    val question = state.questions.getOrNull(state.questionIndex)
                    if (question != null) {
                        QuestionScreen(
                            state = state,
                            question = question,
                            onBack = viewModel::playAgain,
                            onAnswerSelected = viewModel::answer,
                            onUseFiftyFifty = viewModel::fiftyFifty,
                            onAskFriend = viewModel::askFriend,
                            onContinue = viewModel::continueAfterAnswer,
                            onReport = viewModel::reportIncorrectQuestion
                        )
                    }
                }

                QuizDestination.Result -> ResultScreen(
                    state = state,
                    onShare = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, viewModel.shareText())
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share your result"))
                    },
                    onPlayAgain = viewModel::playAgain
                )
            }
        }
    }
}