import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day01 {
    private fun parse(input: List<String>) = input.map { it.toInt() }.groupingBy { it }.eachCount().entries

    fun one(input: List<String>) = parse(input).sortedByDescending { it.value }.take(3).map { it.key }.product()

    fun two(input: List<String>) = parse(input).sortedBy { it.value }.take(3).map { it.key }.product()
}

val Day01Test by testSuite {
    val input = lines("Day01")

    val sample = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent().lines()

    with(Day01) {
        test("one") {
            one(sample) shouldBe 186276
            one(input) shouldBe 125968030
        }

        test("two") {
            two(sample) shouldBe 193050
            two(input) shouldBe 40129375
        }
    }
}
