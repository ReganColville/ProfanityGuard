package au.colville.profanity

import au.colville.profanityguard.ProfanityGuard
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ProfanityGuardTest {

    @Test
    fun `replaces exact word with masked mapping`() {
        val guard = ProfanityGuard()
        val input = "This is shit."
        val expected = "This is sh*t."
        assertEquals(expected, guard.sanitize(input))
    }

    @Test
    fun `matching is case-insensitive and respects word boundaries`() {
        val guard = ProfanityGuard()
        val input = "Shit happens, SHIT is bad, but 'shitake' stays."
        val expected = "sh*t happens, sh*t is bad, but 'shitake' stays." // 'shitake' shouldn't change
        assertEquals(expected, guard.sanitize(input).lowercase())
    }

    @Test
    fun `custom dictionary can be supplied`() {
        val guard = ProfanityGuard(mapOf("darn" to "d*rn"))
        assertEquals("d*rn it!", guard.sanitize("darn it!"))
        // Ensure default entries are not used when we supply a custom map
        assertEquals("this is shit", guard.sanitize("this is shit"))
    }

    @Test
    fun `sanitize only within substring range`() {
        val guard = ProfanityGuard()
        val input = "This is shit and damn bad."
        val out = guard.sanitize(input, 0, 12) // covers "This is shit"
        assertEquals("This is sh*t and damn bad.", out)
        val outRange = guard.sanitize(input, 8..12) // covers "shit"
        assertEquals("This is sh*t and damn bad.", outRange)
    }

    @Test
    fun `mask only within substring range with custom mask`() {
        val guard = ProfanityGuard()
        val input = "This is shit and damn bad."
        val out = guard.mask(input, 8, 12, mask = "[c]")
        assertEquals("This is [c] and damn bad.", out)
        val outRange = guard.mask(input, 8..12)
        assertEquals("This is **** and damn bad.", outRange)
    }

    @Test
    fun `invalid ranges throw`() {
        val guard = ProfanityGuard()
        val input = "hello"
        assertThrows(IllegalArgumentException::class.java) { guard.sanitize(input, -1, 2) }
        assertThrows(IllegalArgumentException::class.java) { guard.sanitize(input, 3, 2) }
        assertThrows(IllegalArgumentException::class.java) { guard.sanitize(input, 0, 6) }
        // empty range is a no-op
        assertEquals(input, guard.sanitize(input, 2, 2))
    }

    @Test
    fun `detects whole-word matches only`() {
        val guard = ProfanityGuard()
        assertEquals(true, guard.hasWholeWordMatch("This is shit."))
        assertEquals(false, guard.hasWholeWordMatch("shitake mushroom"))
        assertEquals(true, guard.hasWholeWordMatch("SHIT happens"))
    }

    @Test
    fun `detects substring matches`() {
        val guard = ProfanityGuard()
        assertEquals(true, guard.hasSubstringMatch("shitake mushroom"))
        assertEquals(true, guard.hasSubstringMatch("This is ShIt."))
        assertEquals(false, guard.hasSubstringMatch("Have a nice day"))
    }

    @Test
    fun `substring detection ignores allowed exceptions by default`() {
        val guard = ProfanityGuard()
        assertEquals(false, guard.hasSubstringMatch("James Cockburn"))
        assertEquals(false, guard.hasSubstringMatch("Mr Peacock"))
        assertEquals(false, guard.hasSubstringMatch("John Hancock"))
        assertEquals(false, guard.hasSubstringMatch("Alfred Hitchcock"))
        assertEquals(false, guard.hasSubstringMatch("Charles Dickens"))
        assertEquals(false, guard.hasSubstringMatch("Emily Dickinson"))
        assertEquals(false, guard.hasSubstringMatch("Dominic Cummings"))
        assertEquals(false, guard.hasSubstringMatch("Mary Shelley"))
        assertEquals(false, guard.hasSubstringMatch("Hilary Swank"))
        // Still detects when outside exception words
        assertEquals(true, guard.hasSubstringMatch("cock burning logs"))
    }

    @Test
    fun `custom substring exceptions can be supplied`() {
        val guard = ProfanityGuard(
            dictionary = mapOf("darn" to "d*rn"),
            allowedSubstringExceptions = setOf("darnel")
        )
        // substring inside allowed exception word is ignored
        assertEquals(false, guard.hasSubstringMatch("We planted darnel grass"))
        // but whole-word detection is unaffected by exceptions list
        assertEquals(true, guard.hasWholeWordMatch("darn it"))
    }

    @Test
    fun `detection respects custom dictionary`() {
        val guard = ProfanityGuard(mapOf("darn" to "d*rn"))
        // Whole word true, substring false for non-dictionary keys
        assertEquals(true, guard.hasWholeWordMatch("darn it"))
        assertEquals(false, guard.hasWholeWordMatch("darned"))
        assertEquals(true, guard.hasSubstringMatch("darned"))
        // default dictionary not used
        assertEquals(false, guard.hasSubstringMatch("this is shit"))
    }
}