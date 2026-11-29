package al.trivia.app

/** Debug only: every made-up number in the demo show, in one place. None of these are product values. */
internal object DemoValues {
    const val START_DELAY_SECONDS = 60L
    const val PRIZE_MINOR = 100_000L
    const val CURRENCY = "EUR"
    const val LOBBY_MS = 5_000L
    const val START_VIEWERS = 12_400L
    const val PULSE_MS = 1_000L
    const val VIEWER_SWING = 0.01
    const val OTHERS_LIKES_PER_PULSE = 40L
    const val SURVIVE_MIN = 0.55
    const val SURVIVE_MAX = 0.85

    /** SPEC §6.3 step 7: shuffle_seed is 32 random bytes (RFC 2104 §2, RFC 6234 §6.2). */
    const val SHUFFLE_SEED_BYTES = 32

    /** SPEC §1.1 DEFAULT timers: Q1–4 10 s, Q5–8 8 s, Q9–12 7 s (real shows take them from studio settings). */
    fun timerMs(index: Int): Long = when (index) {
        in 1..4 -> 10_000L
        in 5..8 -> 8_000L
        else -> 7_000L
    }
}
