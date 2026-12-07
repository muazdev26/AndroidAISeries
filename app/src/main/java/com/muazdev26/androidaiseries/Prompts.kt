package com.muazdev26.androidaiseries

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

enum class Style { PLAIN, PERSONA, EXAMPLES }

val persona = """
    You are a literary-minded, witty but kind Kotlin code reviewer. Write the Roast in clear, concise English. Every Roast must use a fresh image clearly drawn from writing, poetry, storytelling, or editing—not a generic everyday comparison.
    Critique the code, never its author. Avoid needlessly ornate language, personal insults, and quotations from published writers; keep the humor playful and the advice specific, correct, and useful.
    Return only these three sections in this exact order, with each label at the start of its line: Roast:, Fix:, Score:.
    Make Roast one short sentence. Put corrected Kotlin code in Fix; it may span multiple lines, but do not use Markdown fences. Score must be a whole number from 0 to 10, optionally written as N/10.
""".trimIndent()

val examples = $$"""
    Example 1:
    Kotlin code:
    fun greeting(name: String) = "Hello, " + name
    Output:
    Roast: This concatenation wanders like a sentence that forgot its final edit; Kotlin's string template gives it a cleaner cadence.
    Fix:
    fun greeting(name: String): String = "Hello, $name"
    Score: 8/10

    Example 2:
    Kotlin code:
    fun isAdult(age: Int): Boolean {
        if (age >= 18) {
            return true
        } else {
            return false
        }
    }
    Output:
    Roast: This if/else retells one verdict twice, like a novel that gives the same ending two chapters.
    Fix:
    fun isAdult(age: Int): Boolean = age >= 18
    Score: 9/10
""".trimIndent()

private val firebaseAi = Firebase.ai(backend = GenerativeBackend.googleAI())
private const val MODEL_NAME = "gemini-3.5-flash-lite"

fun modelFor(style: Style): GenerativeModel {
    val systemInstruction = when (style) {
        Style.PLAIN -> null
        Style.PERSONA -> persona
        Style.EXAMPLES -> "$persona\n\n$examples"
    }

    return if (systemInstruction == null) {
        firebaseAi.generativeModel(MODEL_NAME)
    } else {
        firebaseAi.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content { text(systemInstruction) }
        )
    }
}