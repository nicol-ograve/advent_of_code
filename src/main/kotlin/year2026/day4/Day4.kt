package year2026.day4

import utils.getDataLinesWithYear

fun main() {
    val isDemo = true

    val result = getDataLinesWithYear(4, 2026, if (isDemo) arrayOf("demo") else emptyArray())
        .sumOf { findMin(it) }

    assert(findMin("rgbrgbrgbr") == 1)
    assert(findMin("?rv") == 0)

    println(result)
}

fun findMin(input: String): Int {
    return 0
}