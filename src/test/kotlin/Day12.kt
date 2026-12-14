import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

object Day12 {

    private enum class Entry {
        T, B, L, R;

        fun opposite(): Entry = when (this) {
            T -> B
            B -> T
            L -> R
            R -> L
        }

        companion {
            operator fun invoke(p: Point, maxCoord: Int): Entry = when {
                p.x == 0 -> L
                p.y == 0 -> T
                p.x == maxCoord -> R
                p.y == maxCoord -> B
                else -> error("Not an edge point: $p")
            }
        }
    }

    private class Room(val rec: CharArea, val mun: CharArea) {
        private val n = rec.xRange.last + 1

        fun initialDists(): LongArray {
            val munMax = mun.xRange.last
            val doors = mun.tiles('.').filter { it in mun.edges() }.associateBy { Entry(it, munMax) }

            val edges = buildList {
                for (p in mun.tiles('.')) {
                    for (dir in [Direction.S, Direction.E]) {
                        val next = p.move(dir)
                        if (mun.getOrNull(next) == '.') {
                            add(UndirectedEdge(p, next))
                        }
                    }
                }
            }

            val sps = ShortestPathSolver(undirectedEdges = edges)
            val distMatrix = LongArray(16) { Long.MAX_VALUE }

            for ([startEntry, startPos] in doors) {
                val distMap = sps.shortestDistances(listOf(startPos))
                for ([endEntry, endPos] in doors) {
                    if (startEntry != endEntry) {
                        distMatrix[startEntry.ordinal * 4 + endEntry.ordinal] = distMap.getOrDefault(endPos, Long.MAX_VALUE)
                    }
                }
            }
            return distMatrix
        }

        fun nextDists(prev: Map<Char, LongArray>): LongArray {
            val entries = Entry.entries
            val edges = buildList {
                for (p in rec.tiles()) {
                    val subMatrix = prev[rec[p]]!!
                    for (i in 0 until 4) {
                        for (j in i + 1 until 4) {
                            val w = subMatrix[i * 4 + j]
                            if (w != Long.MAX_VALUE) {
                                add(UndirectedEdge(p to entries[i], p to entries[j], w))
                            }
                        }
                    }
                    for ([exitEntry, dir] in [Entry.B to Direction.S, Entry.R to Direction.E]) {
                        val next = p.move(dir)
                        if (rec.getOrNull(next) != null) {
                            add(UndirectedEdge(p to exitEntry, next to exitEntry.opposite()))
                        }
                    }
                }
            }

            val sps = ShortestPathSolver(undirectedEdges = edges)
            val boundaries = entries.associateWith { entry ->
                when (entry) {
                    L -> rec.yRange.map { Point(0, it) to entry }
                    R -> rec.yRange.map { Point(n - 1, it) to entry }
                    T -> rec.xRange.map { Point(it, 0) to entry }
                    B -> rec.xRange.map { Point(it, n - 1) to entry }
                }
            }

            val nextMatrix = LongArray(16) { Long.MAX_VALUE }
            for (startEntry in entries) {
                val distMap = sps.shortestDistances(boundaries[startEntry]!!)
                for (endEntry in entries) {
                    if (startEntry != endEntry) {
                        nextMatrix[startEntry.ordinal * 4 + endEntry.ordinal] =
                            boundaries[endEntry]!!.minOf { distMap.getOrDefault(it, Long.MAX_VALUE) }
                    }
                }
            }
            return nextMatrix
        }
    }

    private fun parse(input: List<String>) = input.chunkedBy(String::isEmpty).chunked(4).associate { lines ->
        lines[0][0][6] to Room(CharArea(lines[1]), CharArea(lines[2]))
    }

    fun one(input: List<String>): Long {
        val rooms = parse(input)
        var dists = rooms.mapValues { [_, room] -> room.initialDists() }
        repeat(9) {
            dists = rooms.mapValues { [_, room] -> room.nextDists(dists) }
        }
        return dists['T']!![Entry.L.ordinal * 4 + Entry.R.ordinal]
    }
}

val Day12Test by testSuite {
    val input = lines("Day12")

    val sample1 = """
                Room "T":

                92tt9
                2929t
                TTt2T
                ttt29
                99t9t

                ##.##
                ##..#
                ..#..
                #...#
                ##.##


                Room "t":

                t9tt9
                9t2tt
                t9t9t
                tt22t
                9tt29

                ##.##
                ##..#
                ..#..
                #..##
                ##.##


                Room "9":

                92229
                ttt9t
                t2ttt
                t9t29
                9tt9t

                ##.##
                ###.#
                ..#..
                #.###
                ##.##


                Room "2":

                92299
                222t2
                222t2
                9t222
                29229

                ##.##
                #..##
                ..#..
                ##..#
                ##.##
            """.trimIndent().lines()

    with(Day12) {
        test("one") {
            one(sample1) shouldBe 19472200L
            one(input) shouldBe 1085297495212580L
        }
    }
}
