import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day06 {
    private fun parse(input: List<String>): Pair<List<UndirectedEdge<Int>>, Map<Int, List<Int>>> {
        val links = mutableListOf<UndirectedEdge<Int>>()
        val map = mutableMapOf<Int, MutableList<Int>>()
        input.forEach { line ->
            val n = line.ints(withNegative = false)
            map.getOrPut(n[0]) { mutableListOf() }.addAll(n.drop(1))
            n.drop(1).forEach { i ->
                links.add(UndirectedEdge(n[0], i))
                map.getOrPut(i, { mutableListOf() }).add(n[0])
            }
        }
        return links to map
    }

    fun one(input: List<String>): Int {
        val [links, map] = parse(input)
        val corners = map.entries.filter { it.value.size == 2 }.map { it.key }
        val sp = ShortestPathSolver(links)
        val l01 = sp.shortestPath(corners[0], corners[1])!!
        val l02 = sp.shortestPath(corners[0], corners[2])!!
        var row = if (l01.first == l02.first) l01.second else sp.shortestPath(corners[0], corners[3])!!.second
        val len = row.size
        val x = len / 2
        var l = row.first()
        val ls = row.take(2).toMutableSet()
        var r = row.last()
        val rs = row.takeLast(2).toMutableSet()
        for (y in 1..x) {
            l = map[l]!!.first { it !in ls }
            r = map[r]!!.first { it !in rs }
            row = sp.shortestPath(l, r)!!.second
            if (y == x) return row[x]
            ls.addAll(row.take(2))
            rs.addAll(row.takeLast(2))
        }
        error("Should not happen")
    }

    fun two(input: List<String>): String {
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
            ls.addAll(row.take(2))
            rs.addAll(row.takeLast(2))
        }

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

        val s = p.map { symmetries(it, len) }
        for (i in s[0].indices) {
            val d = t[0] - s[0][i]
            if (s[1][i] + d == t[1] && s[2][i] + d == t[2]) {
                val result = s[3][i] + d
                return result.toString().removeSurrounding("[", "]")
            }
        }
        error("Should not happen")
    }

    private fun symmetries(p: Point, size: Int): List<Point> {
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
            two(input) shouldBe "43,36"
        }
    }
}

/*
Another very nice puzzle.  There might be a better way to create the grid than what I did with my ShortestPath, so
I will think about it a bit more.
*/
