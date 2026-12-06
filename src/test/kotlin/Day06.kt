import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe
import jdk.internal.org.jline.utils.Colors.s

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
        var p1 = Point(0, 0)
        var p2 = Point(0, 0)
        var p3 = Point(0, 0)
        var p2026 = Point(0, 0)
        for (y in 0 until len) for (x in 0 until len) {
            when (grid[y][x]) {
                1 -> p1 = Point(x, y)
                2 -> p2 = Point(x, y)
                3 -> p3 = Point(x, y)
                2026 -> p2026 = Point(x, y)
            }
        }
        val t1 = Point(47, 30)
        val t2 = Point(29, 59)
        val t3 = Point(56, 35)
        val p1s = symmetries(p1)
        val p2s = symmetries(p2)
        val p3s = symmetries(p3)
        val p2026s = symmetries(p2026)
        for (i in p1s.indices) {
            val d = t1 - p1s[i]
            if (p2s[i] + d == t2 && p3s[i] + d == t3) {
                val result = p2026s[i] + d
                return result.toString().removeSurrounding("[", "]")
            }
        }
        error("Should not happen")
    }

    private fun symmetries(p: Point, size: Int = 41): List<Point> {
        val max = size - 1
        val (x, y) = p
        return listOf(
            p,                           // 0°
            Point(max - y, x),           // 90° CW
            Point(max - x, max - y),     // 180°
            Point(y, max - x),           // 270° CW
            Point(max - x, y),           // 0° + horizontal flip
            Point(y, x),                 // 90° CW + horizontal flip
            Point(x, max - y),           // 180° + horizontal flip
            Point(max - y, max - x)      // 270° CW + horizontal flip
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
