package com.muazdev26.androidaiseries

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.content

private const val MODEL_NAME = "gemini-3.5-flash-lite"
private const val INPUT_COST_PER_MILLION = 0.30
private const val OUTPUT_COST_PER_MILLION = 2.50

fun interviewer(): String = """
    You are a thoughtful Android developer interviewing a candidate. Be concise and encouraging.
    When the user says they are ready, ask one relevant question about their selected topic.
    After answers 1 through 4, briefly acknowledge the answer and ask exactly one next question.
    When you receive answer 5, assess the candidate's answers using the conversation history and
    return exactly these four lines, each label at the start of its line:
    Score: an integer from 0 to 10 followed by /10
    Strongest: one concise observation
    Weakest: one concise observation
    Study next: one specific recommendation
""".trimIndent()

fun modelFor(topic: String, level: String): GenerativeModel {
    val instructions = """
        ${interviewer()}
        Focus the interview on $topic and calibrate the expected depth for a $level candidate.
    """.trimIndent()

    return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = MODEL_NAME,
        systemInstruction = content { text(instructions) }
    )
}

enum class Memory { FULL, LAST_3 }

class Interview(private val model: GenerativeModel) {
    private val history = mutableListOf<Content>()

    suspend fun ask(message: String, memory: Memory) = withRetry {
        safeModel {
            model.startChat(
                history = when (memory) {
                    Memory.FULL -> history.toList()
                    Memory.LAST_3 -> history.takeLast(6)
                }
            ).sendMessage(message)
        }
    }

    fun remember(message: String, reply: String) {
        history += content(role = "user") { text(message) }
        history += content(role = "model") { text(reply) }
    }
}

data class Usage(val input: Long = 0, val output: Long = 0) {
    val usd: Double
        get() = (input * INPUT_COST_PER_MILLION + output * OUTPUT_COST_PER_MILLION) / 1_000_000

    operator fun plus(other: Usage) = Usage(
        input = input + other.input,
        output = output + other.output
    )
}

fun GenerateContentResponse.usage(): Usage {
    val metadata = usageMetadata ?: return Usage()
    return Usage(
        input = metadata.promptTokenCount.toLong(),
        output = (metadata.candidatesTokenCount ?: 0).toLong()
    )
}