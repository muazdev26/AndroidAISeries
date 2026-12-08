package com.muazdev26.androidaiseries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muazdev26.androidaiseries.ui.theme.AndroidAISeriesTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidAISeriesTheme {
                AndroidAISeriesApp()
            }
        }
    }
}

@Composable
private fun AndroidAISeriesApp() {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    icon = { NavigationDestinationIcon(0) },
                    label = { Text("Gemini") }
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    icon = { NavigationDestinationIcon(1) },
                    label = { Text("Sampling") }
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    icon = { NavigationDestinationIcon(2) },
                    label = { Text("Roast") }
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    icon = { NavigationDestinationIcon(3) },
                    label = { Text("Interview") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTabIndex) {
                0 -> GeminiScreen()
                1 -> SamplingPlaygroundScreen()
                2 -> RoastMyCodeScreen()
                else -> MockInterviewerScreen()
            }
        }
    }
}

@Composable
private fun NavigationDestinationIcon(kind: Int) {
    val iconColor = LocalContentColor.current
    Canvas(modifier = Modifier.size(24.dp)) {
        val unit = size.minDimension / 24f
        val strokeWidth = 2f * unit

        when (kind) {
            0 -> {
                val sparkle = Path().apply {
                    moveTo(12f * unit, 3f * unit)
                    lineTo(14f * unit, 10f * unit)
                    lineTo(21f * unit, 12f * unit)
                    lineTo(14f * unit, 14f * unit)
                    lineTo(12f * unit, 21f * unit)
                    lineTo(10f * unit, 14f * unit)
                    lineTo(3f * unit, 12f * unit)
                    lineTo(10f * unit, 10f * unit)
                    close()
                }
                drawPath(sparkle, iconColor)
            }
            1 -> {
                listOf(6f, 12f, 18f).forEachIndexed { index, y ->
                    drawLine(
                        iconColor,
                        Offset(4f * unit, y * unit),
                        Offset(20f * unit, y * unit),
                        strokeWidth,
                        cap = StrokeCap.Round
                    )
                    val knobX = listOf(9f, 15f, 7f)[index] * unit
                    drawCircle(iconColor, 2.5f * unit, Offset(knobX, y * unit))
                }
            }
            2 -> {
                val code = Path().apply {
                    moveTo(9f * unit, 6f * unit)
                    lineTo(4f * unit, 12f * unit)
                    lineTo(9f * unit, 18f * unit)
                    moveTo(15f * unit, 6f * unit)
                    lineTo(20f * unit, 12f * unit)
                    lineTo(15f * unit, 18f * unit)
                    moveTo(14f * unit, 5f * unit)
                    lineTo(10f * unit, 19f * unit)
                }
                drawPath(code, iconColor, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            }
            else -> {
                val chat = Path().apply {
                    moveTo(5f * unit, 4f * unit)
                    lineTo(19f * unit, 4f * unit)
                    quadraticTo(21f * unit, 4f * unit, 21f * unit, 6f * unit)
                    lineTo(21f * unit, 15f * unit)
                    quadraticTo(21f * unit, 17f * unit, 19f * unit, 17f * unit)
                    lineTo(10f * unit, 17f * unit)
                    lineTo(6f * unit, 21f * unit)
                    lineTo(6f * unit, 17f * unit)
                    lineTo(5f * unit, 17f * unit)
                    quadraticTo(3f * unit, 17f * unit, 3f * unit, 15f * unit)
                    lineTo(3f * unit, 6f * unit)
                    quadraticTo(3f * unit, 4f * unit, 5f * unit, 4f * unit)
                    close()
                }
                drawPath(chat, iconColor, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                drawLine(iconColor, Offset(7f * unit, 9f * unit), Offset(17f * unit, 9f * unit), strokeWidth, cap = StrokeCap.Round)
                drawLine(iconColor, Offset(7f * unit, 13f * unit), Offset(14f * unit, 13f * unit), strokeWidth, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun GeminiScreen(viewModel: GeminiViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Gemini", style = MaterialTheme.typography.headlineMedium)
        Text("Ask a question and get a response from Gemini.")

        OutlinedTextField(
            value = uiState.prompt,
            onValueChange = viewModel::onPromptChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your prompt") },
            placeholder = { Text("What would you like to know?") },
            minLines = 4,
            maxLines = 8,
            enabled = !uiState.isLoading
        )

        Button(
            onClick = viewModel::sendPrompt,
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.prompt.isNotBlank() && !uiState.isLoading
        ) {
            Text(if (uiState.isLoading) "Sending…" else "Send")
        }

        if (uiState.isLoading) {
            OutlinedButton(
                onClick = viewModel::cancelGeneration,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }

        if (uiState.isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Text("Waiting for Gemini…")
            }
        }

        uiState.error?.let { error ->
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error
            )
        }

        uiState.reply?.let { reply ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gemini’s reply", style = MaterialTheme.typography.titleMedium)
                        uiState.tokenCount?.let { tokenCount ->
                            Text("$tokenCount prompt tokens", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Text(reply)
                    Text(
                        text = "TTFT: ${uiState.ttftMillis?.toString() ?: "—"} ms · Total: " +
                            "${uiState.totalTimeMillis?.let { String.format(Locale.US, "%.2f", it / 1000.0) } ?: "0.00"} s",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}