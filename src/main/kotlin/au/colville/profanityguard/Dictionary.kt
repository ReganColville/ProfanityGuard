package au.colville.profanityguard


/**
 * A default mapping of profane words to their sanitized replacements.
 *
 * This dictionary contains a predefined set of words considered inappropriate or offensive
 * and provides corresponding substitutions to replace them with less objectionable strings.
 *
 * It is used as the default dictionary in profanity filtering tools, such as the ProfanityGuard class,
 * to sanitize input texts by replacing occurrences of profane words with their defined substitutes.
 *
 * Each key represents a profane word, and its associated value is the sanitized version
 * meant to replace the key during text processing.
 *
 * The dictionary is maintained in strict alphabetical order based on the keys, ensuring clear organization
 * and straightforward additions or modifications.
 *
 * This constant is immutable and thread-safe.
 */
val defaultDictionary: Map<String, String> = mapOf(
    // Keep this list in strict alphabetical order by key
    "ass" to "a**",
    "asshole" to "a**hole",
    "arse" to "a**e",
    "arsehole" to "a**ehole",
    "bastard" to "b*stard",
    "bitch" to "b*tch",
    "bitches" to "b*tches",
    "bloody" to "bl**dy",
    "bollocks" to "b*ll*cks",
    "bugger" to "b*gger",
    "bullshit" to "bullsh*t",
    "cock" to "c*ck",
    "cocksucker" to "c*cks*cker",
    "crap" to "cr*p",
    "cum" to "c*m",
    "cunt" to "c*nt",
    "damn" to "d*mn",
    "dick" to "d*ck",
    "dickhead" to "d*ckhead",
    "dildo" to "d*ldo",
    "fuck" to "f**k",
    "fucker" to "f**ker",
    "fuckface" to "f**kface",
    "fuckhead" to "f**khead",
    "fucking" to "f**king",
    "goddamn" to "g*ddamn",
    "hell" to "h*ll",
    "jackass" to "j*ckass",
    "jerkoff" to "jerk*ff",
    "knob" to "kn*b",
    "motherfucker" to "motherf**ker",
    "piss" to "p*ss",
    "pissed" to "p*ssed",
    "pissing" to "p*ssing",
    "prick" to "pr*ck",
    "pussy" to "p*ssy",
    "shit" to "sh*t",
    "shitface" to "sh*tf*ce",
    "shithead" to "sh*thead",
    "shits" to "sh*ts",
    "shitty" to "sh*tty",
    "slut" to "sl*t",
    "twat" to "tw*t",
    "wank" to "w*nk",
    "wanker" to "w*nker",
    "whore" to "wh*re"
)

val substringExceptions: Set<String> = setOf(
    // Common surnames or given names that may contain profane substrings but are benign
    // Keep entries lowercase and in alphabetical order
    // cock
    "alcock",
    "cockburn",
    "hancock",
    "hitchcock",
    "maycock",
    "peacock",
    "wilcock",
    // cum
    "cumberbatch",
    "cumming",
    "cummings",
    // dick
    "dickens",
    "dickerson",
    "dickinson",
    "dickson",
    // hell
    "shelley",
    "shelly",
    // piss
    "pissarro",
    // prick
    "prickett",
    // wank
    "swank"
)