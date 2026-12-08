package year2026.day08

import println
import readInput
import kotlin.math.sqrt

private data class PasswordData(val seed: String, val start: Long, val length: Int)

fun main() {
    fun parseInput(input: List<String>): PasswordData =
        PasswordData(
            seed = input[0].substringAfter("Seed: "),
            start = input[1].substringAfter("Password start: ").toLong(),
            length = input[2].substringAfter("Password length: ").toInt()
        )

    fun part1(input: List<String>): String {
        val data = parseInput(input)

        var string = data.seed
        var index = 1
        while (string.length < data.start + data.length) {
            string += string.substring(index-1, 2*index-1).reversed()
            index++
        }

        return string.substring(data.start.toInt() - 1, data.start.toInt() - 1 + data.length)
    }

    fun part2(input: List<String>): String {
        val data = parseInput(input).let {
            it.copy(start = it.start + 100_000_000_000_000)
        }

        var string = data.seed
        var index = 1
        val maxIndex = sqrt(2*(data.start.toDouble() - data.seed.length)).toLong()

        val fromStepA = 1 + data.start - (data.seed.length + maxIndex * (maxIndex + 1)/2)
        val fromStepB = data.length - fromStepA

        while (string.length < 2 * maxIndex + 2) {
            string += string.substring(index-1, 2*index-1).reversed()
            index++
        }

        if (fromStepB > 0) {
            val partA = string.substring(maxIndex.toInt() - 1, maxIndex.toInt() - 1 + fromStepA.toInt()).reversed()
            val partB = string.substring(2*(maxIndex.toInt() + 1) - 1 - fromStepB.toInt(), 2*(maxIndex.toInt() + 1) - 1).reversed()
            return partA + partB
        } else {
            return string.substring(
                2*(maxIndex.toInt() + 1) + 1 - fromStepA.toInt() - data.length,
                2*(maxIndex.toInt() + 1) + 1 - fromStepA.toInt()
            ).reversed()
        }
    }

    val testInput = readInput("08", 2026, testData = true)
    val input = readInput("08", 2026)

    //part1(testInput).println()
    part2(input).println()

    check(part1(testInput) == "dceacbed")
    check(part2(testInput) == "edebcaac")
    check(part1(input) == "pbbkcsppkvwspbtv")
    check(part2(input) == "kpsctvwsckbtvwps")
}
