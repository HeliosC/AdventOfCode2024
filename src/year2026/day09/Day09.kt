package year2026.day09

import println
import readInput

fun main() {
    fun parseInput(input: List<String>): MutableList<MutableList<Char>> =
        input.map { it.toCharArray().toMutableList() }.toMutableList()

    val tracePrintTime = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    fun calculateTime(board: List<List<Char>>, added: Map<Pair<Int, Int>, Char>): Long {
        var time = 0L
        board.forEachIndexed { y, line ->
            line.forEachIndexed { x, trace ->
                tracePrintTime[added[x to y] ?: trace]?.let {
                    time += (1 + y + x * 1000) * it
                }
            }
        }

        return time
    }

    fun updateTile(board: List<List<Char>>, x: Int, y: Int): Char? {
        if (board[y][x] != '.') return null

        val top = if (y>0) board[y-1][x] else null
        val bot = if (y<board.lastIndex) board[y+1][x] else null
        val left = if (x>0) board[y][x-1] else null
        val right = if (x<board[0].lastIndex) board[y][x+1] else null

        val canTop = if (top == '7' || top == 'F' || top == '|') true else if (top == '.') null else false
        val canBot = if (bot == 'L' || bot == 'J' || bot == '|') true else if (bot == '.') null else false
        val canLeft = if (left == 'L' || left == 'F' || left == '-') true else if (left == '.') null else false
        val canRight = if (right == '7' || right == 'J'|| right == '-') true else if (right == '.') null else false

        val sides = listOf(canTop, canBot, canLeft, canRight)
        val nFixed = sides.count { it == true }
        val nFree = sides.count { it == null }

        if (false && x == 0 && y == 0) {
            println("********************")
            println(x to y)
            println(listOf(top, bot, left, right))
            println(sides)
            println(nFixed)
            println(nFree)
        }

        return if (nFixed == 2) {
             when {
                canTop == true && canBot == true -> '|'
                canLeft == true && canRight == true -> '-'
                canTop == true && canLeft == true -> 'J'
                canTop == true && canRight == true -> 'L'
                canBot == true && canLeft == true -> '7'
                canBot == true && canRight == true -> 'F'
                else -> throw Exception("WTF")
            }
        } else {
            if (nFixed + nFree == 2) {
                when {
                    canTop != false && canBot != false -> '|'
                    canLeft != false && canRight != false -> '-'
                    canTop != false && canLeft != false -> 'J'
                    canTop != false && canRight != false -> 'L'
                    canBot != false && canLeft != false -> '7'
                    canBot != false && canRight != false -> 'F'
                    else -> throw Exception("WTF")
                }
            } else {
                null
            }
        }.also {
            //println("-> $it")
        }
    }

    fun getPossibleTiles(board: List<List<Char>>, added: Map<Pair<Int, Int>, Char>, prevX: Int, prevY: Int, x: Int, y: Int): List<Char> {
        if (board[y][x] != '.') return listOf(board[y][x])

        val top = if (y>0) added[x to y-1] ?: board[y-1][x] else null
        val bot = if (y<board.lastIndex) added[x to y+1] ?: board[y+1][x] else null
        val left = if (x>0) added[x-1 to y] ?: board[y][x-1] else null
        val right = if (x<board[0].lastIndex) added[x+1 to y] ?: board[y][x+1] else null

        val canTop = if (top == '7' || top == 'F' || top == '|') true else if (top == '.') null else false
        val canBot = if (bot == 'L' || bot == 'J' || bot == '|') true else if (bot == '.') null else false
        val canLeft = if (left == 'L' || left == 'F' || left == '-') true else if (left == '.') null else false
        val canRight = if (right == '7' || right == 'J'|| right == '-') true else if (right == '.') null else false

        val chars = mutableListOf<Char>()
        /*if(canTop != false && canBot != false) { chars.add('|') }
        if(canLeft != false && canRight != false) { chars.add('-') }
        if(canTop != false && canLeft != false) { chars.add('J') }
        if(canTop != false && canRight != false) { chars.add('L') }
        if(canBot != false && canLeft != false) { chars.add('7') }
        if(canBot != false && canRight != false) { chars.add('F') }*/


        when {
            prevX < x -> {
                if (canRight != false) chars.add('-')
                if (canTop != false) chars.add('J')
                if (canBot != false) chars.add('7')
            }
            prevX > x -> {
                if (canLeft != false) chars.add('-')
                if (canTop != false) chars.add('L')
                if (canBot != false) chars.add('F')
            }
            prevY < y -> {
                if (canRight != false) chars.add('L')
                if (canLeft != false) chars.add('J')
                if (canBot != false) chars.add('|')
            }
            prevY > y -> {
                if (canRight != false) chars.add('F')
                if (canTop != false) chars.add('|')
                if (canLeft != false) chars.add('7')
            }
        }

        return chars.also {
            //println("chars $x $y $prevX $prevY $it $canTop, $canBot, $canLeft, $canRight")
        }
    }

    fun nextTile(prevX: Int, prevY: Int, x: Int, y: Int, tile: Char): Pair<Int, Int> {
        return when (tile) {
            '-' -> if (prevX < x) x+1 to y else x-1 to y
            '|' -> if (prevY < y) x to y+1 else x to y-1
            'F' -> if (prevX == x) x+1 to y else x to y+1
            '7' -> if (prevX == x) x-1 to y else x to y+1
            'J' -> if (prevX == x) x-1 to y else x to y-1
            'L' -> if (prevX == x) x+1 to y else x to y-1
            else -> throw Exception("WTF $tile")
        }.also {
            //println("next $it")
        }
    }

    fun checkNextTile(prevX: Int, prevY: Int, x: Int, y: Int, tile: Char): Boolean {
        return tile == '.' ||
            (prevX<x && (tile == '-' || tile == '7' || tile == 'J')) ||
            (prevX>x && (tile == '-' || tile == 'F' || tile == 'L')) ||
            (prevY<y && (tile == '|' || tile == 'L' || tile == 'J')) ||
            (prevY>y && (tile == '|' || tile == '7' || tile == 'F'))
    }

    fun checkSolution(board: List<List<Char>>, added: Map<Pair<Int, Int>, Char>): Boolean {
        var i = 1
        var x = 0
        var y = 0
        var nextX = 0
        var nextY = 1

        while (nextX != 0 || nextY != 0) {
            val (nx, ny) = nextTile(x, y, nextX, nextY, added[nextX to nextY] ?: board[nextY][nextX])
            x = nextX
            y = nextY
            nextX = nx
            nextY = ny

            i++
        }

        return (i == board.size*board.first().size - board.sumOf { it.count { it == '#' } }).also {
            println("S O L U T I O N S $i")
            //board.display(added)
        }

    }

    fun createPath(board: List<List<Char>>, added: Map<Pair<Int, Int>, Char>, prevX: Int, prevY: Int, x: Int, y: Int): Map<Pair<Int, Int>, Char>? {
        //println(added)
        if (prevX == 0 && prevY == 0) {
            return if (checkSolution(board, added)) { //board.sumOf { it.count { it == '.'} } == added.count()) {
                added
            } else {
                null
            }
        }
        //if (x+y > 2) return

        var x = x
        var y = y

        var (nextX, nextY) = nextTile(prevX, prevY, x, y, added[x to y] ?: board[y][x])
        var tile = added[nextX to nextY] ?: board[nextY][nextX]
        if(!checkNextTile(x, y, nextX, nextY, tile)) {
            //println("NON $prevX $prevY $x $y $tile")
            //board.display(added)
            return null
        }

        //println("   $nextX $nextY $tile")

        while (tile != '.') {
            //println("$nextX $nextY")
            //board.display(added)
            //println("$added")
            if (nextX == 0 && nextY == 0) {
                return if (checkSolution(board, added)) {//board.sumOf { it.count { it == '.'} } == added.count()) {
                    added
                } else {
                    //println(added)
                    null
                }
            }

            nextTile(x, y, nextX, nextY, added[nextX to nextY] ?: board[nextY][nextX]).also { (nx, ny) ->
                x = nextX
                y = nextY
                nextX = nx
                nextY = ny
            }

            tile = added[nextX to nextY] ?: board[nextY][nextX]
            if(!checkNextTile(x, y, nextX, nextY, tile)) {
                //println("NON $prevX $prevY $x $y $tile")
                //board.display(added)
                return null
            }


            //println("% $nextX $nextY $tile")
        }


        getPossibleTiles(board, added, x, y, nextX, nextY).forEach { tile ->
            val newAdded = added.toMutableMap().also { it[nextX to nextY] = tile }
            createPath(board, newAdded, x, y, nextX, nextY)?.also {
                return it
            }
        }

        return null
    }

    fun part1(input: List<String>): Long {
        val board = parseInput(input)

        var tiles = 0
        var newTiles = board.sumOf { it.count { it == '.' } }
        //println(tiles)
        //board.display()

        while (tiles != newTiles) {
            for (y in board.indices) {
                for (x in board.first().indices) {
                    updateTile(board, x, y)?.let {
                        board[y][x] = it
                    }
                }
            }

            tiles = newTiles
            newTiles = board.sumOf { it.count { it == '.' } }

            //println(tiles)
            //board.display()

        }

        //board.sumOf { it.count { it == '.' } }.println()
        return calculateTime(board, mapOf())
    }

    fun part2(input: List<String>): Long {
        val board = parseInput(input)

        var tiles = 0
        var newTiles = board.sumOf { it.count { it == '.' } }

        while (tiles != newTiles) {
            for (y in board.indices) {
                for (x in board.first().indices) {
                    updateTile(board, x, y)?.let {
                        board[y][x] = it
                    }
                }
            }

            tiles = newTiles
            newTiles = board.sumOf { it.count { it == '.' } }
        }

        board.sumOf { it.count { it == '.' } }.println()
        board.sumOf { it.count { it == '#' } }.println()
        //board.display()

        val added = createPath(board, mapOf(), 0, 1, 0, 0)

        //board.display()
        //board.display(added!!)
        //println(added)

        checkSolution(board, added!!).println()

        return calculateTime(board, added)
    }

    val testInput = readInput("09", 2026, testData = true)
    val input = readInput("09", 2026)

    val testInput2 = listOf("F-7", "|#|", "L-J")

    //part1(testInput2).println()
    part2(input).println()

    check(part1(testInput2) == 50104L)
    check(part1(testInput) == 1853455L)
    check(part1(input) == 8117765593)

    check(part2(testInput) == 2663193L)
    //check(part2(input) == 0)
}

fun List<List<Char>>.display() {
    println("@@@@@@@@@@@@@@@@@@@@@@")
    this.forEach {
        println(it.joinToString(""))
    }
}

fun List<List<Char>>.display(added: Map<Pair<Int, Int>, Char>) {
    println("@@@@@@@@@@@@@@@@@@@@@@")
    this.forEachIndexed { y, it ->
        println(it.mapIndexed { x, it -> added[x to y] ?: it }.joinToString(""))
    }
}