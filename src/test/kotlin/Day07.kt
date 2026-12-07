import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe
import kotlin.math.abs
import kotlin.math.round

object Day07 {
    private val instructions = mutableMapOf<String, Instruction>()

    private fun parse(input: List<String>) {
        val at = Regex("""(\w+) is at (\d+),(\d+)""")
        val from = Regex("""(\w+) is ([-+]\d+),([-+]\d+) from (\w+)""")
        val between = Regex("""(\w+) is between (\w+) and (\w+)""")

        instructions.clear()
        fun addRule(n: String, r: Rule) {
            instructions.getOrPut(n) { Instruction() }.rules += r
        }
        for (line in input) {
            var g = at.matchEntire(line)?.groupValues
            if (g != null) {
                addRule(g[1], At(Point(g[2], g[3])))
                continue
            }
            g = from.matchEntire(line)?.groupValues
            if (g != null) {
                addRule(g[1], From(g[4], Point(g[2], g[3])))
                continue
            }
            g = between.matchEntire(line)?.groupValues
            if (g != null) {
                addRule(g[1], Between(g[2], g[3]))
                continue
            }
            error("Unhandled line $line")
        }
    }

    private class Instruction {
        val rules = mutableListOf<Rule>()

        fun pos(): Point? {
            if (calculated == null) {
                for (rule in rules) {
                    val p = rule.calc()
                    if (p != null) {
                        calculated = p
                        break
                    }
                }
            }

            return calculated
        }

        var calculated: Point? = null
    }

    private abstract class Rule {
        abstract fun calc(): Point?
    }

    private class At(val p: Point) : Rule() {
        override fun calc() = p
    }

    private class From(val other: String, val delta: Point) : Rule() {
        override fun calc(): Point? {
            val o = instructions[other]?.pos()
            return if (o != null) o + delta else null
        }
    }

    private class Between(val a: String, val b: String) : Rule() {
        override fun calc(): Point? {
            val pa = instructions[a]?.pos()
            val pb = instructions[b]?.pos()
            return if (pa != null && pb != null) Point((pa.x + pb.x) / 2, (pa.y + pb.y) / 2) else null
        }
    }

    fun one(input: List<String>): String {
        parse(input)
        return instructions["SHOVEL"]!!.pos().toString()
    }

    fun two(input: List<String>): String {
        parse(input)
        val names = buildSet {
            instructions.forEach { i ->
                add(i.key)
                i.value.rules.forEach { r ->
                    when (r) {
                        is From -> add(r.other)
                        is Between -> addAll([r.a, r.b])
                    }
                }
            }
        }
        val indexes = names.withIndex().associate { it.value to it.index }
        val n = names.size
        val rows = mutableListOf<DoubleArray>()
        for ([name, instruction] in instructions) {
            for (rule in instruction.rules) {
                val row = DoubleArray(n + 2)
                row[indexes[name]!!] += 1.0
                when (rule) {
                    is At -> {
                        row[n] = rule.p.x.toDouble()
                        row[n + 1] = rule.p.y.toDouble()
                    }

                    is From -> {
                        row[indexes[rule.other]!!] -= 1.0
                        row[n] = rule.delta.x.toDouble()
                        row[n + 1] = rule.delta.y.toDouble()
                    }

                    is Between -> {
                        row[indexes[rule.a]!!] -= 0.5
                        row[indexes[rule.b]!!] -= 0.5
                    }
                }
                rows += row
            }
        }

        val epsilon = 1e-9
        val pivots = mutableMapOf<Int, Int>()
        var rank = 0
        for (col in 0 until n) {
            val pivot = (rank until rows.size).maxByOrNull { abs(rows[it][col]) } ?: break
            if (abs(rows[pivot][col]) < epsilon) continue
            rows[rank] = rows[pivot].also { rows[pivot] = rows[rank] }
            val divisor = rows[rank][col]
            for (j in col until n + 2) rows[rank][j] /= divisor
            for (i in rows.indices) {
                if (i == rank) continue
                val factor = rows[i][col]
                if (abs(factor) < epsilon) continue
                for (j in col until n + 2) rows[i][j] -= factor * rows[rank][j]
            }
            pivots[col] = rank++
        }
        val target = indexes["X"] ?: error("No position X")
        val row = pivots[target]?.let { rows[it] } ?: error("Position X is not uniquely determined")
        check((0 until n).all { it == target || abs(row[it]) < epsilon }) { "Position X depends on free variables" }
        return Point(round(row[n]).toInt(), round(row[n + 1]).toInt()).toString()
    }
}

val Day07Test by testSuite {
    val input = lines("Day07")

    with(Day07) {
        test("one") {
            val sample1 = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
            """.trimIndent().lines()
            one(sample1) shouldBe "[10185,13797]"
            one(input) shouldBe "[14260,19169]"
        }

        test("two") {
            two(input) shouldBe "[14150,13947]"
        }
    }
}

/*
Oh man, part 2 was definitely the hardest part so far.  I did lots of exercises like rendering
pictures showing the graph, but eventually had to also use a bit of AI to find the latest issue
in my code that made part 2 fail.

Had to learn about Gauss-Jordan for part 2.  Very interesting that this was already solved 1888,
and the underlying Gaussian was solved in ancient China around 200–150 BCE.
 */
