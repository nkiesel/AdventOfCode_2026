import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.regex.areEqualRegexMatcher
import io.kotest.matchers.shouldBe

object Day09 {
    private fun parse(input: List<String>) = CharArea(input)

    fun one(input: List<String>): Long {
        val area = parse(input).surround('#')
        fillArea(area)
        return calcTime(area)
    }

    fun two(input: List<String>): Long {
        val area = parse(input).surround('#')
        fillArea(area)
        val dots = area.tiles('.').toList()
        val nd = dots.size
        data class Ops(val c: List<Char>, var i: Int = 0)
        val dot = Ops(['.'], 0)
        val reps: MutableMap<Point, Ops> = dots.associateWith { dot }.toMutableMap()
        while (reps.size != dots.size) {
            reps.forEach { [k, v] -> area[k] = v.c[v.i] }
            for ([d, o] in reps) {
                if (o == dot) {
                    val [n, w, e, s] = area.neighbors4(d).map { area[it] }
                    val nd = [n, w, e, s].count { it == '.'}
                    if (nd > 2) continue
                    if (nd == 2) {
                    val u = when {
                        w in "-FL" && n != '.' -> ['-', '7']
                        w in "-FL" && e == '.' && n == '.' -> ['-', 'J']
                        n in "|7F" &&
                    }


                }
            }
        }
        return calcTime(area)
}


    private fun fillArea(area: CharArea) {
        do {
            var updated = false
            area.tiles('.').forEach { p ->
                val [n, w, e, s] = area.neighbors4(p).map { area[it] }
                val u = when {
                    n in "#-LJ" && w in "#|J7" && s in ".|JL" && e in ".-7J" -> 'F'
                    n in "#-LJ" && e in "#|LF" && s in ".|JL" && w in ".-FL" -> '7'
                    s in "#-7F" && w in "#|J7" && n in ".|7F" && e in ".-7J" -> 'L'
                    s in "#-7F" && e in "#|LF" && n in ".|7F" && w in ".-FL" -> 'J'
                    w in ".F-L" && n in "#-LJ" && s in "#-7F" && e in ".-7J" -> '-'
                    n in ".F7|" && s in ".|LJ" && w in "#7J|" && e in "#FL|" -> '|'
                    w in "FL-" && e in "7J-" -> '-'
                    n in "7F|" && s in "JL|" -> '|'
                    e in "-7J" && s in "|LJ" -> 'F'
                    w in "-LF" && s in "|JL" -> '7'
                    n in "|7F" && e in "-7J" -> 'L'
                    n in "|7F" && w in "-FL" -> 'J'
                    else -> '.'
                }
                if (u != '.') {
                    area[p] = u
                    updated = true
                }
            }
        } while (updated)
    }

    private fun calcTime(area: CharArea): Long {
        var ms = 0L
        val mc = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)
        area.tiles { it !in "#." }.forEach { p ->
            val c = mc[area[p]]!!
            val pf = 1L + (p.x - 1) * 1000 + (p.y - 1)
            ms += c * pf
        }
        return ms
    }

    private fun singleCircuit(area: CharArea): Boolean {
        var steps = 0
        val start = Point(1, 1)
        var p = start
        var d: Direction = E
        do {
            p = p.move(d)
            steps++
            when (area[p]) {
                '.', '#' -> return false
                'F' -> d = if (d == W) S else E
                '7' -> d = if (d == N) W else S
                'L' -> d = if (d == S) E else N
                'J' -> d = if (d == S) W else N
            }
        } while (p != start)
        return steps == (area.xRange.count() - 2) * (area.yRange.count() - 2)
    }
}

val Day09Test by testSuite {
    val input = lines("Day09")

    with(Day09) {
        val sample1 = """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
            """.trimIndent().lines()
        val sample2 = """
                F-7
                |#|
                L-J
            """.trimIndent().lines()
        val sample3 = """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
            """.trimIndent().lines()
        test("one") {
            one(sample1) shouldBe 290521L
            one(sample2) shouldBe 50104L
            one(sample3) shouldBe 1853455L
            one(input) shouldBe 8086139415L
        }

        test("two") {
            two(sample1) shouldBe 662985L
            two(sample3) shouldBe 2663193L
//            two(input) shouldBe 0L
        }
    }
}
