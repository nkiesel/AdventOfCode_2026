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

    fun two(input: List<String>): String = solution(input, TWO)

    private fun solution(input: List<String>, part: Part): String {
        val [links, map] = parse(input)
        val corners = map.entries.filter { it.value.size == 2 }.map { it.key }
        val sp = ShortestPathSolver(links)
        val l01 = sp.shortestPath(corners[0], corners[1])!!
        val l02 = sp.shortestPath(corners[0], corners[2])!!
        var row = if (l01.first == l02.first) l01.second else sp.shortestPath(corners[0], corners[3])!!.second
        val grid = mutableListOf(row)
        val len = row.size
        var l = row.first()
        val ls = row.take(2).toMutableSet()
        var r = row.last()
        val rs = row.takeLast(2).toMutableSet()
        repeat(len - 1) {
            l = map[l]!!.first { it !in ls }
            r = map[r]!!.first { it !in rs }
            row = sp.shortestPath(l, r)!!.second
            grid += row
            ls += row.take(2)
            rs += row.takeLast(2)
        }

        if (part == ONE) return grid[len / 2][len / 2].toString()

        val t = listOf(Point(47, 30), Point(29, 59), Point(56, 35))
        val p = MutableList(4) { Point(0, 0) }
        for (y in 0 until len) for (x in 0 until len) {
            when (grid[y][x]) {
                1 -> p[0] = Point(x, y)
                2 -> p[1] = Point(x, y)
                3 -> p[2] = Point(x, y)
                2026 -> p[3] = Point(x, y)
            }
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
*/
