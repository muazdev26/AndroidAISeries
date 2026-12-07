package com.muazdev26.androidaiseries

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RoastMyCodeScreen(viewModel: RoastMyCodeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var shareError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Roast My Code", style = MaterialTheme.typography.headlineMedium)
        Text("Paste Kotlin code and let Gemini review it.")

        OutlinedTextField(
            value = uiState.code,
            onValueChange = viewModel::onCodeChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Kotlin code") },
            placeholder = { Text("fun greet() = ...") },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
            minLines = 7,
            maxLines = 14,
            enabled = !uiState.isStreaming
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Style.entries.forEach { style ->
                FilterChip(
                    selected = uiState.style == style,
                    onClick = { viewModel.onStyleChange(style) },
                    enabled = !uiState.isStreaming,
                    label = {
                        Text(
                            when (style) {
                                Style.PLAIN -> "Plain"
                                Style.PERSONA -> "Persona"
                                Style.EXAMPLES -> "Persona + examples"
                            }
                        )
                    }
                )
            }
        }

        Button(
            onClick = {
                shareError = null
                viewModel.roastCode()
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp),
            enabled = uiState.code.isNotBlank() && !uiState.isStreaming
        ) {
            Text("Roast me", style = MaterialTheme.typography.titleLarge)
        }

        if (uiState.isStreaming) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text("Roasting your code…")
            }
        }

        uiState.error?.let { error ->
            Text("Error: $error", color = MaterialTheme.colorScheme.error)
        }

        val parsedReply = uiState.parsedReply
        if (parsedReply != null) {
            key(uiState.generationId) {
                RoastCard(
                    code = uiState.code,
                    reply = parsedReply,
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                )
            }

            Button(
                onClick = {
                    shareError = null
                    coroutineScope.launch {
                        try {
                            val image = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val shareDirectory = File(context.cacheDir, "roast_cards")
                            if (!shareDirectory.exists() && !shareDirectory.mkdirs()) {
                                throw IOException("Could not create the share cache directory.")
                            }
                            val imageFile = File(shareDirectory, "roast-${System.currentTimeMillis()}.png")
                            withContext(Dispatchers.IO) {
                                imageFile.outputStream().use { output ->
                                    if (!image.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                                        throw IOException("Could not save the roast card image.")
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
                                clipData = ClipData.newUri(context.contentResolver, "Roast card", imageUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share your roast"))
                        } catch (exception: Exception) {
                            shareError = exception.localizedMessage ?: "Could not share the roast card."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isStreaming
            ) {
                Text("Share")
            }
        } else if (uiState.reply.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Gemini’s reply", style = MaterialTheme.typography.titleMedium)
                    Text(uiState.reply)
                }
            }
        }

        shareError?.let { error ->
            Text("Error: $error", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun RoastCard(
    code: String,
    reply: RoastReply,
    modifier: Modifier = Modifier
) {
    val scoreAnimation = remember { Animatable(0f) }
    LaunchedEffect(reply.score) {
        scoreAnimation.snapTo(0f)
        scoreAnimation.animateTo(
            targetValue = reply.score.toFloat(),
            animationSpec = tween(durationMillis = 1_200)
        )
    }
    val animatedScore = scoreAnimation.value.roundToInt()
    val scoreColor = when (reply.score) {
        in 0..4 -> Color(0xFFFF5A5F)
        in 5..7 -> Color(0xFFFFC247)
        else -> Color(0xFF55D98A)
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191919))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = code,
                color = Color(0xFFE2E2E2),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = reply.roast,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(color = Color(0xFF101010), shape = MaterialTheme.shapes.medium) {
                Text(
                    text = reply.fix,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    color = Color(0xFFE2E2E2),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = String.format(Locale.US, "%d", animatedScore),
                    color = scoreColor,
                    fontSize = 72.sp,
                    lineHeight = 76.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("/10", color = Color.LightGray, modifier = Modifier.padding(bottom = 12.dp))
            }

            Text(
                text = "Roasted by my own AI app · #31DaysOfAndroidAI",
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}