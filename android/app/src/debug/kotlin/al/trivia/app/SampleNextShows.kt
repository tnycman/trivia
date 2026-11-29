package al.trivia.app

import al.trivia.core.data.NextShow
import al.trivia.core.data.NextShows
import java.time.Instant

/** Debug only: a fake show 1 minute after launch, to try the countdown before GetNextShow exists. */
internal object SampleNextShows : NextShows {
    private val startsAt: Instant by lazy { Instant.now().plusSeconds(60) }

    override suspend fun next() = NextShow(
        title = "Trivia · shfaqje shembull",
        startsAt = startsAt,
        prizeMinor = 100_000,
        currency = "EUR",
    )
}
