import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day03 {
    private fun parse(input: List<String>) = CharArea(input)

    fun one(input: List<String>): Int {
        val area = parse(input)
        var squares = 0
        area.tiles('#').forEach { (val x, val y) ->
            for (a in 1..area.xRange.last - x) {
                if (
                    area[x + a, y] == '#' &&
                    area.getOrNull(x, y + a) == '#' &&
                    area.getOrNull(x + a, y + a) == '#'
                ) squares++
            }
        }
        return squares
    }

    fun two(input: List<String>): Int {
        val area = parse(input)
        var squares = 0
        area.tiles('#').forEach { (val x, val y) ->
            for (a in 1..area.xRange.last - x) {
                for (b in 0..area.yRange.last - y) {
                    if (
                        area[x + a, y + b] == '#' &&
                        area.getOrNull(x + a - b, y + a + b) == '#' &&
                        area.getOrNull(x - b, y + a) == '#'
                    ) squares++
                }
            }
        }
        return squares
    }
}

val Day03Test by testSuite {
    val input = lines("Day03")

    with(Day03) {
        test("one") {
            val sample = """
                .##..
                .##.#
                .....
                #.##.
                ..##.
            """.trimIndent().lines()

            one(sample) shouldBe 2
            one(input) shouldBe 390
        }

        test("two") {
            val sample1 = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """.trimIndent().lines()
            two(sample1) shouldBe 5
            two(input) shouldBe 2408
        }
    }
}

/*
This was also pretty simple. I initially thought that it would take too long to just try every # to be the top-left
corner, but both test just require about 50ms.
*/
