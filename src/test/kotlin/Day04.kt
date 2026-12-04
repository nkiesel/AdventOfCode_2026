import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day04 {
    fun required(line: String): Int {
        if (line.asSequence().filterNot { it == '?' }.allEqual()) return 1
        val colors = line.withIndex().filterNot { it.value == '?' }
        for (len in 1..<line.length) {
            if (colors.groupBy({ it.index % len }, { it.value }).values.all { it.allEqual() }) return len
        }
        return line.length
    }

    fun one(input: List<String>): Int {
        return input.sumOf { required(it) }
    }

    fun two(input: List<String>): Int {
        return required(input.joinToString(""))
    }
}

val Day04Test by testSuite {
    val input = lines("Day04")

    with(Day04) {
        test("one") {
            val sample1 = """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
            """.trimIndent().lines()
            one(sample1) shouldBe 16
            one(input) shouldBe 7995
        }

        test("two") {
            val sample1 = """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
            """.trimIndent().lines()
            two(sample1) shouldBe 16
            two(input) shouldBe 1813
        }
    }
}

/*
Oh man, this was more complicated. I first thought to create a regex and map it, but that did not work.  Then I finally
came to the conclusion that the indices of the required colors must always be at the repeated offset from the length
of the required instructions.

Minor update: when reading more about `groupBy` I learned that I could also pass a lambda to transform the values.

One more update: read someone mentioning to use allEqual, so looked it up and adopted.
*/
