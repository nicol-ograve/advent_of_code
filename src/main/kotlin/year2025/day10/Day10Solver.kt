package year2025.day10

import kotlin.math.pow


class Machine(
    val requiredState: Array<Boolean>, val buttons: Array<Array<Int>>, val joltage: Array<Int>
) {

    fun applyLightsButton(state: Array<Boolean>, buttons: Array<Int>): Array<Boolean> {
        val newState = state.copyOf()
        buttons.forEach {
            newState[it] = !state[it]
        }
        return newState
    }

    fun applyJoltagesButton(state: Array<Int>, buttons: Array<Int>): Array<Int> {
        val newState = state.copyOf()
        buttons.forEach {
            newState[it] = state[it] + 1
            if (joltage[it] < newState[it]) {
                return emptyArray()
            }
        }
        return newState
    }

    fun minButtonPressCountForLights(): Int {
        val queue = mutableListOf(LightsStep(0, Array(requiredState.size) { false }, 0))
        val minSteps = hashMapOf(Pair(0, 0))

        while (queue.isNotEmpty()) {
            val step = queue.removeFirst()
            val state = step.state
            val steps = step.steps

            val newSteps = steps + 1
            buttons.forEach {
                val newState = applyLightsButton(state, it)
                val newIntValue = Converter.parseLightsState(newState)

                val currentSteps = minSteps[newIntValue]
                if (currentSteps == null || currentSteps > newSteps) {
                    minSteps[newIntValue] = newSteps
                    queue.add(LightsStep(newIntValue, newState, newSteps))
                }
            }
        }
        return minSteps[Converter.parseLightsState(requiredState)]!!
    }

    fun minButtonPressCountForJoltages(): Int {

        val sortedButtons = buttons.sortedBy { it.size }.reversed()

        return minPressionsForJ(joltage, sortedButtons)
    }

    fun minPressionsForJ(goals: Array<Int>, btns: List<Array<Int>>): Int {
        if (goals.all { it == 0 }) {
            return 0
        }
        if (btns.isEmpty()) {
            return -1
        }
        val longestButton = btns.first()
        val maxPressions = goals.filterIndexed { index, i -> longestButton.contains(index) }.min()

        if (maxPressions == 0) {
            return minPressionsForJ(goals, btns.takeLast(btns.size - 1))
        }

        var pressions = maxPressions
        var result = 0
        do {
            val updatedGoals = goals.copyOf()
            longestButton.forEach { updatedGoals[it] -= pressions }

            result = minPressionsForJ(updatedGoals, btns.takeLast(btns.size - 1))
            if (result < 0) {
                pressions--
            }
            if (pressions <= 0) {
                return minPressionsForJ(goals, btns.takeLast(btns.size - 1))
            }
        } while (result < 0)


        return result + pressions
    }


    companion object {
        fun fromString(line: String): Machine {
            val parts = line.split(Regex("[\\[\\]{}]")).map { it.trim() }.filter { it.isNotEmpty() }

            return Machine(
                parts[0].map { it == '#' }.toTypedArray(), parts[1].split(" ").map {
                    it.replace("(", "").replace(")", "").split(",").map { buttonIndex -> buttonIndex.toInt() }
                        .toTypedArray()
                }.toTypedArray(), parts[2].split(",").map { it.toInt() }.toTypedArray()
            )
        }
    }
}


private class Converter {
    companion object {
        private val powersOf2 = Array(10) {
            2.0.pow(it).toInt()
        }

        private val powersOf10 = Array(10) {
            10.0.pow(it).toLong()
        }

        fun parseLightsState(array: Array<Boolean>): Int {
            return array.foldIndexed(0) { index, sum, active ->
                sum + if (active) powersOf2[index] else 0
            }
        }

        fun parseJoltageState(array: Array<Int>): String {

            return array.foldIndexed("") { index, sum, value ->
//                sum + value * powersOf10[index]
                sum + value.toString()
            }
        }
    }
}

class LightsStep(val intValue: Int, val state: Array<Boolean>, val steps: Int) {}
class JoltageStep(val longValue: String, val state: Array<Int>, val steps: Int) {}
