package year2026.day5

import utils.getDataScannerWithYear

fun main() {
    val isDemo = false
    val step1 = false

    val input = getDataScannerWithYear(5, 2026, if (isDemo) arrayOf("demo") else emptyArray()).nextLine()
    val commands = input.split(" ").map { MicrowaveCommand.fromRawString(it) }

    val reachedValues = hashSetOf<Int>(0)
    val valuesQueue = ArrayDeque<MicrowaveValue>()
    valuesQueue.add(MicrowaveValue(0, 0))

    while (valuesQueue.isNotEmpty()) {

        val item = valuesQueue.removeFirst()

        commands.forEach {
            val nextValue = it.execute(item.value)

            val isValueAdmitted = when(step1){
                true -> item.steps < 2
                false -> nextValue < 10_000
            }

            if (isValueAdmitted && !reachedValues.contains(nextValue)) {
                reachedValues.add(nextValue)
                valuesQueue.add(MicrowaveValue(item.steps + 1, nextValue))
            }
        }
    }

    val result = reachedValues.sumOf { it }
    println(result)
}


data class MicrowaveValue(val steps: Int, val value: Int)