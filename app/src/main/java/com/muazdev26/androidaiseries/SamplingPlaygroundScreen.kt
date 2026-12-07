package com.muazdev26.androidaiseries

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SamplingPlaygroundScreen(viewModel: SamplingViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Sampling playground", style = MaterialTheme.typography.headlineMedium)
        Text(
            "The best thing about Android is that it's ___",
            style = MaterialTheme.typography.titleMedium
        )

        Column {
            Text("Temperature: ${String.format(Locale.US, "%.1f", uiState.temperature)}")
            Slider(
                value = uiState.temperature.toFloat(),
                onValueChange = viewModel::onTemperatureChange,
                valueRange = 0.1f..2.0f,
                steps = 18
            )
        }

        Column {
            Text("Top-K: ${uiState.topK}")
            Slider(
                value = uiState.topK.toFloat(),
                onValueChange = viewModel::onTopKChange,
                valueRange = 1f..Sampler.scores.size.toFloat(),
                steps = Sampler.scores.size - 2
            )
        }

        Column {
            Text("Top-P: ${String.format(Locale.US, "%.1f", uiState.topP)}")
            Slider(
                value = uiState.topP.toFloat(),
                onValueChange = viewModel::onTopPChange,
                valueRange = 0.1f..1.0f,
                steps = 8
            )
        }

        Text("Word probabilities", style = MaterialTheme.typography.titleMedium)
        uiState.probabilities.forEach { (word, probability) ->
            val isShortlisted = word in uiState.shortlist
            val wordColor = if (isShortlisted) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(word, modifier = Modifier.weight(1f), color = wordColor)
                    Text(
                        "${(probability * 100).roundToInt()}%",
                        color = wordColor
                    )
                }
                LinearProgressIndicator(
                    progress = { probability.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (isShortlisted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Gray
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        Button(
            onClick = viewModel::pickTwentyWords,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pick 20 words")
        }

        uiState.pickCounts?.let { counts ->
            Text("Results from 20 picks", style = MaterialTheme.typography.titleMedium)
            uiState.probabilities.keys.forEach { word ->
                Text("$word: ${counts[word] ?: 0}")
            }
        }
    }
}