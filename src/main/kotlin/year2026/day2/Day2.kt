package year2026.day2

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val rearranged = true
    val lines = getDataLinesWithYear(2, 2026, if (isDemo) arrayOf("demo") else emptyArray())
    val matrix =


    lines.forEach {
        robotDistance(it, rearranged)
    }

}

private fun robotDistance(input: String, rearranged: Boolean): Int {
    return when (rearranged) {
        false -> robotDistance(input)
        true -> robotDistance(rearrangedInput(input))
    }
}

private fun rearrangedInput(input: String): String {
    return String(input.toList().sortedBy {
        if (it == 'r') {
            -1000
        } else {
            positions[it]!! * -1
        }
    }.toCharArray())
}

private fun robotDistance(input: String): Int {
    var totalDistance = 0


    var start = 'r'
    var nextIndex = 0
    var end: Char

    while (nextIndex < input.length) {
        end = input[nextIndex]

        totalDistance += calculateDistance(start, end)

        start = end
        nextIndex++

    }

    println("$input: $totalDistance")

    return totalDistance
}

const val sequence = "roygbv"
val positions: Map<Char, Int> = sequence.toList()
    .mapIndexed { index, ch -> Pair(ch, index) }
    .toMap()

private fun calculateDistance(start: Char, end: Char): Int {
    if (start == end) {
        return sequence.length
    }
    return (positions[end]!! - positions[start]!! + sequence.length) % sequence.length
}