package year2025.day10

import println
import readInput

data class Machine(
    val lightDiagram: String,
    val schematics: List<List<Int>>,
    val joltage: List<Int>
)

fun main() {
    fun parseInput(input: List<String>): List<Machine> =
        input.map { line ->
            val (lightDiagram, schematics, joltage) = line.split(Regex("(] )|( \\{)"))
            Machine(
                lightDiagram.drop(1),
                schematics.split(" ").map { s -> s.substring(1, s.lastIndex).split(',').map { it.toInt() } },
                joltage.dropLast(1).split(",").map { it.toInt() }
            )
        }

    fun part1(input: List<String>): Int {
        var score = 0

        return score
    }

    fun distributeJoltageInSchematics(
        remainingJoltage: Int,
        schematicsUsage: List<Int>,
        schematicMaxPushRemaining: List<Int>,
        callback: (List<Int>) -> Unit
    ) {
        if (remainingJoltage == 0) {
            callback(schematicsUsage)
            return
        }
        //val firstSchematicToFill = schematicsUsage.indexOfLast { it != 0 }.takeIf { it != -1 } ?: 0
        val firstSchematicNotNull = schematicsUsage.indexOfLast { it != 0 }.takeIf { it != -1 } ?: 0
        /* println(schematicsUsage)
        println(schematicMaxPushRemaining)
        println(firstSchematicNotNull) */
        val firstSchematicToFill = schematicsUsage.withIndex().toList().subList(firstSchematicNotNull, schematicsUsage.size).firstOrNull {
            it.value < schematicMaxPushRemaining[it.index]
        }?.index ?: return

        for (schematic in firstSchematicToFill..schematicsUsage.lastIndex) {
            distributeJoltageInSchematics(
                remainingJoltage - 1,
                schematicsUsage.toMutableList().also { it[schematic]++ },
                schematicMaxPushRemaining,
                callback
            )
        }
    }

    fun nextJoltage(
        remainingLights: List<Int>,
        joltage: List<Int>,
        remainingJoltage: List<Int>,
        schematics: List<List<Int>>,
        schematicsPushed: Map<List<Int>, Int>,
        maxPushes: Int?,
        callback: (Map<List<Int>, Int>) -> Unit
    ) {
        if (remainingLights.isEmpty()) {
            callback(schematicsPushed)
            return
        }

        val light = remainingLights.map { light -> light to schematics.count { light in it } }//.also { println(it) }
            .minByOrNull { it.second }!!.first
        val newLights = remainingLights.toMutableList().also { it.remove(light) }

        val schematicsWithLight = schematics.filter { light in it }
        val schematicsWithoutLight = schematics.filter { light !in it }

        /*val remainingLightJoltage = (remainingJoltage[light] - schematicsWithLight.size).coerceAtLeast(0)
        distributeJoltageInSchematics(
            remainingJoltage,
            schematicsWithLight.mapIndexed { index, _ -> if (index) < 1 }
        ) { schematicsUsage ->*/

        if (maxPushes != null && remainingJoltage.max() + schematicsPushed.values.sum() > maxPushes) {
            return
        }

        val schematicMaxPushRemaining = schematicsWithLight.map { schematic ->
            schematic.minOf { l -> remainingJoltage[l] }
        }
        distributeJoltageInSchematics(remainingJoltage[light], schematicsWithLight.map { 0 }, schematicMaxPushRemaining) { schematicsUsage ->
            val newSchematicsPushed = schematicsPushed.toMutableMap()
            val newRemainingJoltage = remainingJoltage.toMutableList()

            schematicsUsage.forEachIndexed { schematicIndexInFilter, schematicUsage ->
                val schematic = schematicsWithLight[schematicIndexInFilter]
                newSchematicsPushed[schematic] = (newSchematicsPushed[schematic] ?: 0) + schematicUsage
                schematic.forEach { light ->
                    newRemainingJoltage[light] -= schematicUsage
                }
            }

            if (newRemainingJoltage.any { it < 0}) {
                return@distributeJoltageInSchematics
            } else {
                nextJoltage(newLights, joltage, newRemainingJoltage, schematicsWithoutLight, newSchematicsPushed, maxPushes, callback)
            }
        }
    }

    fun part2(input: List<String>): Int {
        var score = 0
        val ratio = 4
        val machines = parseInput(input)

        machines.forEachIndexed { index, machine ->
            println("machine $index: $machine")

            var minReducedPushes = Int.MAX_VALUE
            nextJoltage(
                remainingLights = machine.joltage.indices.toList(),
                joltage = machine.joltage.map { it / ratio },
                remainingJoltage = machine.joltage.map { it / ratio },
                schematics = machine.schematics,
                schematicsPushed = machine.schematics.associateWith { 0 },
                null
            ) {
                val reducedPushes = it.values.sum()

                if (reducedPushes < minReducedPushes) {
                    minReducedPushes = reducedPushes
                }
            }

            println("reduced pushes: $minReducedPushes")

            val maxPushes = if (minReducedPushes != Int.MAX_VALUE) {
                (minReducedPushes + machine.joltage.size) * ratio
            } else {
                null
            }

            var minPushes = Int.MAX_VALUE

            nextJoltage(
                remainingLights = machine.joltage.indices.toList(),
                joltage = machine.joltage,
                remainingJoltage = machine.joltage,
                schematics = machine.schematics,
                schematicsPushed = machine.schematics.associateWith { 0 },
                maxPushes = maxPushes
            ) {
                val pushes = it.values.sum()
                //println("new soluce: $pushes")

                if (pushes < minPushes) {
                    minPushes = pushes
                }
                //println(it)
            }

            println("pushes: $minPushes - total $score")
            score += minPushes
        }
        return score
    }

    val testInput = readInput("10", 2025, testData = true)
    val input = readInput("10", 2025)

    //part1(testInput).println()
    part2(testInput).println()
    part2(input).println() //18240 + lest

    //check(part1(testInput) == 0)
    //check(part2(testInput) == 33)
    //check(part1(input) == 0)
    //check(part2(input) == 0)
}
