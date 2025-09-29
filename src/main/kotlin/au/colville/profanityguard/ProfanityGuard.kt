package au.colville.profanityguard

/**
 * A simple set of profanity guard tools for Kotlin.
 */
class ProfanityGuard(
    private val dictionary: Map<String, String> = defaultDictionary,
    private val allowedSubstringExceptions: Set<String> = DEFAULT_SUBSTRING_EXCEPTIONS
) {
    /**
     * Returns true if any dictionary key is found as a complete word in the input (word-boundary, case-insensitive).
     */
    fun hasWholeWordMatch(input: String): Boolean {
        for (word in dictionary.keys) {
            val regex = Regex("\\b${Regex.escape(word)}\\b", RegexOption.IGNORE_CASE)
            if (regex.containsMatchIn(input)) return true
        }
        return false
    }

    /**
     * Returns true if any dictionary key is found as a substring in the input (case-insensitive).
     * Matches that occur entirely within any allowed exception word (e.g., "cockburn") are ignored.
     */
    fun hasSubstringMatch(input: String): Boolean {
        if (dictionary.isEmpty()) return false
        val lower = input.lowercase()
        // Build excluded ranges for all allowed exception words found in the input
        val excludedRanges = mutableListOf<IntRange>()
        for (exception in allowedSubstringExceptions) {
            if (exception.isEmpty()) continue
            val excLower = exception.lowercase()
            var start = 0
            while (true) {
                val idx = lower.indexOf(excLower, start)
                if (idx < 0) break
                excludedRanges.add(idx..(idx + excLower.length - 1))
                start = idx + 1
            }
        }
        // For each profane key, find any occurrence outside the excluded ranges
        for (key in dictionary.keys) {
            if (key.isEmpty()) continue
            val keyLower = key.lowercase()
            var start = 0
            while (true) {
                val idx = lower.indexOf(keyLower, start)
                if (idx < 0) break
                val occRange = idx..(idx + keyLower.length - 1)
                val insideException = excludedRanges.any { ex -> occRange.first >= ex.first && occRange.last <= ex.last }
                if (!insideException) return true
                start = idx + 1
            }
        }
        return false
    }
    private companion object {
        const val DEFAULT_MASK = "****"
        val DEFAULT_SUBSTRING_EXCEPTIONS = substringExceptions
    }

    /**
     * Replaces occurrences of profane words in the input string with their sanitized versions
     * based on the provided or default mapping of profane words to replacements.
     *
     * @param input The input string that potentially contains profane words.
     * @return A sanitized string where profane words have been replaced with their corresponding substitutes.
     */
    fun sanitize(input: String): String {
        return applyReplacements(input) { _, replacement -> replacement }
    }

    /**
     * Replaces occurrences of profane words only within the specified substring range.
     * The rest of the string remains unchanged.
     *
     * @param input The full input string that potentially contains profane words.
     * @param start The start index (inclusive) of the substring to process.
     * @param endExclusive The end index (exclusive) of the substring to process.
     */
    fun sanitize(input: String, start: Int, endExclusive: Int): String {
        validateRange(input.length, start, endExclusive)
        if (start == endExclusive) return input // no-op
        val prefix = input.substring(0, start)
        val middle = input.substring(start, endExclusive)
        val suffix = input.substring(endExclusive)
        val processed = applyReplacements(middle) { _, replacement -> replacement }
        return prefix + processed + suffix
    }

    /**
     * Range-based overload for sanitize where the range is inclusive on the end.
     */
    fun sanitize(input: String, range: IntRange): String =
        sanitize(input, range.first, range.last + 1)

    /**
     * Replaces occurrences of profane words in the input string with a generic masked substitution
     * represented by "****".
     *
     * @param input The input string that potentially contains profane words.
     * @return A sanitized string where profane words have been replaced with "****".
     */
    fun mask(input: String, mask: String = DEFAULT_MASK): String {
        return applyReplacements(input) { _, _ -> mask }
    }

    /**
     * Masks occurrences of profane words only within the specified substring range.
     * The rest of the string remains unchanged.
     *
     * @param input The full input string that potentially contains profane words.
     * @param start The start index (inclusive) of the substring to process.
     * @param endExclusive The end index (exclusive) of the substring to process.
     * @param mask The mask string to use when masking.
     */
    fun mask(input: String, start: Int, endExclusive: Int, mask: String = DEFAULT_MASK): String {
        validateRange(input.length, start, endExclusive)
        if (start == endExclusive) return input // no-op
        val prefix = input.substring(0, start)
        val middle = input.substring(start, endExclusive)
        val suffix = input.substring(endExclusive)
        val processed = applyReplacements(middle) { _, _ -> mask }
        return prefix + processed + suffix
    }

    /**
     * Range-based overload for mask where the range is inclusive on the end.
     */
    fun mask(input: String, range: IntRange, mask: String = DEFAULT_MASK): String =
        mask(input, range.first, range.last + 1, mask)

    /**
     * Applies replacements using word-boundary, case-insensitive matching.
     * Extracted to remove duplication between sanitize and mask.
     */
    private inline fun applyReplacements(
        input: String,
        crossinline replacementFor: (word: String, mapped: String) -> String
    ): String {
        var result = input
        for ((word, mapped) in dictionary) {
            val regex = Regex("\\b${Regex.escape(word)}\\b", RegexOption.IGNORE_CASE)
            result = regex.replace(result) { replacementFor(word, mapped) }
        }
        return result
    }

    private fun validateRange(length: Int, start: Int, endExclusive: Int) {
        require(start >= 0) { "start must be >= 0" }
        require(endExclusive >= 0) { "endExclusive must be >= 0" }
        require(start <= endExclusive) { "start must be <= endExclusive" }
        require(endExclusive <= length) { "endExclusive must be <= input length" }
    }
}