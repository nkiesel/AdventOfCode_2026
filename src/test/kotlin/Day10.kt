import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.collections.HashMap
import kotlin.collections.List
import kotlin.collections.buildList
import kotlin.collections.indices
import kotlin.collections.isNotEmpty
import kotlin.collections.listOf
import kotlin.collections.map
import kotlin.collections.maxOf
import kotlin.collections.mutableSetOf
import kotlin.collections.plusAssign
import kotlin.collections.set
import kotlin.collections.sumOf

object Day10 {
    private fun parse(input: List<String>): List<CharArea> {
        return input.chunkedBy(String::isEmpty).map { CharArea(it) }
    }

    fun one(input: List<String>): Long {
        return parse(input).map { a ->
            val agents = a.tiles('@').sortedBy { it.x }.toList()
            val shelters = a.tiles('S').sortedBy { it.x }.toList()
            val dots = a.tiles { it != '#' }.toSet()
            agents.indices.sumOf { i ->
                val agent = agents[i]
                val shelter = shelters[i]
                buildList {
                    for (x in agent.x..shelter.x) for (y in a.yRange.first + 1..<a.yRange.last) {
                        val p = Point(x, y)
                        if (p in dots) {
                            p.move(E).let { if (it in dots) add(UndirectedEdge(p, it)) }
                            p.move(S).let { if (it in dots) add(UndirectedEdge(p, it)) }
                        }
                    }
                }.let { ShortestPathSolver(it).shortestPath(agent, shelter)!!.first.toLong() }
            }
        }.product()
    }

    fun twoA(input: List<String>): Long {
        return parse(input).map { area ->
            val agents = area.tiles('@').sortedBy { it.x }.toList()
            val shelters = area.tiles('S').sortedBy { it.x }.toList()

            data class Path(val pos: List<Point>, val steps: Int)

            val queue = ArrayDeque<Path>()
            val seen = mutableSetOf<List<Point>>()
            seen += agents
            queue.addFirst(Path(agents, 0))
            var len = 0
            while (queue.isNotEmpty()) {
                val p = queue.removeFirst()
                if (p.pos == shelters) {
                    len = p.steps
                    break
                }
                for (d in [Direction.N, S, E, W]) {
                    val np = p.pos.map { a ->
                        val n = a.move(d)
                        if (area[n] != '#') n else a
                    }
                    if (seen.add(np)) queue.addLast(Path(np, p.steps + 1))
                }
            }
            len.toLong()
        }.product()
    }

    fun two(input: List<String>): Long = parse(input).map { area ->
        val agents = area.tiles('@').sortedBy { it.x }.toList()
        val shelters = area.tiles('S').sortedBy { it.x }.toList()
        val dirs: List<Direction> = [N, S, E, W]

        val dists = shelters.map { target ->
            Array(area.width) { IntArray(area.height) { -1 } }.apply {
                this[target.x][target.y] = 0
                val q = ArrayDeque<Point>().apply { add(target) }
                while (q.isNotEmpty()) {
                    val curr = q.removeFirst()
                    for (next in area.neighbors4(curr) { it != '#' }) {
                        if (this[next.x][next.y] == -1) {
                            this[next.x][next.y] = this[curr.x][curr.y] + 1
                            q.add(next)
                        }
                    }
                }
            }
        }

        fun heuristic(pos: List<Point>): Int = pos.indices.maxOf { i -> dists[i][pos[i].x][pos[i].y] }

        data class State(val pos: List<Point>, val steps: Int, val f: Int = steps + heuristic(pos))

        val open = PriorityQueue<State>(compareBy { it.f })
        val best = HashMap<List<Point>, Int>()

        open.add(State(agents, 0))
        best[agents] = 0

        var ans = 0
        while (open.isNotEmpty()) {
            val (pos, steps) = open.poll()
            if (pos == shelters) {
                ans = steps
                break
            }
            if (steps > (best[pos] ?: Int.MAX_VALUE)) continue

            for (d in dirs) {
                val nextPos = pos.map { p ->
                    val next = p.move(d)
                    if (area[next] != '#') next else p
                }
                val nextSteps = steps + 1
                if (nextSteps < (best[nextPos] ?: Int.MAX_VALUE)) {
                    best[nextPos] = nextSteps
                    open.add(State(nextPos, nextSteps))
                }
            }
        }
        ans.toLong()
    }.product()
}

val Day10Test by testSuite {
    val input = lines("Day10")

    val sample1 = """
                ###################
                #@#...#@....#@....#
                #.#.#.#.###.#.#####
                #...#.#.#.#.#.#...#
                #.#####.#.#.#.#.#.#
                #....S#...#S#...#S#
                ###################

                #########################
                #@..#.#@....#@..#.#@....#
                #.###.#.#####.#.#.#####.#
                #.....#.#...#.#.#.#.#...#
                #####.#.#.###.###.#.#.###
                #....S#....S#....S#....S#
                #########################

                #########################
                #@..#...#@....#.#@......#
                #.#.#.#.#.#####.#.#.#####
                #.#...#.#.#.....#.#.....#
                #.#######.#.###.#.#####.#
                #...#...#.#...#.#.#...#.#
                #.#.#.###.###.#.#.###.#.#
                #.#....S#.....#S#...#..S#
                #########################
            """.trimIndent().lines()

    with(Day10) {
        test("one") {
            one(sample1) shouldBe 48384L
            one(input) shouldBe 46134067200L
        }

        test("two") {
            twoA(sample1) shouldBe 21L * 16L * 34L
            two(sample1) shouldBe 21L * 16L * 34L
            two(input) shouldBe 951400800L
        }
    }
}

/*
This was fun.  I first developed twoA for part 2 and that works, but takes too long of time.  So had to use another
implementation with PriorityQueue after I saw someone else mentioning that as their solution.
*/
