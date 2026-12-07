package com.muazdev26.androidaiseries

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoastReplyParserTest {
    @Test
    fun parsesLabeledReplyAndMultilineFix() {
        val reply = """
            Roast: This function has more branches than a family tree.
            Fix:
            fun answer(): String {
                return "Hello"
            }
            Score: 7/10
        """.trimIndent()

        val parsed = parseRoastReply(reply)

        assertEquals("This function has more branches than a family tree.", parsed?.roast)
        assertEquals("fun answer(): String {\n    return \"Hello\"\n}", parsed?.fix)
        assertEquals(7, parsed?.score)
    }

    @Test
    fun returnsNullWhenAnyRequiredLabelIsMissing() {
        assertNull(parseRoastReply("Roast: A joke\nFix:\nprintln(\"fixed\")"))
    }

    @Test
    fun returnsNullForScoreOutsideZeroToTen() {
        assertNull(parseRoastReply("Roast: A joke\nFix: println(1)\nScore: 11"))
    }
}