package year2026.day4

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val part1 = false

    val codes = getDataLinesWithYear(4, 2026, if (isDemo) arrayOf("demo") else emptyArray())

    val result = when (part1) {
        true -> codes.sumOf { findMin(it) }
        false -> findMin( codes.fold("") { acc, s -> acc + s })
    }

    println(result)
}

fun findMin(input: String): Int {

    var patternSize = 1

    while (!patternExists(input, patternSize))
        patternSize++

    println("$input: $patternSize")
    return patternSize
}

fun patternExists(input: String, patternSize: Int): Boolean {

    val pattern = Array(patternSize) { ' ' }
    var chunkOffset = 0

    while (chunkOffset < input.length) {

        for (i in 0 until patternSize) {
            val symbolOffset = chunkOffset + i

            if (symbolOffset < input.length) {
                val symbol = input[symbolOffset]

                if (symbol != '?') {
                    if (pattern[i] == ' ') {
                        pattern[i] = symbol
                    } else if (pattern[i] != symbol) {
                        // Incompatible constraints
                        return false
                    }
                }
            }

        }

        chunkOffset += patternSize
    }

    return true
}