package com.muazdev26.androidaiseries

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

private val NotebookBackground = Color(0xFFFBF7EE)
private val NotebookInk = Color(0xFF073042)
private val NotebookGreen = Color(0xFF157447)
private val NotebookBlue = Color(0xFF2747D4)
private val NotebookWarning = Color(0xFFB3541E)

private val LightInterviewColors = lightColorScheme(
    primary = NotebookGreen,
    onPrimary = Color.White,
    secondary = NotebookBlue,
    onSecondary = Color.White,
    tertiary = NotebookWarning,
    background = NotebookBackground,
    onBackground = NotebookInk,
    surface = NotebookBackground,
    onSurface = NotebookInk,
    outline = Color(0xFFB7C7BC),
    outlineVariant = Color(0xFFD9E0D7)
)

private val DarkInterviewColors = darkColorScheme(
    primary = Color(0xFF80C99E),
    onPrimary = Color(0xFF073A29),
    secondary = Color(0xFFAAB7FF),
    onSecondary = Color(0xFF14235D),
    tertiary = Color(0xFFF0A271),
    background = Color(0xFF14221E),
    onBackground = Color(0xFFE2ECE5),
    surface = Color(0xFF1C2D27),
    onSurface = Color(0xFFE2ECE5),
    outline = Color(0xFF62776B),
    outlineVariant = Color(0xFF40564A)
)

private val InterviewTopics = listOf("Compose", "Coroutines", "Architecture", "Performance", "Testing")
private val InterviewLevels = listOf("Junior", "Mid", "Senior")
private const val TOTAL_QUESTIONS = 5
private const val SCORECARD_FOOTER = "Interviewed by my own AI app · #31DaysOfAndroidAI"

@Composable
fun MockInterviewerScreen(
    modifier: Modifier = Modifier,
    viewModel: InterviewViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var shareError by remember { mutableStateOf<String?>(null) }

    InterviewTheme {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (uiState.route) {
                InterviewRoute.Setup -> SetupScreen(
                    uiState = uiState,
                    modifier = Modifier.fillMaxSize(),
                    onTopicSelected = viewModel::selectTopic,
                    onLevelSelected = viewModel::selectLevel,
                    onStartInterview = { viewModel.start(uiState.topic, uiState.level) }
                )

                InterviewRoute.Interview -> InterviewScreenContent(
                    uiState = uiState,
                    modifier = Modifier.fillMaxSize(),
                    onAnswerChanged = viewModel::onAnswerChange,
                    onSend = { viewModel.submit(uiState.answer) },
                    onRetry = viewModel::retry
                )

                InterviewRoute.Scorecard -> ScorecardScreen(
                    uiState = uiState,
                    modifier = Modifier.fillMaxSize(),
                    graphicsLayer = graphicsLayer,
                    shareError = shareError,
                    onShare = {
                        shareError = null
                        coroutineScope.launch {
                            try {
                                val image = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                val directory = File(context.cacheDir, "interview_cards")
                                if (!directory.exists() && !directory.mkdirs()) {
                                    throw IOException("Could not create the scorecard cache directory.")
                                }
                                val imageFile = File(directory, "scorecard-${System.currentTimeMillis()}.png")
                                withContext(Dispatchers.IO) {
                                    imageFile.outputStream().use { output ->
                                        if (!image.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                                            throw IOException("Could not save the scorecard image.")
                                        }
                                    }
                                }
                                val imageUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    imageFile
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, imageUri)
                                    clipData = ClipData.newUri(context.contentResolver, "Interview scorecard", imageUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share your scorecard"))
                            } catch (exception: Exception) {
                                shareError = exception.localizedMessage ?: "Could not share the scorecard."
                            }
                        }
                    },
                    onNewInterview = {
                        shareError = null
                        viewModel.newInterview()
                    }
                )
            }
        }
    }
}

@Composable
private fun InterviewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val defaultTypography = Typography()
    val interviewTypography = defaultTypography.copy(
        bodyLarge = defaultTypography.bodyLarge.copy(fontSize = 16.sp),
        bodyMedium = defaultTypography.bodyMedium.copy(fontSize = 16.sp),
        bodySmall = defaultTypography.bodySmall.copy(fontSize = 16.sp),
        labelLarge = defaultTypography.labelLarge.copy(fontSize = 16.sp),
        labelMedium = defaultTypography.labelMedium.copy(fontSize = 16.sp),
        labelSmall = defaultTypography.labelSmall.copy(fontSize = 16.sp)
    )
    MaterialTheme(
        colorScheme = if (darkTheme) DarkInterviewColors else LightInterviewColors,
        typography = interviewTypography,
        content = content
    )
}

@Composable
private fun SetupScreen(
    uiState: InterviewUiState,
    modifier: Modifier = Modifier,
    onTopicSelected: (String) -> Unit,
    onLevelSelected: (String) -> Unit,
    onStartInterview: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ready for your interview?", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Pick a focus and settle in. This is your space to practice.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            ChoiceSection(title = "Choose a topic") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InterviewTopics.forEach { topic ->
                        FilterChip(
                            selected = uiState.topic == topic,
                            onClick = { onTopicSelected(topic) },
                            label = { Text(topic) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            ChoiceSection(title = "Choose your level") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InterviewLevels.forEach { level ->
                        FilterChip(
                            selected = uiState.level == level,
                            onClick = { onLevelSelected(level) },
                            label = { Text(level) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = onStartInterview,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Start interview")
        }
    }
}

@Composable
private fun ChoiceSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

@Composable
private fun InterviewScreenContent(
    uiState: InterviewUiState,
    modifier: Modifier = Modifier,
    onAnswerChanged: (String) -> Unit,
    onSend: () -> Unit,
    onRetry: () -> Unit
) {
    val conversationScroll = rememberScrollState()
    LaunchedEffect(uiState.messages.size, uiState.isWaiting) {
        conversationScroll.animateScrollTo(conversationScroll.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Question ${uiState.questionNumber} of $TOTAL_QUESTIONS",
                style = MaterialTheme.typography.titleLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..TOTAL_QUESTIONS).forEach { step ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        if (step <= uiState.questionNumber) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(formatUsage(uiState.totalUsage), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val maxInputTokens = uiState.requestInputTokens.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
                    uiState.requestInputTokens.forEach { inputTokens ->
                        val progress = (inputTokens / maxInputTokens).coerceIn(0.08f, 1f)
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(conversationScroll),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.messages.forEach { message ->
                MessageBubble(message)
            }
            if (uiState.isWaiting) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    AnimatedWaitingDots()
                }
            }
        }

        uiState.error?.let { error ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = error,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Retry")
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = uiState.answer,
                onValueChange = onAnswerChanged,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Write your answer…") },
                minLines = 2,
                maxLines = 4,
                enabled = !uiState.isWaiting,
                shape = RoundedCornerShape(16.dp)
            )
            Button(
                onClick = onSend,
                enabled = uiState.answer.isNotBlank() && !uiState.isWaiting,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
private fun MessageBubble(message: InterviewMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isInterviewer) Arrangement.Start else Arrangement.End
    ) {
        Card(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (message.isInterviewer) MaterialTheme.colorScheme.outlineVariant
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isInterviewer) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.primary,
                contentColor = if (message.isInterviewer) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onPrimary
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Text(
                message.text,
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun AnimatedWaitingDots() {
    val transition = rememberInfiniteTransition(label = "waiting dots")
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 550, delayMillis = index * 140),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "waiting dot $index"
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
        }
    }
}

@Composable
private fun ScorecardScreen(
    uiState: InterviewUiState,
    modifier: Modifier = Modifier,
    graphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    shareError: String?,
    onShare: () -> Unit,
    onNewInterview: () -> Unit
) {
    val fullMemory = uiState.fullMemoryScorecard
    val lastThree = uiState.lastThreeScorecard
    val parsedScore = fullMemory?.feedback?.score?.substringBefore('/')?.trim()?.toIntOrNull()
    val animatedScore by animateIntAsState(
        targetValue = parsedScore?.coerceIn(0, 10) ?: 0,
        animationSpec = tween(durationMillis = 1200),
        label = "score count up"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    graphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(graphicsLayer)
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Your scorecard", style = MaterialTheme.typography.headlineLarge)
            Text("A little reflection goes a long way.", style = MaterialTheme.typography.bodyLarge)

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    when {
                        parsedScore != null -> "$animatedScore/10"
                        fullMemory?.feedback != null -> fullMemory.feedback.score
                        else -> "—"
                    },
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Full memory",
                    modifier = Modifier.padding(bottom = 12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Text("Full memory feedback", style = MaterialTheme.typography.titleLarge)
            ScorecardFeedback(fullMemory, "Full memory")

            Text("Last 3 turns feedback", style = MaterialTheme.typography.titleLarge)
            ScorecardFeedback(lastThree, "Last 3 turns")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ComparisonCard(
                    title = "Full memory",
                    score = fullMemory?.feedback?.score ?: "—",
                    tokens = "${fullMemory?.usage?.input ?: 0} input tokens",
                    modifier = Modifier.weight(1f)
                )
                ComparisonCard(
                    title = "Last 3 turns",
                    score = lastThree?.feedback?.score ?: "—",
                    tokens = "${lastThree?.usage?.input ?: 0} input tokens",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                SCORECARD_FOOTER,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Share")
            }
            Button(
                onClick = onNewInterview,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("New interview")
            }
        }

        shareError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun ScorecardFeedback(scorecard: InterviewScorecard?, title: String) {
    val feedback = scorecard?.feedback
    if (feedback == null) {
        FeedbackCard("$title reply", scorecard?.reply ?: "No reply was returned.")
    } else {
        FeedbackCard("Strongest answer", feedback.strongest)
        FeedbackCard("Weakest answer", feedback.weakest)
        FeedbackCard("Study next", feedback.studyNext)
    }
}

private fun formatUsage(usage: Usage): String {
    val tokenCount = NumberFormat.getIntegerInstance(Locale.US).format(usage.input + usage.output)
    val cost = String.format(Locale.US, "\$%.4f", usage.usd)
    return "$tokenCount tokens · $cost"
}

@Composable
private fun FeedbackCard(title: String, details: String) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(details, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ComparisonCard(title: String, score: String, tokens: String, modifier: Modifier = Modifier) {
    OutlinedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(score, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(tokens, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(name = "Setup · Light", showBackground = true)
@Composable
private fun SetupScreenLightPreview() {
    InterviewTheme(darkTheme = false) {
        SetupScreen(InterviewUiState(), onTopicSelected = {}, onLevelSelected = {}, onStartInterview = {})
    }
}

@Preview(name = "Setup · Dark", showBackground = true)
@Composable
private fun SetupScreenDarkPreview() {
    InterviewTheme(darkTheme = true) {
        SetupScreen(InterviewUiState(), onTopicSelected = {}, onLevelSelected = {}, onStartInterview = {})
    }
}

@Preview(name = "Interview · Light", showBackground = true)
@Composable
private fun InterviewScreenLightPreview() {
    InterviewTheme(darkTheme = false) {
        InterviewScreenContent(
            uiState = InterviewUiState(
                route = InterviewRoute.Interview,
                questionNumber = 3,
                messages = previewMessages(),
                totalUsage = Usage(input = 840, output = 320),
                requestInputTokens = listOf(180, 260, 400)
            ),
            onAnswerChanged = {},
            onSend = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Interview · Dark", showBackground = true)
@Composable
private fun InterviewScreenDarkPreview() {
    InterviewTheme(darkTheme = true) {
        InterviewScreenContent(
            uiState = InterviewUiState(
                route = InterviewRoute.Interview,
                questionNumber = 3,
                messages = previewMessages(),
                totalUsage = Usage(input = 840, output = 320),
                requestInputTokens = listOf(180, 260, 400)
            ),
            onAnswerChanged = {},
            onSend = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Scorecard · Light", showBackground = true)
@Composable
private fun ScorecardScreenLightPreview() {
    InterviewTheme(darkTheme = false) {
        ScorecardScreen(
            uiState = previewScorecardState(),
            graphicsLayer = rememberGraphicsLayer(),
            shareError = null,
            onShare = {},
            onNewInterview = {}
        )
    }
}

@Preview(name = "Scorecard · Dark", showBackground = true)
@Composable
private fun ScorecardScreenDarkPreview() {
    InterviewTheme(darkTheme = true) {
        ScorecardScreen(
            uiState = previewScorecardState(),
            graphicsLayer = rememberGraphicsLayer(),
            shareError = null,
            onShare = {},
            onNewInterview = {}
        )
    }
}

private fun previewMessages() = listOf(
    InterviewMessage("How do you decide where state should live in a Compose screen?", true),
    InterviewMessage("I keep state close to where it is used, then hoist it when needed.", false),
    InterviewMessage("How would you keep a long-running operation through a configuration change?", true)
)

private fun previewScorecardState() = InterviewUiState(
    route = InterviewRoute.Scorecard,
    fullMemoryScorecard = previewScorecard("7/10", Usage(input = 1_240, output = 320)),
    lastThreeScorecard = previewScorecard("6/10", Usage(input = 420, output = 150))
)

private fun previewScorecard(score: String, usage: Usage) = InterviewScorecard(
    reply = "Score: $score\nStrongest: Clear explanation of state ownership.\n" +
        "Weakest: The example lacked a concrete trade-off.\n" +
        "Study next: Review state holders and lifecycle-aware collection.",
    usage = usage,
    feedback = InterviewFeedback(
        score = score,
        strongest = "You connected state ownership to the needs of the UI.",
        weakest = "A concrete trade-off would make the example stronger.",
        studyNext = "Review state holders, ViewModel scope, and lifecycle-aware collection."
    )
)