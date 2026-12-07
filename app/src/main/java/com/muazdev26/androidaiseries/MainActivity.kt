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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        topBar = {
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.statusBarsPadding()
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Gemini") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Sampling playground") }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Roast My Code") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTabIndex) {
                0 -> GeminiScreen()
                1 -> SamplingPlaygroundScreen()
                else -> RoastMyCodeScreen()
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