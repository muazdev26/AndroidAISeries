package com.muazdev26.androidaiseries

data class RoastReply(
    val roast: String,
    val fix: String,
    val score: Int
)

private val sectionPattern = Regex("""^\s*(Roast|Fix|Score):\s*(.*)$""")
private val scorePattern = Regex("""^\s*(\d{1,2})(?:\s*/\s*10)?(?:\s*[—–-].*)?\s*$""")

fun parseRoastReply(reply: String): RoastReply? {
    val sections = mutableMapOf<String, MutableList<String>>()
    var currentSection: String? = null

    reply.lineSequence().forEach { line ->
        val match = sectionPattern.matchEntire(line)
        if (match != null) {
            val section = match.groupValues[1]
            currentSection = section
            sections.getOrPut(section) { mutableListOf() }
                .add(match.groupValues[2])
        } else {
            currentSection?.let { sections.getValue(it).add(line) }
        }
    }

    if (sections.keys.containsAll(listOf("Roast", "Fix", "Score")).not()) return null

    val scoreText = sections.getValue("Score").firstOrNull().orEmpty()
    val score = scorePattern.matchEntire(scoreText)?.groupValues?.get(1)?.toIntOrNull()
        ?.takeIf { it in 0..10 } ?: return null

    return RoastReply(
        roast = sections.getValue("Roast").joinToString("\n").trim(),
        fix = sections.getValue("Fix").joinToString("\n").trim('\n', '\r'),
        score = score
    )
}