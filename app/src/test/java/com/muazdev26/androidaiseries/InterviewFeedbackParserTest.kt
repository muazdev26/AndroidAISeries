package com.muazdev26.androidaiseries

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InterviewFeedbackParserTest {
    @Test
    fun parsesAllLabeledFeedbackLines() {
        val feedback = parseInterviewFeedback(
            """
                Score: 8/10
                Strongest: Clear explanation of state ownership.
                Weakest: The example lacked a concrete trade-off.
                Study next: Review snapshot state and recomposition.
            """.trimIndent()
        )

        assertEquals("8/10", feedback?.score)
        assertEquals("Clear explanation of state ownership.", feedback?.strongest)
        assertEquals("The example lacked a concrete trade-off.", feedback?.weakest)
        assertEquals("Review snapshot state and recomposition.", feedback?.studyNext)
    }

    @Test
    fun returnsNullWhenAnyRequiredLineIsMissing() {
        val feedback = parseInterviewFeedback(
            """
                Score: 8/10
                Strongest: Clear explanation.
                Weakest: No example.
            """.trimIndent()
        )

        assertNull(feedback)
    }
}