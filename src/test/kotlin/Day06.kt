import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day06 {
    private fun parse(input: List<String>): Pair<List<UndirectedEdge<Int>>, Map<Int, List<Int>>> {
        val links = mutableListOf<UndirectedEdge<Int>>()
        val map = mutableMapOf<Int, MutableList<Int>>()
        input.forEach { line ->
            val [from, to] = line.ints(withNegative = false).run { first() to drop(1) }
            map.getOrPut(from, ::mutableListOf) += to
            to.forEach {
                links += UndirectedEdge(from, it)
                map.getOrPut(it, ::mutableListOf) += from
            }
        }
        return links to map
    }

    fun one(input: List<String>): Int = solution(input, ONE).toInt()

    fun oneA(input: List<String>): Int {
        val [_, map] = parse(input)
        val m = map.mapValues { it.value.toMutableSet() }.toMutableMap()
        while (m.size > 1) {
            val edges = m.entries.filter { it.value.size < 4 }.map { it.key }.toSet()
            m.keys.removeAll(edges)
            m.values.forEach { it.removeAll(edges) }
        }
        return m.keys.first()
    }

    fun two(input: List<String>): String = solution(input, TWO)

    private fun solution(input: List<String>, part: Part): String {
        val [links, map] = parse(input)
        val corners = map.entries.filter { it.value.size == 2 }.map { it.key }
        val sp = ShortestPathSolver(links)
        val l01 = sp.shortestPath(corners[0], corners[1])!!
        val l02 = sp.shortestPath(corners[0], corners[2])!!
        val l03 = sp.shortestPath(corners[0], corners[3])!!
        val len = minOf(l01.second.size, l02.second.size)
        val br = if (l01.first > len) 1 else if (l02.first > len) 2 else 3
        val tr = if (br != 1) 1 else 2
        val bl = mutableListOf(1, 2, 3)
        bl.removeAll([br, tr])
        val left = when (bl.first()) {
            1 -> l01
            2 -> l02
            else -> l03
        }.second
        val right = sp.shortestPath(corners[tr], corners[br])!!.second
        val grid = mutableListOf((if (tr == 1) l01 else l02).second)
        for (y in 1 until len) {
            grid += sp.shortestPath(left[y], right[y])!!.second
        }

        if (part == ONE) return grid[len / 2][len / 2].toString()

        val t = [Point(47, 30), Point(29, 59), Point(56, 35)]
        val p = MutableList(4) { Point(0, 0) }
        val required = [1, 2, 3, 2026]
        for (y in 0 until len) for (x in 0 until len) {
            val i = required.indexOf(grid[y][x])
            if (i != -1) p[i] = Point(x, y)
        }

        val s = p.map { rotateAndFlip(it, len) }
        val i = s[0].indices.first { (t[0] - s[0][it]).let { d -> s[1][it] + d == t[1] && s[2][it] + d == t[2] } }
        return (s[3][i] + t[0] - s[0][i]).toString()
    }

    private fun rotateAndFlip(p: Point, size: Int): List<Point> {
        val max = size - 1
        val (x, y) = p
        return listOf(
            p,
            Point(max - y, x),
            Point(max - x, max - y),
            Point(y, max - x),
            Point(max - x, y),
            Point(y, x),
            Point(x, max - y),
            Point(max - y, max - x),
        )
    }

}

val Day06Test by testSuite {
    val input = lines("Day06")

    with(Day06) {
        test("one") {
            val sample1 = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
            """.trimIndent().lines()
            one(sample1) shouldBe 6
            one(input) shouldBe 827
            oneA(sample1) shouldBe 6
            oneA(input) shouldBe 827
        }

        test("two") {
            two(input) shouldBe "[43,36]"
        }
    }
}

/*
Another very nice puzzle.  There might be a better way to create the grid than what I did with my ShortestPath, so
I will think about it a bit more.

After solving both, I also combined them into a single function to avoid code duplication.

One more update: came up with another idea for part 1: simply remove all items that have less than 4 links. That
shrinks the map until it only has the central item left.
*/
