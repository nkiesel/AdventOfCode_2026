import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day11 {

    private data class Exp(val n: Int, val v: Long, val c: Long) {
        fun eval(acc: Long): Long = when (n) {
            1 -> if (acc < c) acc + v else acc
            2 -> if (acc < c) v - acc else acc
            3 -> if (acc > c) acc + v else acc
            4 -> if (acc > c) v - acc else acc
            5 -> acc + v
            else -> v - acc
        }
    }

    private val regex = mapOf(
        true to Regex("""acc = (acc|-?\d+) ([+-]) (acc|-?\d+) if (acc|-?\d+) ([<>]) (-?\d+)"""),
        false to Regex("""acc = (acc|-?\d+) ([+-]) (acc|-?\d+)"""),
    )

    private fun parse(input: List<String>): List<Exp> = input.map { line ->
        val withIf = "if" in line
        val g = regex[withIf]!!.matchEntire(line)!!.groupValues
        val v = g[if (g[1] == "acc") 3 else 1].toLong()
        if (withIf) {
            val c = g[6].toLong()
            when {
                g[5] == "<" && g[2] == "+" -> Exp(1, v, c)
                g[5] == "<" && g[2] == "-" -> Exp(2, v, c)
                g[5] == ">" && g[2] == "+" -> Exp(3, v, c)
                else -> Exp(4, v, c)
            }
        } else {
            when {
                g[2] == "+" -> Exp(5, v, 0L)
                else -> Exp(6, v, 0L)
            }
        }
    }

    fun one(input: List<String>): Long = parse(input).fold(2026L) { acc, exp -> exp.eval(acc) }

    private const val MAX = 4_000_000_000_000_000_000L
    private const val MIN = -MAX

    fun two(input: List<String>): Long {
        var ranges = listOf(2026L..2026L)

        for (e in parse(input).reversed()) {
            val next = ArrayList<LongRange>(ranges.size * 2)

            for (r in ranges) {
                when (e.n) {
                    1 -> {
                        intersect(r, e.c..MAX)?.let(next::add)
                        intersect(shift(r, -e.v), MIN until e.c)?.let(next::add)
                    }

                    2 -> {
                        intersect(r, e.c..MAX)?.let(next::add)
                        intersect(reflect(r, e.v), MIN until e.c)?.let(next::add)
                    }

                    3 -> {
                        intersect(r, MIN..e.c)?.let(next::add)
                        intersect(shift(r, -e.v), e.c + 1..MAX)?.let(next::add)
                    }

                    4 -> {
                        intersect(r, MIN..e.c)?.let(next::add)
                        intersect(reflect(r, e.v), e.c + 1..MAX)?.let(next::add)
                    }

                    5 -> next.add(shift(r, -e.v))
                    6 -> next.add(reflect(r, e.v))
                }
            }

            ranges = mergeRanges(next)
        }

        return ranges.sumOf { it.last - it.first + 1L }
    }

    private fun range(v1: Long, v2: Long) = v1.coerceIn(MIN, MAX)..v2.coerceIn(MIN, MAX)
    private fun shift(r: LongRange, delta: Long): LongRange = range(r.first + delta, r.last + delta)
    private fun reflect(r: LongRange, v1: Long): LongRange = range(v1 - r.last, v1 - r.first)

    private fun intersect(a: LongRange, b: LongRange): LongRange? {
        val start = maxOf(a.first, b.first)
        val end = minOf(a.last, b.last)
        return if (start <= end) start..end else null
    }

    private fun mergeRanges(ranges: List<LongRange>): List<LongRange> {
        if (ranges.size <= 1) return ranges
        val sorted = ranges.sortedBy { it.first }
        val merged = ArrayList<LongRange>(sorted.size)
        merged.add(sorted[0])
        for (i in 1 until sorted.size) {
            val prev = merged.last()
            val curr = sorted[i]
            if (curr.first <= prev.last + 1L) {
                merged[merged.lastIndex] = prev.first..maxOf(prev.last, curr.last)
            } else {
                merged.add(curr)
            }
        }
        return merged
    }
}

val Day11Test by testSuite {
    val input = lines("Day11")

    val sample1 = """
                acc = acc + 48 if acc < 460
                acc = 1538 - acc
                acc = 2109 - acc if acc > 1055
                acc = acc + 513
                acc = acc + -8 if acc > 1554
                acc = 3937 - acc
                acc = 4773 - acc if acc > 2385
                acc = acc + 1 if acc > 2380
                acc = 4765 - acc if acc < 2382
                acc = acc + -1 if acc < 2384
                acc = 4769 - acc if acc < 2385
                acc = acc + -359
            """.trimIndent().lines()

    with(Day11) {
        test("one") {
            one(sample1) shouldBe 3545L
            one(input) shouldBe 223195049L
        }

        test("two") {
            two(sample1) shouldBe 40L
            two(input) shouldBe 193748001368218L
        }
    }
}

/*
As usual, part 1 was much simpler than part 2. However, I did remember a similar "reverse the math" puzzle from a
previous AoC puzzle, so I knew I had to reverse here as well for performance reasons.
*/
