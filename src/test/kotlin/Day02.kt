import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day02 {
    private const val waypoints = "roygbvroygbv"

    fun one(input: String): Int {
        var i = 0
        var p = 1
        for (c in input.toList()) {
            i += waypoints.indexOf(c, p) - p + 1
            p = waypoints.indexOf(c) + 1
        }
        return i
    }

    fun two(input: String): Int {
        val program = input.groupingBy { it }.eachCount()
        var i = program.getOrDefault('r', 0) * 6
        var p = 0
        for (c in ['v', 'b', 'g', 'y', 'o']) {
            val n = program[c]
            if (n != null) {
                i += waypoints.indexOf(c, p) - p + (n - 1) * 6
                p = waypoints.indexOf(c)
            }
        }
        return i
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
        }
    }
}
