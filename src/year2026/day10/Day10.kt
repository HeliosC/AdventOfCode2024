package year2026.day10

import println
import readInput
import java.util.PriorityQueue

private data class Distance(val node: Pair<Int, Int>, val dist: Int): Comparable<Distance> {
    override fun compareTo(other: Distance): Int =
        this.dist.compareTo(other.dist)
}


private fun parseInput(input: List<String>): List<List<List<List<Char>>>> {
    val grids = mutableListOf<List<List<List<Char>>>>()

    var grid = mutableListOf<List<Char>>()
    input.forEach { line ->
        if (line.isNotBlank()) {
            grid.add(line.toList())
        } else {
            grids.add(sliceGrid(grid))
            grid = mutableListOf()
        }
    }
    grids.add(sliceGrid(grid))

    return grids
}

private fun sliceGrid(grid: List<List<Char>>): List<List<List<Char>>> {
    val separators = grid.first().indices.filter { x ->
        grid.indices.all { y ->
            grid[y][x] == '#'
        }
    }

    val parts = mutableListOf<List<List<Char>>>()
    for (separator in 0 until separators.lastIndex) {
        parts.add(
            grid.map { it.subList(separators[separator], separators[separator + 1] + 1) }
        )
    }

    return parts
}

private fun findDistance(part: List<List<Char>>): Int {
    val graph = buildGraph(part)
    //graph.println()

    val start = part.indexOfFirst { it.contains('@') }.let { yStart ->
        part[yStart].indexOfFirst { it == '@' } to yStart
    }

    val end = part.indexOfFirst { it.contains('S') }.let { yStart ->
        part[yStart].indexOfFirst { it == 'S' } to yStart
    }

    val distances = shortPath(graph, start)

    return distances[end]!!
}

private fun buildGraph(part: List<List<Char>>): Map<Pair<Int, Int>, Set<Pair<Int, Int>>> {
    val graph = mutableMapOf<Pair<Int, Int>, Set<Pair<Int, Int>>>()
    for (y in 1 until part.lastIndex) {
        for (x in 1 until part.first().lastIndex) {
            if (part[y][x] == '#') continue

            val neighbourgs = mutableSetOf<Pair<Int, Int>>()
            if (part[y+1][x] in setOf('@', '.', 'S'))
                neighbourgs.add(x to y+1)
            if (part[y-1][x] in setOf('@', '.', 'S'))
                neighbourgs.add(x to y-1)
            if (part[y][x+1] in setOf('@', '.', 'S'))
                neighbourgs.add(x+1 to y)
            if (part[y][x-1] in setOf('@', '.', 'S'))
                neighbourgs.add(x-1 to y)

            graph[x to y] = neighbourgs
        }
    }

    return graph
}

private fun shortPath(connections: Map<Pair<Int, Int>, Set<Pair<Int, Int>>>, start: Pair<Int, Int>): MutableMap<Pair<Int, Int>, Int> {
    val distances = mutableMapOf<Pair<Int, Int>, Int>()
    //val parents = mutableMapOf<Int, Int>()
    connections.keys.forEach { node ->
        distances[node] = Int.MAX_VALUE
        //parents[node] = -1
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
                //parents[nextNode] = node
            }
        }
    }

    return distances// to parents
}

fun main() {
    fun part1(input: List<String>): Long {
        var score = 1L
        //val grids = parseInput(input)
        val grids = parseInput(input)

        /*grids.forEach { grids ->
            println()
            grids.forEach { parts ->
                println()
                parts.forEach { y ->
                    println(y.joinToString(""))
                }
            }
        }*/

        grids.forEach { parts ->
            var scorePart = 0
            parts.forEach { part ->
                //part.display()

                scorePart += findDistance(part)//.println()
            }
            score *= scorePart
        }


        return score
    }

    fun part2(input: List<String>): Int {
        return 0
    }

    val testInput = readInput("10", 2026, testData = true)
    val input = readInput("10", 2026)

    part1(input).println()
    //part2(input).println()

    //check(part1(testInput) == 48384)
    //check(part2(testInput) == 0)
    //check(part1(input) == 30594170880)
    //check(part2(input) == 0)
}

private fun List<List<Char>>.display() {
    println("@@@@@@@@@@@@@@@@@@@@@@")
    this.forEach {
        println(it.joinToString(""))
    }
}