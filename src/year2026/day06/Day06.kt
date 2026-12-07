package year2026.day06

import println
import readInput
import java.util.PriorityQueue
import kotlin.math.absoluteValue
import kotlin.math.sign

private data class Distance(val node: Int, val dist: Int): Comparable<Distance> {
    override fun compareTo(other: Distance): Int =
        this.dist.compareTo(other.dist)
}

fun main() {
    fun formatInput(input: List<String>): Map<Int, Set<Int>> {
        val connections: MutableMap<Int, Set<Int>> = input.associate { connection ->
            connection.substringBefore('-').toInt() to
                    connection.substringAfter('-')
                        .split(',').map { it.toInt() }.toSet()
        }.toMutableMap()

        connections.toMutableMap().entries.forEach { (from, value) ->
            value.forEach { to ->
                val connection = connections.getOrDefault(to, setOf()).toMutableSet()
                connection.add(from)
                connections[to] = connection
            }
        }

        return connections
    }

    fun shortPath(connections: Map<Int, Set<Int>>, start: Int): Pair<Map<Int, Int>, Map<Int, Int>> {
        val distances = mutableMapOf<Int, Int>()
        val parents = mutableMapOf<Int, Int>()
        connections.keys.forEach { node ->
            distances[node] = Int.MAX_VALUE
            parents[node] = -1
        }
        distances[start] = 0

        val pq: PriorityQueue<Distance> = PriorityQueue()
        pq.add(Distance(start, 0))

        while (pq.isNotEmpty()) {
            val (node, distance) = pq.poll()

            connections[node]!!.forEach { nextNode ->
                if (distances[nextNode]!! > distance + 1) {
                    distances[nextNode] = distance + 1
                    pq.add(Distance(nextNode, distance + 1))
                    parents[nextNode] = node
                }
            }
        }

        return distances to parents
    }

    fun buildPath(parents: Map<Int, Int>, end: Int): MutableList<Int> {
        val path = mutableListOf(end)
        var parent = parents[end]!!

        while (parent != -1) {
            path.add(parent)
            parent = parents[parent]!!
        }

        return path.asReversed()
    }

    fun part1(input: List<String>): Int {
        val connections = formatInput(input)

        var corners = connections.filter { it.value.size == 2 }.map { it.key }
        val cornerStart = corners[0]
        corners = corners.drop(1)

        val (distances, parents) = shortPath(connections, cornerStart)

        val cornersDistance = corners.associateWith { distances[it]!! }.toMutableMap()
        val cornerShort = cornersDistance.minBy { it.value }.key
        cornersDistance.remove(cornerShort)

        val cornerLong = cornersDistance.minBy { it.value }.key
        cornersDistance.remove(cornerLong)

        val cornerDiagonal = cornersDistance.keys.single()

        val pathShort = buildPath(parents, cornerShort)

        val (_, parents2) = shortPath(connections, cornerDiagonal)
        val pathShort2 = buildPath(parents2, cornerLong)

        val mid1 = pathShort[pathShort.size/2]
        val mid2 = pathShort2[pathShort2.size/2]

        val (_, parentsMid) = shortPath(connections, mid1)
        val pathShortMid = buildPath(parentsMid, mid2)

        val mid = pathShortMid[pathShortMid.size/2]
        return mid
    }

    fun part2(input: List<String>, a: Pair<Int, Pair<Int, Int>>, b: Pair<Int, Pair<Int, Int>>, m: Int): String {

        val connections = formatInput(input)

        var corners = connections.filter { it.value.size == 2 }.map { it.key }
        val cornerStart = corners[0]
        corners = corners.drop(1)

        val (distances, parents) = shortPath(connections, cornerStart)

        val cornersDistance = corners.associateWith { distances[it]!! }.toMutableMap()
        val cornerShort = cornersDistance.minBy { it.value }.key
        cornersDistance.remove(cornerShort)

        val cornerLong = cornersDistance.minBy { it.value }.key

        val pathShort = buildPath(parents, cornerShort)
        val pathLong = buildPath(parents, cornerLong)

        val (aDistances, _) = shortPath(connections, a.first)
        val ax = pathShort.withIndex().minBy { aDistances[it.value]!! }
        val ay = pathLong.withIndex().minBy { aDistances[it.value]!! }
        val a0 = ax.index to ay.index

        val (bDistances, _) = shortPath(connections, b.first)
        val bx = pathShort.withIndex().minBy { bDistances[it.value]!! }
        val by = pathLong.withIndex().minBy { bDistances[it.value]!! }
        val b0 = bx.index to by.index

        val ab0 = b0 - a0
        val ab = b.second - a.second

        val (mDistances, _) = shortPath(connections, m)
        val mx = pathShort.withIndex().minBy { mDistances[it.value]!! }
        val my = pathLong.withIndex().minBy { mDistances[it.value]!! }
        val m0 = mx.index to my.index

        val am0 = m0 - a0

        val am = if (ab.first.absoluteValue == ab0.first.absoluteValue) {
            am0.first * (ab0.first*ab.first).sign to am0.second * (ab0.second*ab.second).sign
        } else {
            am0.second * (ab0.second*ab.first).sign to am0.first * (ab0.first*ab.second).sign
        }

        val mCoord = a.second + am
        return "${mCoord.first},${mCoord.second}"
    }

    val testInput = readInput("06", 2026, testData = true)
    val input = readInput("06", 2026)

    //part1(input).println()
    //part2(testInput, 1 to (11 to 20), 2 to (10 to 22), 7).println()
    part2(input, 1 to (47 to 30), 2 to (29 to 59), 2026).println()

    check(part1(testInput) == 6)
    check(part2(testInput, 1 to (11 to 20), 2 to (10 to 22), 7) == "12,22")
    check(part1(input) == 1631)
    check(part2(input, 1 to (47 to 30), 2 to (29 to 59), 2026) == "33,50")
}

private operator fun Pair<Int, Int>.minus(b: Pair<Int, Int>) =
    (this.first - b.first) to (this.second - b.second)

private operator fun Pair<Int, Int>.plus(b: Pair<Int, Int>) =
    (this.first + b.first) to (this.second + b.second)
