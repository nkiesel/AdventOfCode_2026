import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day08 {
    private fun parse(input: List<String>) = input.map { it.substringAfter(": ") }.let {
        Password(it[0], it[1].toInt(), it[2].toInt())
    }

    private data class Password(val seed: String, val start: Int, val length: Int)

    fun one(input: List<String>): String {
        val (seed, start, length) = parse(input)
        var pwd = seed
        var i = 0
        while (pwd.length < start + length) {
            pwd += pwd.substring(i, i + i + 1).reversed()
            i++
        }
        return pwd.substring(start - 1, start - 1 + length)
    }

    /**
     * Maps a 1-based position [pos] in the expanded password back to its 1-based source index
     * in the original seed of length [seedLen] without materializing the string.
     *
     * Each forward step `s` (1, 2, 3, ...) copies the 1-based slice `[s, 2s - 1]`, reverses it,
     * and appends those `s` characters. After `s` steps, `T(s) = s * (s + 1) / 2` characters
     * have been appended after the initial [seedLen] prefix.
     *
     * For any `k > seedLen`:
     * 1. Let `m = k - seedLen` be the 1-based offset within the appended region.
     * 2. Find step `s` such that `T(s - 1) < m <= T(s)` (approximated via `floor(sqrt(2m))`).
     * 3. Compute the 1-based offset within step `s`'s block: `j = m - T(s - 1)`.
     * 4. Undo step `s`'s reversal: the `j`-th appended character came from `(2s - 1) - (j - 1) = 2s - j`.
     */
    private fun traceBack(pos: Long, seedLen: Int): Int {
        var k = pos
        while (k > seedLen) {
            val m = k - seedLen
            var s = (2 * m).sqrt()
            while (s * (s + 1) / 2 < m) s++
            while ((s - 1) * s / 2 >= m) s--
            val j = m - (s - 1) * s / 2
            k = 2 * s - j
        }
        return k.toInt()
    }

    fun two(input: List<String>): String {
        val (seed, start, length) = parse(input)
        return buildString {
            for (offset in 0 until length) {
                append(seed[traceBack(start + offset + 100000000000000L, seed.length) - 1])
            }
        }
    }
}

val Day08Test by testSuite {
    val input = lines("Day08")

    with(Day08) {
        val sample1 = """
                Seed: abcde
                Password start: 60
                Password length: 8
            """.trimIndent().lines()
        test("one") {
            one(sample1) shouldBe "dceacbed"
            one(input) shouldBe "vtrkcgftvskcvtrk"
        }

        test("two") {
            two(sample1) shouldBe "edebcaac"
            two(input) shouldBe "trcksvgfttvcksvg"
        }
    }
}

/*
Overall simpler than Day 7.  I knew that my part 1 solution would not work for part 2 because I was sure it would
be a "very much larger/longer" version.  So I needed some time to come up with the function to compute "what index
did the char at a given index came from", because the part 1 solution would def. not work for the given start. I
now of course could also solve part 1 using the traceBack function, but I like keeping the simpler version.
 */
