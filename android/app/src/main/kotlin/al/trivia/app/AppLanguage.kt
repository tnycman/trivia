package al.trivia.app

import java.util.Locale

/** UF-11: Albanian first, English second; Albanian by default when the region is AL, XK or MK (research 18). */
internal object AppLanguage {
    const val ALBANIAN = "sq"
    const val ENGLISH = "en"

    private val albanianRegions = setOf("al", "xk", "mk")

    /** The SIM's country decides; the phone's region setting only when there is no SIM country. */
    fun defaultsToAlbanian(simCountry: String, localeCountry: String): Boolean =
        simCountry.ifEmpty { localeCountry }.lowercase(Locale.ROOT) in albanianRegions
}
