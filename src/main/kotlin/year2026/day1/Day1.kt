package year2026.day1

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val lookingForMostCommon = false

    val cratesCounter = HashMap<Int, Int>()
    getDataLinesWithYear(1, 2026, if (isDemo) arrayOf("demo") else emptyArray())
        .forEach {
            val id = it.toInt()
            cratesCounter[id] = cratesCounter[id]?.let { count -> count + 1 } ?: 1
        }

    val result = cratesCounter.map {
        CrateOccurrence(it.key, it.value)
    }.sortedBy { it.count * (if (lookingForMostCommon) -1 else 1) }
        .take(3)
        .map { it.id }
        .fold(1) { acc, i -> acc * i }

    println(result)
}


data class CrateOccurrence(val id: Int, val count: Int)