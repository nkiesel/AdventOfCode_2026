import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Template {
    private fun parse(input: List<String>) = input

    fun one(input: List<String>): Int {
        return 0
    }

    fun two(input: List<String>): Int {
        return 0
    }
}

val TemplateTest by testSuite {
    val input = lines("Template")


    with(Template) {
        test("one") {
            val sample1 = """""".trimIndent().lines()
            one(sample1) shouldBe 0
//            one(input) shouldBe 0
        }

        test("two") {
            val sample1 = """""".trimIndent().lines()
            two(sample1) shouldBe 0
//            two(input) shouldBe 0
        }
    }
}
