package com.muazdev26.androidaiseries

data class InterviewFeedback(
    val score: String,
    val strongest: String,
    val weakest: String,
    val studyNext: String
)

fun parseInterviewFeedback(reply: String): InterviewFeedback? {
    fun valueFor(label: String): String? = reply.lineSequence()
        .firstOrNull { it.startsWith("$label:") }
        ?.substringAfter(':')
        ?.trim()
        ?.takeIf(String::isNotEmpty)

    val score = valueFor("Score") ?: return null
    val strongest = valueFor("Strongest") ?: return null
    val weakest = valueFor("Weakest") ?: return null
    val studyNext = valueFor("Study next") ?: return null

    return InterviewFeedback(score, strongest, weakest, studyNext)
}