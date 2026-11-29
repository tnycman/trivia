package al.trivia.core.data

/** One answer as `cue.v1.Option`: a stable id scoped to the question ("a", "b", "c") and its text. */
data class AnswerOption(val id: String, val text: String)
