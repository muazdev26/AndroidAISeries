package com.muazdev26.androidaiseries

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import org.json.JSONObject

const val QUESTION_COUNT = 10

val quizCategories = listOf(
    "Pakistan History",
    "Pakistan Geography",
    "Cricket",
    "Pakistani Culture",
    "Islamic Knowledge",
    "Urdu Literature",
    "World General Knowledge",
    "Science & Technology",
    "Pakistani Personalities",
    "Sports"
)

val prizes = listOf(
    1_000L,
    2_500L,
    5_000L,
    10_000L,
    25_000L,
    50_000L,
    100_000L,
    250_000L,
    1_000_000L,
    10_000_000L
)

data class Question(
    val category: String,
    val question: String,
    val answers: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

val quizSchema: Schema by lazy {
    Schema.obj(
        mapOf(
            "questions" to Schema.array(
                Schema.obj(
                    mapOf(
                        "category" to Schema.string(),
                        "question" to Schema.string(),
                        "answers" to Schema.array(Schema.string()),
                        "correctAnswerIndex" to Schema.integer(),
                        "explanation" to Schema.string()
                    )
                )
            )
        )
    )
}

private const val QUIZ_MODEL_NAME = "gemini-3.5-flash-lite"
private val firebaseAi by lazy { Firebase.ai(backend = GenerativeBackend.googleAI()) }

val quizModel: GenerativeModel by lazy {
    firebaseAi.generativeModel(
        modelName = QUIZ_MODEL_NAME,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = quizSchema
        }
    )
}

private val friendModel: GenerativeModel by lazy { firebaseAi.generativeModel(QUIZ_MODEL_NAME) }

fun parseQuiz(json: String?): List<Question>? {
    if (json.isNullOrBlank()) return null
    return try {
        val questionArray = JSONObject(json).optJSONArray("questions") ?: return null
        (0 until questionArray.length()).map { index ->
            val item = questionArray.optJSONObject(index) ?: return null
            val answersArray = item.optJSONArray("answers") ?: return null
            Question(
                category = item.optString("category"),
                question = item.optString("question"),
                answers = (0 until answersArray.length()).map { answersArray.optString(it) },
                correctAnswerIndex = item.optInt("correctAnswerIndex", -1),
                explanation = item.optString("explanation")
            )
        }
    } catch (_: Exception) {
        null
    }
}

fun Question.isValid(): Boolean =
    category.isNotBlank() &&
        question.isNotBlank() &&
        answers.size == 4 &&
        answers.all(String::isNotBlank) &&
        answers.map(String::trim).distinctBy(String::lowercase).size == answers.size &&
        correctAnswerIndex in answers.indices &&
        explanation.isNotBlank()

fun List<Question>.isValid(): Boolean = size == QUESTION_COUNT && all(Question::isValid)

fun Question.shuffled(): Question {
    val shuffledAnswers = answers.mapIndexed { index, answer -> index to answer }.shuffled()
    return copy(
        answers = shuffledAnswers.map { it.second },
        correctAnswerIndex = shuffledAnswers.indexOfFirst { it.first == correctAnswerIndex }
    )
}

fun Question.fiftyFifty(): Set<Int> =
    answers.indices.filter { it != correctAnswerIndex }.shuffled().take(2).toSet()

suspend fun newGame(topic: String): List<Question>? {
    val pakistanRelevant = isPakistanRelatedTopic(topic)
    val localContext = if (pakistanRelevant) {
        "The topic is Pakistan-related. Focus on reliable facts and culturally relevant context " +
            "for Pakistani audiences, including local geography, history, people, terminology, or " +
            "references where relevant."
    } else {
        "Make the questions useful and engaging for a Pakistani general audience; use local " +
            "context only when it is genuinely relevant to the topic."
    }
    val prompt = """
        Create exactly $QUESTION_COUNT original multiple-choice quiz questions about: ${topic.trim()}.
        $localContext
        Every question must have exactly four distinct answer choices, one unambiguous correct
        answer represented by its zero-based index, and a concise factual explanation. Vary
        difficulty from accessible to challenging. Avoid trick questions, opinions, and repeated
        questions. Return only the requested JSON structure.
    """.trimIndent()

    val response = withRetry { safeModel { quizModel.generateContent(prompt) } }
    val questions = parseQuiz(response.text)?.takeIf(List<Question>::isValid)
        ?: return null
    return questions.shuffled().map(Question::shuffled)
}

suspend fun askFriend(question: Question): String? {
    val prompt = """
        Give exactly one concise, single-line hint to help reason about this multiple-choice quiz
        question. Do not state, name, reveal, or quote any answer choice. Do not identify which
        choice is correct. Give a general clue that encourages thinking rather than answering.

        Question: ${question.question}
        Choices: ${question.answers.joinToString("; ")}
    """.trimIndent()

    val response = withRetry { safeModel { friendModel.generateContent(prompt) } }
    val hint = response.text
        ?.lineSequence()
        ?.firstOrNull()
        ?.trim()
        ?.takeIf(String::isNotBlank)
        ?: return null
    return hint.takeIf { candidate -> question.answers.none { it.isQuotedIn(candidate) } }
}

private fun String.isQuotedIn(text: String): Boolean {
    val normalizedAnswer = lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
    val normalizedText = text.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
    if (normalizedAnswer.isEmpty()) return false
    return " $normalizedText ".contains(" $normalizedAnswer ")
}

private fun isPakistanRelatedTopic(topic: String): Boolean {
    val normalized = topic.lowercase()
    return listOf(
        "pakistan", "pakistani", "urdu", "lahore", "karachi", "islamabad", "punjab",
        "sindh", "balochistan", "khyber", "indus", "cricket"
    ).any(normalized::contains)
}

fun formatRupees(amount: Long): String {
    val digits = amount.coerceAtLeast(0L).toString()
    if (digits.length <= 3) return digits

    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)
        .reversed()
        .chunked(2)
        .joinToString(",") { it.reversed() }
        .reversed()
    return "$remaining,$lastThree"
}