package com.nook.app.ui.write

internal object WriteNudges {
    val prompts: List<String> = listOf(
        "what's one small thing that made today softer?",
        "what are you carrying that you could set down for a moment?",
        "describe a color from today and why it stayed with you.",
        "what would you tell yesterday-you, gently?",
        "name one thing you're proud of that no one else saw.",
        "what felt unfinished — and is that okay?",
        "who or what warmed the edges of your day?",
        "if tonight had a soundtrack, what would the first song be?",
        "what do you want more of tomorrow — not less of?",
        "write the truth without polishing it."
    )

    fun forToday(): String {
        val dayOfYear = java.time.LocalDate.now().dayOfYear
        return prompts[dayOfYear % prompts.size]
    }
}
