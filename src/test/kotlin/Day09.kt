import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day09 {
    private fun parse(input: List<String>) = CharArea(input).surround('#')

    fun one(input: List<String>): Long {
        with(parse(input)) {
            fillArea()
            return calcTime()
        }
    }

    fun two(input: List<String>): Long {
        val area = parse(input)
        with(area) {
            fillArea()
            val totalTrackTiles = tiles { it != '#' }.count()
            val start = Point(1, 1)

            fun solve(): Long? {
                val dots = tiles('.').toList()
                if (dots.isEmpty()) {
                    return if (loopLength(start) == totalTrackTiles) calcTime() else null
                }

                val target = dots.firstOrNull { p -> neighbors4(p).count { area[it] == '.' } <= 2 } ?: dots.first()

                for (choice in validPipes(target)) {
                    area[target] = choice
                    val newlyFilled = [target] + fillArea()
                    if (newlyFilled.none { loopLength(it) < totalTrackTiles }) solve()?.let { return it }
                    newlyFilled.forEach { area[it] = '.' }
                }
                return null
            }

            return solve()!!
        }
    }

    private val mc = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)

    context(area: CharArea)
    private fun calcTime(): Long =
        area.tiles { it in mc.keys }.sumOf { p -> mc[area[p]]!! * (p.x * 1000L + p.y - 1000L) }

    context(area: CharArea)
    private fun validPipes(p: Point): List<Char> {
        val [n, w, e, s] = area.neighbors4(p).map { area[it] }

        val mustN = n in "|7F"
        val canN = mustN || n == '.'
        val mustS = s in "|LJ"
        val canS = mustS || s == '.'
        val mustW = w in "-FL"
        val canW = mustW || w == '.'
        val mustE = e in "-7J"
        val canE = mustE || e == '.'

        return buildList {
            if (canN && canS && !mustW && !mustE) add('|')
            if (canW && canE && !mustN && !mustS) add('-')
            if (canS && canE && !mustN && !mustW) add('F')
            if (canS && canW && !mustN && !mustE) add('7')
            if (canN && canE && !mustS && !mustW) add('L')
            if (canN && canW && !mustS && !mustE) add('J')
        }
    }

    context(area: CharArea)
    private fun fillArea(): List<Point> {
        val changed = mutableListOf<Point>()
        do {
            var updated = false
            for (p in area.tiles('.')) {
                val opts = validPipes(p)
                when (opts.size) {
                    0 -> {
                        changed.forEach { area[it] = '.' }
                        return emptyList()
                    }

                    1 -> {
                        area[p] = opts[0]
                        changed.add(p)
                        updated = true
                    }
                }
            }
        } while (updated)
        return changed
    }

    context(area: CharArea)
    private fun loopLength(start: Point): Int {
        var steps = 0
        var p = start
        var d: Direction = when (area[start]) {
            '|', 'L', 'J' -> N
            '-', '7' -> W
            'F' -> E
            else -> return Int.MAX_VALUE
        }
        do {
            p = p.move(d)
            steps++
            when (area[p]) {
                '.', '#' -> return Int.MAX_VALUE
                'F' -> d = if (d == W) S else E
                '7' -> d = if (d == N) W else S
                'L' -> d = if (d == S) E else N
                'J' -> d = if (d == S) W else N
            }
        } while (p != start)
        return steps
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
            two(input) shouldBe 8740966149L
        }
    }
}
