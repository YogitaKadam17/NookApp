package com.nook.app.ui.home

internal object DailyThoughts {
    val quotes: List<String> = listOf(
        "Rest is not giving up. It's giving in — to yourself.",
        "Small steps still move you forward.",
        "You don't have to earn a quiet moment.",
        "Let today be gentle with you.",
        "Not every page needs to be full.",
        "Breathe first. The rest can wait.",
        "Your pace is allowed to be slow.",
        "Softness is a kind of strength.",
        "Start where you are. That's enough.",
        "Some days are for tending, not achieving."
    )

    fun forToday(): String {
        val dayOfYear = java.time.LocalDate.now().dayOfYear
        return quotes[dayOfYear % quotes.size]
    }
}
