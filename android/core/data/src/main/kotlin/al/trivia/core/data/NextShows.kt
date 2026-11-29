package al.trivia.core.data

/** The next scheduled show, or null when none is scheduled. */
interface NextShows {
    suspend fun next(): NextShow?
}
