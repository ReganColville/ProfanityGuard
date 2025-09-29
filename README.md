# ProfanityGuard

A tiny Kotlin library to sanitize or mask profane words from text. It ships with a default dictionary and supports custom dictionaries.

## Features
- Case-insensitive, word-boundary aware matching (won't change substrings).
- Two modes:
  - Sanitize: replace with mapped, less-offensive variants.
  - Mask: replace with a generic mask (default "****"), or provide your own mask string.
- Substring operations: process only a specified portion of the input by index range.
- Detection helpers: quick checks for presence of profane terms
  - hasWholeWordMatch(input): true if any key appears as a whole word.
  - hasSubstringMatch(input): true if any key appears anywhere as a substring.
- Substring detection allow-list: avoid false positives for benign words containing profane substrings (e.g., "Cockburn"); configurable via allowedSubstringExceptions and includes sensible defaults.
- Provide your own dictionary to customize behavior.

## Getting Started

### Requirements
- JDK 8+
- Maven (for building and running tests)

### Build
```
mvn -q -DskipTests package
```

### Test
```
mvn -q test
```

## Usage

```kotlin
fun main() {
    val guard = au.colville.profanityguard.ProfanityGuard()

    val input = "Shit happens"
    println(guard.sanitize(input)) // => Sh*t happens

    println(guard.mask("That is bullshit"))         // => That is ****
    println(guard.mask("This is bad", mask = "###")) // => This is ###
}
```

### Substring operations
You can limit sanitizing/masking to just a portion of the string by providing a start index and end index (exclusive) or an IntRange (inclusive end).

```kotlin
val guard = au.colville.profanityguard.ProfanityGuard()
val text = "This is shit and damn bad."

// Only sanitize the first clause (indexes cover "This is shit")
val onlyFirstClause = guard.sanitize(text, 0, 12)
println(onlyFirstClause) // => "This is sh*t and damn bad."

// Using an IntRange (end is inclusive)
val onlySecondWordMasked = guard.mask(text, 8..12) // covers "shit"
println(onlySecondWordMasked) // => "This is **** and damn bad."

// Custom mask within range
val customRangeMask = guard.mask(text, 8, 12, mask = "[censored]")
println(customRangeMask) // => "This is [censored] and damn bad."
```

Notes:
- Indices must satisfy 0 <= start <= endExclusive <= input.length; otherwise an IllegalArgumentException is thrown.
- Empty ranges (start == endExclusive) are no-ops and return the original string.
- Matching remains case-insensitive and word-boundary aware within the specified slice.

### Detection helpers
You can quickly check whether any dictionary key is present in text:

```kotlin
val guard = au.colville.profanityguard.ProfanityGuard()

guard.hasWholeWordMatch("This is shit.")    // => true (whole word)
guard.hasWholeWordMatch("shitake")           // => false (not a whole word)

guard.hasSubstringMatch("shitake")           // => true (substring)
```

- Both checks are case-insensitive.
- Whole-word matching uses word boundaries, same as sanitize/mask.

#### Substring detection allow-list
Some innocent words contain profane substrings (e.g., surnames like "Cockburn", "Peacock", "Hancock", "Hitchcock", "Dickens", "Dickinson", "Cummings", "Shelley", or "Swank"). You can configure an allow-list of words to be ignored for substring detection only. The library ships with a default allow-list that includes several common names; you can replace it entirely by supplying your own set.

```kotlin
// Default allow-list contains "cockburn"
val guard = au.colville.profanityguard.ProfanityGuard()
println(guard.hasSubstringMatch("James Cockburn")) // => false

// Provide your own allow-list (replaces the default)
val custom = au.colville.profanityguard.ProfanityGuard(
    dictionary = mapOf("darn" to "d*rn"),
    allowedSubstringExceptions = setOf("darnel")
)
println(custom.hasSubstringMatch("We planted darnel grass")) // => false
// Whole-word matching is unaffected by the allow-list
println(custom.hasWholeWordMatch("darn it")) // => true
```

Notes:
- The allow-list only affects hasSubstringMatch; sanitize/mask and whole-word detection are unchanged.
- Matching is case-insensitive for both profane keys and allowed exception words.

### Custom dictionary
Supplying a custom dictionary replaces the default one entirely.

```kotlin
val custom = mapOf(
    "darn" to "d*rn"
)
val guard = ProfanityGuard(custom)

println(guard.sanitize("darn it!"))   // => d*rn it!
println(guard.sanitize("this is shit")) // => this is shit (default dictionary not used)
```

## How it works
The library loops through the provided dictionary and applies regex replacements using:
- Word boundaries around the profane term, and
- Case-insensitive matching.

This prevents accidental changes to larger words that merely contain a profane substring.

## Contributing
- Keep the default dictionary entries strictly alphabetical by key (see Dictionary.kt).
- Add unit tests for new behavior.

## License
MIT
