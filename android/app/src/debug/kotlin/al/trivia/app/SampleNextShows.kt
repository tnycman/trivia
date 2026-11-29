package al.trivia.app

import al.trivia.core.data.NextShow
import al.trivia.core.data.NextShows
import java.time.Instant

/** Debug only: a fake show shortly after launch, to try the countdown before GetNextShow exists. */
internal object SampleNextShows : NextShows {
    private val startsAt: Instant by lazy { Instant.now().plusSeconds(DemoValues.START_DELAY_SECONDS) }

    override suspend fun next() = NextShow(
        title = "Trivia · shfaqje shembull",
        startsAt = startsAt,
        prizeMinor = DemoValues.PRIZE_MINOR,
        currency = DemoValues.CURRENCY,
    )
}
