import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day05 {
    private fun parse(input: List<String>): List<Button> =
        input[0].split(" ").map { it.removeSurrounding("[", "]") }.map { b ->
            when {
                b == "oct" -> Oct()
                b == "bksp" -> Backspace()
                b[0] == '*' -> Multiply(b.drop(1).toInt())
                b[0] == '/' -> Divide(b.drop(1).toInt())
                "->" in b -> Replace(b.first(), b.last())
                else -> Append(b.toInt())
            }
        }

    private interface Button {
        fun click(display: Int): Int
    }

    private class Append(val v: Int) : Button {
        override fun click(display: Int): Int = display * 10 + v
    }

    private class Multiply(val v: Int) : Button {
        override fun click(display: Int): Int = display * v
    }

    private class Divide(val v: Int) : Button {
        override fun click(display: Int): Int = display / v
    }

    private class Replace(val a: Char, val b: Char) : Button {
        override fun click(display: Int): Int = display.toString().replace(a, b).toInt()
    }

    private class Oct : Button {
        override fun click(display: Int): Int = display.toString(8).toInt()
    }

    private class Backspace : Button {
        override fun click(display: Int): Int = display / 10
    }

    fun one(input: List<String>): Int {
        val buttons = parse(input)
        return buildSet {
            add(0)
            for (b1 in buttons) {
                val d1 = b1.click(0).also(::add)
                for (b2 in buttons) {
                    val d2 = b2.click(d1).also(::add)
                    for (b3 in buttons) {
                        b3.click(d2).also(::add)
                    }
                }
            }
        }.sum()
    }

    fun two(input: List<String>): Int {
        val buttons = parse(input)
        var result = setOf(0)
        while (true) {
            val next = buildSet {
                addAll(result)
                buttons.forEach { button ->
                    result.forEach { display ->
                        val n = button.click(display)
                        if (n < 10000) add(n)
                    }
                }
            }
            if (next.size == result.size) return result.sum()
            result = next
        }
    }
}

val Day05Test by testSuite {
    val input = lines("Day05")

    val sample1 = """
                [9] [*9] [/2] [1->9] [oct] [bksp]
            """.trimIndent().lines()

    with(Day05) {
        test("one") {
            one(sample1) shouldBe 4268
            one(input) shouldBe 24710
        }

        test("two") {
            two(sample1) shouldBe 35332647
            two(input) shouldBe 41211994
        }
    }
}

/*
This was again a nice puzzle. I only struggled once for a bit because I initially for part 1 only started with the
Append buttons, and that produced the wrong result because of the 0->6 that I thus missed.  Could of course now
start with Append buttons and Replace buttons, but given the speed, no need to further optimize.  Could also reduce
the code size by creating just functions instead of classes, but I like the classes better.
*/
