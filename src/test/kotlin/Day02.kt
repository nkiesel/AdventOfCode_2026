import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day02 {
    private const val waypoints = "roygbvroygbv"

    fun one(input: String): Int {
        var distance = 0
        var p = 1
        for (c in input) {
            distance += waypoints.indexOf(c, p) - p + 1
            p = waypoints.indexOf(c) + 1
        }
        return distance
    }

    fun two(input: String): Int {
        val program = input.groupingBy { it }.eachCount()
        var distance = (program['r'] ?: 0) * 6
        var p = 0
        for (c in "vbgyo") {
            val n = program[c]
            if (n != null) {
                distance += waypoints.indexOf(c, p) - p + (n - 1) * 6
                p = waypoints.indexOf(c)
            }
        }
        return distance
    }
}

val Day02Test by testSuite {
    val input = lines("Day02")[0]

    with(Day02) {
        test("one") {
            one("obbvb") shouldBe 16
            one("roygbv") shouldBe 11
            one("vbgyor") shouldBe 30
            one("vvvvvv") shouldBe 35
            one(input) shouldBe 3714
        }

        test("two") {
            two("rybryb") shouldBe 32
            two("vrvbvg") shouldBe 33
            two("groovyyoyo") shouldBe 55
            two("roygbvroygbvroygbv") shouldBe 103
            two(input) shouldBe 6097
            input.length * 6 - 5 shouldBe 6097
        }
    }
}

/*
Was a bit more complicated than Day 1. And pretty sure I could further optimize the code.  Also turns out that if the
input contains all colors, part 2 can be just computed using length * 6 - 5, but that does not work for the samples.
 */
