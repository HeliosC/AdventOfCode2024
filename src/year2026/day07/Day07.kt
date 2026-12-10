package year2026.day07

import println
import readInput
import java.io.File

private sealed interface Instruction {
    data class At(val x: Int, val y: Int): Instruction
    data class From(val from: String, val x: Int, val y: Int): Instruction
    data class Between(val a: String, val b: String): Instruction
    //data class FromMid(val mid: String, val side: String): Instruction
}

fun main() {
    fun parseInput(input: List<String>): Map<String, List<Instruction>> {
        val positions = mutableMapOf<String, List<Instruction>>()

        input.forEach { instruction ->
            val (node, afterNode) = instruction.split(" is ")

            val position = when {
                afterNode.startsWith("at ") ->
                    afterNode.split("at ").last().split(',').let {
                        Instruction.At(it.first().toInt(), it.last().toInt())
                    }

                afterNode.startsWith("between ") ->
                    afterNode.split("between ").last().split(" and ").let {
                        /*val firstNodePosition = positions.getOrDefault(it.first(), listOf()).toMutableList()
                        firstNodePosition.add(
                            Instruction.FromMid(node, it.last())
                        )
                        positions[it.first()] = firstNodePosition

                        val secondNodePosition = positions.getOrDefault(it.last(), listOf()).toMutableList()
                        secondNodePosition.add(
                            Instruction.FromMid(node, it.first())
                        )
                        positions[it.last()] = secondNodePosition*/

                        Instruction.Between(it.first(), it.last())
                    }

                else -> afterNode.split(" from ").let { (delta, newNode) ->
                    delta.split(',').let { delta ->
                        /*val newNodePosition = positions.getOrDefault(newNode, listOf()).toMutableList()
                        newNodePosition.add(
                            Instruction.From(node, -delta.first().toInt(), -delta.last().toInt())
                        )
                        positions[newNode] = newNodePosition*/

                        Instruction.From(newNode, delta.first().toInt(), delta.last().toInt())
                    }
                }
            }

            val nodePositions = positions.getOrDefault(node, listOf()).toMutableList()
            nodePositions.add(position)
            positions[node] = nodePositions
        }

        return positions
    }


    fun calculatePosition(instructions: Map<String, List<Instruction>>, node: String, path: MutableList<Pair<String, Instruction>>): Pair<Int, Int>? {


        //println(node)
        instructions[node]!!.forEach { instruction ->
            val pair = node to instruction
            if (pair in path)
                return@forEach
            path.add(pair)

            try {
                return when (instruction) {
                    is Instruction.At -> instruction.x to instruction.y
                    is Instruction.Between -> (calculatePosition(instructions, instruction.a, path)!! + calculatePosition(
                        instructions,
                        instruction.b,
                        path
                    )!!) / 2

                    is Instruction.From -> calculatePosition(
                        instructions,
                        instruction.from,
                        path
                    )!! + (instruction.x to instruction.y)

                    /*is Instruction.FromMid -> calculatePosition(instructions, instruction.mid,
                        path)!! * 2 - calculatePosition(
                        instructions,
                        instruction.side,
                        path
                    )!!*/
                }
            }catch (e: Exception) {
                println(path + pair)
                //println(pair)
                return@forEach
            }
        }
        return null
    }

    fun part1(input: List<String>): String {
        val instructions = parseInput(input)
        return ""
        //return calculatePosition(instructions, "SHOVEL").toList().joinToString(",")
    }

    fun part2(input: List<String>): String {
        var instructions = parseInput(input).toMutableMap()


        val oui = instructions.values.map { rules ->
            rules.map {
                when (it) {
                    is Instruction.At -> setOf()
                    is Instruction.Between -> setOf(it.a, it.b)
                    is Instruction.From -> setOf(it.from)
                }
            }.flatten()
        }.flatten().toMutableSet()

        instructions.keys.forEach {
            oui.add(it)
        }

        oui.count().println()

        var file = ""
        oui.forEach {
            file += "$it=(0,0)\n"
        }

        instructions.forEach { (point, rules) ->
            rules.forEach { rule ->
                file += when (rule) {
                    is Instruction.At -> "SoitValeur($point, (${rule.x},${rule.y}))"
                    is Instruction.Between -> //"$point=MilieuCentre(${rule.a}, ${rule.b})"
                        "SoitValeur($point, (${rule.a}+${rule.b})/2)\n" +
                                "SoitValeur(${rule.a}, (2*$point-${rule.b}))\n" +
                                "SoitValeur(${rule.b}, (2*$point-${rule.a}))"

                    is Instruction.From ->
                        "SoitValeur($point, ${rule.from}+(${rule.x},${rule.y}))\n" +
                                "SoitValeur(${rule.from}, $point-(${rule.x},${rule.y}))"
                } + "\n"
            }
        }

        File("/Users/christophesikes/Documents/dev/AdventOfCode2024/src/year2026/day07/geogebra.txt").writeText(file)

        //println(file)

        return ""

        //instructions.values.count { it.first() is Instruction.At }.println()

        instructions.entries.forEach { (node, nodeInstructions) ->
            nodeInstructions.firstOrNull { it is Instruction.At }?.also {
                instructions[node] = listOf(it)
            }
        }

        println(
            "" + instructions.values.count { it.first() is Instruction.At } + " / " +
                    instructions.count()
        )

        calculatePosition(instructions, "X", mutableListOf()).println()
        return ""

        while (instructions["X"]!!.first() !is Instruction.At) {
            instructions.entries.forEach { (node, nodeInstructions) ->
                //println(node)
                calculatePosition(instructions, node, mutableListOf())?.also {
                    instructions[node] = listOf(Instruction.At(it.first, it.second))
                }
            }

            println(
                "" + instructions.values.count { it.first() is Instruction.At } + " / " +
                        instructions.count()
            )

            println(instructions["X"])
        }

        //println(instructions)

        return ""
        /*return calculatePosition(instructions, "X").toList().joinToString(",")

        return ""
        instructions.keys.mapNotNull { node ->
            try {
                val position = calculatePosition(instructions, node)
                instructions[node] = Instruction.At(position.first, position.second)
            } catch (e: Exception) {
                null
            }
        }

        val positions = instructions.filterValues { it is Instruction.At }.mapValues { (it.value as Instruction.At).x to (it.value as Instruction.At).y }

        println(positions)

        for (a in positions) {
            for (b in positions) {
                if (a.value.first == b.value.first || a.value.second == b.value.second)
                    continue

                if (positions.values.contains(a.value.first to b.value.second) &&
                    positions.values.contains(a.value.second to b.value.first)) {
                    println("OUAIS $a $b")
                }
            }
        }

        return ""
        return calculatePosition(instructions, "X").toList().joinToString(",")*/
    }

    val testInput = readInput("07", 2026, testData = true)
    val input = readInput("07", 2026)

    //part1(input).println()
    part2(testInput).println()

    //check(part1(testInput) == 10185,13797)
    //check(part1(input) == 14770,18422)
    //check(part2(input) == 0)
}

private operator fun Pair<Int, Int>.plus(b: Pair<Int, Int>) =
    (this.first + b.first) to (this.second + b.second)

private operator fun Pair<Int, Int>.minus(b: Pair<Int, Int>) =
    (this.first - b.first) to (this.second - b.second)

private operator fun Pair<Int, Int>.times(b: Int) =
    (this.first*b) to (this.second*b)

private operator fun Pair<Int, Int>.div(b: Int) =
    (this.first/b) to (this.second/b)
