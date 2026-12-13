package com.muazdev26.androidaiseries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muazdev26.androidaiseries.ui.theme.AndroidAISeriesTheme
import com.muazdev26.androidaiseries.ui.theme.QuizCorrect
import com.muazdev26.androidaiseries.ui.theme.QuizGold
import com.muazdev26.androidaiseries.ui.theme.QuizLightCorrect
import com.muazdev26.androidaiseries.ui.theme.QuizLightGold
import com.muazdev26.androidaiseries.ui.theme.QuizLightWrong
import com.muazdev26.androidaiseries.ui.theme.QuizWrong

@Composable
fun CategoryScreen(
    state: QuizUiState,
    onCategorySelected: (String) -> Unit,
    onTopicChanged: (String) -> Unit,
    onStartQuiz: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ShowBrand()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Baazi-e-Ilm",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text("بازیِ علم", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Test your knowledge. How far can you go?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionEyebrow(text = "CHOOSE YOUR ARENA")
            quizCategories.chunked(2).forEach { rowCategories ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowCategories.forEach { category ->
                        CategoryTile(
                            title = category,
                            selected = state.selectedCategory == category && state.customTopic.isBlank(),
                            enabled = !state.isLoading,
                            onClick = { onCategorySelected(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowCategories.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        OutlinedTextField(
            value = state.customTopic,
            onValueChange = onTopicChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Or enter your own topic...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            enabled = !state.isLoading,
        )

        state.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyLarge)
                    OutlinedButton(onClick = onStartQuiz, enabled = !state.isLoading) {
                        Text("Retry")
                    }
                }
            }
        }

        Button(
            onClick = onStartQuiz,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = !state.isLoading && (state.selectedCategory.isNotBlank() || state.customTopic.isNotBlank()),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Preparing your questions...", fontSize = 16.sp)
            } else {
                Text("Start Quiz", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "10 questions · 2 lifelines · one unforgettable run",
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CategoryTile(
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedColor = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizGold else QuizLightGold
    Surface(
        modifier = modifier.height(58.dp).clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) selectedColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier.size(7.dp).background(
                    color = if (selected) selectedColor else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                )
            )
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuestionScreen(
    state: QuizUiState,
    question: QuizQuestion,
    onBack: () -> Unit,
    onAnswerSelected: (Int) -> Unit,
    onUseFiftyFifty: () -> Unit,
    onAskFriend: () -> Unit,
    onContinue: () -> Unit,
    onReport: () -> Unit
) {
    val questionNumber = state.questionIndex + 1
    val revealed = state.selectedAnswerIndex != null
    val answeredCorrectly = state.selectedAnswerIndex == question.correctAnswerIndex
    val accent = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizGold else QuizLightGold

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShowBrand(compact = true, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
                Text("EXIT QUIZ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionEyebrow(text = "QUESTION ${questionNumber.toString().padStart(2, '0')} / ${state.questions.size}")
                Text(
                    text = "Rs. ${formatRupees(prizes[state.questionIndex])}",
                    color = accent,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = state.selectedCategory.uppercase(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        PrizeLadder(currentStep = state.questionIndex, accent = accent)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionEyebrow(text = "${question.category.uppercase()} · SINGLE ANSWER")
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 32.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.answers.forEachIndexed { index, answer ->
                AnswerOption(
                    label = ('A' + index).toString(),
                    answer = answer,
                    selected = state.selectedAnswerIndex == index,
                    correct = index == question.correctAnswerIndex,
                    revealed = revealed,
                    eliminated = index in state.eliminatedAnswerIndexes,
                    onClick = { onAnswerSelected(index) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onUseFiftyFifty,
                enabled = !state.usedFiftyFifty && !revealed,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("50:50", fontWeight = FontWeight.Bold)
                if (state.usedFiftyFifty) Text("  USED", fontSize = 10.sp)
            }
            OutlinedButton(
                onClick = onAskFriend,
                enabled = !state.usedAskFriend && !state.isFriendHintLoading && !revealed,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (state.isFriendHintLoading) "ASKING..." else "ASK A FRIEND",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                if (state.usedAskFriend) Text("  USED", fontSize = 10.sp)
            }
        }

        state.friendHintError?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        state.friendHint?.let { hint ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SectionEyebrow(text = "YOUR FRIEND THINKS")
                    Text(hint, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (revealed) {
            val feedback = if (answeredCorrectly) "That is correct." else "Not quite. The right answer is ${question.answers[question.correctAnswerIndex]}."
            Text(
                text = feedback,
                color = if (answeredCorrectly) correctColor() else wrongColor(),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyLarge
            )
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (answeredCorrectly && questionNumber < state.questions.size) "Continue to Question ${questionNumber + 1}"
                    else "See Your Result",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TextButton(
            onClick = onReport,
            enabled = !state.reportedQuestion,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(state.reportMessage ?: "Report incorrect question")
        }
    }
}

@Composable
private fun AnswerOption(
    label: String,
    answer: String,
    selected: Boolean,
    correct: Boolean,
    revealed: Boolean,
    eliminated: Boolean,
    onClick: () -> Unit
) {
    val color = when {
        revealed && correct -> correctColor()
        revealed && selected -> wrongColor()
        selected -> if (MaterialTheme.colorScheme.background.red < 0.1f) QuizGold else QuizLightGold
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val background = when {
        revealed && correct -> color.copy(alpha = 0.14f)
        revealed && selected -> color.copy(alpha = 0.14f)
        selected -> color.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surface
    }
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).clickable(enabled = !revealed && !eliminated, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(if (selected || (revealed && correct)) 1.5.dp else 1.dp, color.copy(alpha = if (eliminated) 0.35f else 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp).background(
                    color = color.copy(alpha = if (selected || (revealed && correct)) 0.18f else 0.1f),
                    shape = CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(
                text = if (eliminated) "Option eliminated" else answer,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (eliminated) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (eliminated) TextDecoration.LineThrough else TextDecoration.None
            )
            if (revealed && (correct || selected)) {
                Text(if (correct) "CORRECT" else "YOUR PICK", color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ResultScreen(
    state: QuizUiState,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit
) {
    val accent = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizGold else QuizLightGold
    val isChampion = state.questions.isNotEmpty() && state.correctAnswers == state.questions.size
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ShowBrand()
        Box(
            modifier = Modifier.size(76.dp).background(accent.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("✦", color = accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionEyebrow(text = if (isChampion) "A CHAMPION IS CROWNED" else "FINAL RESULT")
            Text(
                text = if (isChampion) "Incredible run!" else if (state.prizeWon > 0) "You won Rs. ${formatRupees(state.prizeWon)}!" else "A brilliant effort.",
                color = accent,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (isChampion) {
                Text("Rs. ${formatRupees(state.prizeWon)} is yours.", style = MaterialTheme.typography.bodyLarge)
            }
            Text(state.selectedCategory, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResultStat(value = "${state.correctAnswers}", label = "CORRECT")
                ResultStat(value = "${state.questionsAttempted}", label = "ATTEMPTED")
                ResultStat(value = "${state.questions.size}", label = "TOTAL")
            }
        }

        state.lastIncorrectQuestion?.let { question ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionEyebrow(text = "THE QUESTION THAT ENDED YOUR RUN")
                    Text(question.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    ResultAnswerLine(label = "YOUR ANSWER", answer = state.lastSelectedAnswer.orEmpty(), color = wrongColor())
                    ResultAnswerLine(
                        label = "CORRECT ANSWER",
                        answer = question.answers[question.correctAnswerIndex],
                        color = correctColor()
                    )
                    Text(question.explanation, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Button(
            onClick = onShare,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Share Result", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Play Again", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "Baazi-e-Ilm · The next question is waiting.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ResultStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ResultAnswerLine(label: String, answer: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SectionEyebrow(text = label)
        Text(answer, color = color, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PrizeLadder(currentStep: Int, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                prizes.indices.forEach { index ->
                    val stepColor = when {
                        index < currentStep -> correctColor()
                        index == currentStep -> accent
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .background(stepColor, RoundedCornerShape(5.dp))
                    )
                }
            }
            Text(
                "PRIZE LADDER · RS",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                prizes.indices.forEach { index ->
                    Text(
                        text = formatPrizeStep(prizes[index]),
                        color = when {
                            index == currentStep -> accent
                            index < currentStep -> correctColor()
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontSize = 9.sp,
                        fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SAFE MARK · 05", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Text("10 QUESTIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatPrizeStep(amount: Long): String {
    return if (amount < 100_000L) {
        val thousands = amount / 1_000
        val remainder = amount % 1_000
        "${thousands}${if (remainder == 0L) "" else ".${remainder / 100}"}K"
    } else {
        val lakhs = amount / 100_000
        val remainder = amount % 100_000
        "${lakhs}${if (remainder == 0L) "" else ".${remainder / 10_000}"}L"
    }
}

@Composable
private fun ShowBrand(compact: Boolean = false, modifier: Modifier = Modifier) {
    val accent = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizGold else QuizLightGold
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(if (compact) 38.dp else 44.dp).background(accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("ب", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text("BAAZI-E-ILM", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("بازیِ علم · QUIZ SHOW", fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionEyebrow(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp
    )
}

@Composable
private fun correctColor(): Color = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizCorrect else QuizLightCorrect

@Composable
private fun wrongColor(): Color = if (MaterialTheme.colorScheme.background.red < 0.1f) QuizWrong else QuizLightWrong

@Composable
private fun QuizPreviewSurface(content: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        content()
    }
}

@Preview(name = "Categories · Light", showBackground = true)
@Composable
private fun CategoryScreenLightPreview() = AndroidAISeriesTheme(darkTheme = false) {
    QuizPreviewSurface { CategoryScreen(QuizUiState(), {}, {}, {}) }
}

@Preview(name = "Categories · Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryScreenDarkPreview() = AndroidAISeriesTheme(darkTheme = true) {
    QuizPreviewSurface { CategoryScreen(QuizUiState(), {}, {}, {}) }
}

@Preview(name = "Question · Light", showBackground = true)
@Composable
private fun QuestionScreenLightPreview() = AndroidAISeriesTheme(darkTheme = false) {
    QuizPreviewSurface {
        QuestionScreen(
            state = QuizUiState(
                destination = QuizDestination.Question,
                questions = quizPreviewQuestions,
                questionIndex = 6
            ),
            question = quizPreviewQuestions[6],
            onBack = {}, onAnswerSelected = {}, onUseFiftyFifty = {}, onAskFriend = {}, onContinue = {}, onReport = {}
        )
    }
}

@Preview(name = "Question · Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuestionScreenDarkPreview() = AndroidAISeriesTheme(darkTheme = true) {
    QuizPreviewSurface {
        QuestionScreen(
            state = QuizUiState(
                destination = QuizDestination.Question,
                questions = quizPreviewQuestions,
                questionIndex = 6
            ),
            question = quizPreviewQuestions[6],
            onBack = {}, onAnswerSelected = {}, onUseFiftyFifty = {}, onAskFriend = {}, onContinue = {}, onReport = {}
        )
    }
}

@Preview(name = "Result · Light", showBackground = true)
@Composable
private fun ResultScreenLightPreview() = AndroidAISeriesTheme(darkTheme = false) {
    QuizPreviewSurface {
        ResultScreen(
            state = QuizUiState(
                destination = QuizDestination.Result,
                selectedCategory = "Pakistan History",
                questions = quizPreviewQuestions,
                questionsAttempted = 7,
                correctAnswers = 6,
                prizeWon = 25_000,
                lastIncorrectQuestion = quizPreviewQuestions[6],
                lastSelectedAnswer = quizPreviewQuestions[6].answers[0]
            ),
            onShare = {}, onPlayAgain = {}
        )
    }
}

@Preview(name = "Result · Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultScreenDarkPreview() = AndroidAISeriesTheme(darkTheme = true) {
    QuizPreviewSurface {
        ResultScreen(
            state = QuizUiState(
                destination = QuizDestination.Result,
                selectedCategory = "Pakistan History",
                questions = quizPreviewQuestions,
                questionsAttempted = 7,
                correctAnswers = 6,
                prizeWon = 25_000,
                lastIncorrectQuestion = quizPreviewQuestions[6],
                lastSelectedAnswer = quizPreviewQuestions[6].answers[0]
            ),
            onShare = {}, onPlayAgain = {}
        )
    }
}