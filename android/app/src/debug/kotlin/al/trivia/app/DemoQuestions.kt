package al.trivia.app

/** Debug only: sample general-knowledge questions in the show's language. Owner review pending. */
internal data class DemoQuestion(val text: String, val options: List<String>, val correct: Int)

/** Canonical option ids, as `cue.v1.Option.option_id` describes them. */
internal val demoOptionIds = listOf("a", "b", "c")

internal val demoQuestions = listOf(
    DemoQuestion("Cili është kryeqyteti i Shqipërisë?", listOf("Durrësi", "Tirana", "Shkodra"), 1),
    DemoQuestion("Sa ngjyra ka flamuri shqiptar?", listOf("Dy", "Tre", "Katër"), 0),
    DemoQuestion("Në cilin vit u shpall pavarësia e Shqipërisë?", listOf("1920", "1944", "1912"), 2),
    DemoQuestion("Kush është heroi kombëtar i shqiptarëve?", listOf("Skënderbeu", "Naim Frashëri", "Ali Pashë Tepelena"), 0),
    DemoQuestion("Cili qytet njihet si «qyteti i një mbi një dritareve»?", listOf("Gjirokastra", "Berati", "Korça"), 1),
    DemoQuestion("Cili liqen ndahet mes Shqipërisë dhe Maqedonisë së Veriut?", listOf("Liqeni i Shkodrës", "Liqeni i Butrintit", "Liqeni i Ohrit"), 2),
    DemoQuestion("Cili planet është më afër Diellit?", listOf("Mërkuri", "Venusi", "Marsi"), 0),
    DemoQuestion("Sa këmbë ka një merimangë?", listOf("Gjashtë", "Tetë", "Dhjetë"), 1),
    DemoQuestion("Kush e shkroi «Romeo dhe Zhuljeta»?", listOf("Dante", "Homeri", "Shekspiri"), 2),
    DemoQuestion("Sa bëjnë 7 × 8?", listOf("56", "54", "64"), 0),
    DemoQuestion("Cili është oqeani më i madh në Tokë?", listOf("Atlantiku", "Paqësori", "Indiani"), 1),
    DemoQuestion("Cili element kimik ka simbolin O?", listOf("Ari", "Hekuri", "Oksigjeni"), 2),
)
