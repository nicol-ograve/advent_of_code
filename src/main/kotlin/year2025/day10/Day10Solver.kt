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

        val initialSortedButtons = buttons.sortedBy { it.size }.reversed().toMutableList()
        var sortedButtons = mutableListOf<Array<Int>>()
        var costs = joltage.toList().toTypedArray()
        var totalPressions = 0

        var firstButtonMaxPressions = initialSortedButtons.first().minOf { costs[it] }

        var attempts = -1
        do {
            if (sortedButtons.isEmpty()) {
                attempts++

                if (attempts == firstButtonMaxPressions) {
                    initialSortedButtons.removeFirst()
                    firstButtonMaxPressions = initialSortedButtons.first().minOf { costs[it] }
                    attempts = 0
                }

                sortedButtons = initialSortedButtons.toMutableList()
                costs = joltage.toList().toTypedArray()
                totalPressions = 0
            }

            val nextButton = sortedButtons.removeFirst()
            val pressions = nextButton.minOf { costs[it] }
            totalPressions += pressions

            nextButton.forEach { costs[it] -= pressions }

        } while (costs.any { it > 0 })

        return totalPressions
    }

    fun attempt2(): Int {

        val joltages = joltage.mapIndexed { index, j ->
            Joltage(
                index,
                buttons.mapIndexed { buttonIndex, _ -> buttonIndex }.filter { buttons[it].contains(index) }
                    .sortedBy { buttons[it].size }.reversed().toTypedArray(),
                joltage[index]
            )
        }.sortedBy { it.buttons.size }

        val jMap = joltages.associateBy { it.index }
        val costMap = joltages.associate { Pair(it.index, joltage[it.index]) }.toMutableMap()

        return findJCombinations(joltages, jMap, costMap)

    }

    fun findJCombinations(joltages: List<Joltage>, jMap: Map<Int, Joltage>, costMap: MutableMap<Int, Int>): Int {
        if (joltages.isEmpty()) {
            return 0
        }

        val nextJ = joltages.first()
        val totalPresses = costMap[nextJ.index]!!
        val others = joltages.subList(1, joltages.size)

        val buttonsPress = nextJ.buttons.mapIndexed { index, i ->
            if (index == 0) totalPresses else 0
        }.toTypedArray()

        do {

            var failed = false

            nextJ.buttons.forEachIndexed { pressIndex, buttonIndex ->
                val presses = buttonsPress[pressIndex]
                buttons[buttonIndex].forEach { jIndex ->
                    val newCost = costMap[jIndex]!! - presses
                    costMap[jIndex] = newCost
                    if (newCost < 0) {
                        failed = true
                    }
                }
            }

            if (!failed) {
                val result = findJCombinations(joltages.filter { costMap[it.index]!! > 0 }, jMap, costMap)
                if (result >= 0) {
                    return result + buttonsPress.sum()
                }
            }

            nextJ.buttons.forEachIndexed { pressIndex, buttonIndex ->
                val presses = buttonsPress[pressIndex]
                buttons[buttonIndex].forEach { jIndex ->
                    costMap[jIndex] = costMap[jIndex]!! + presses
                }
            }


            val loop = nextButtonsCombination(buttonsPress)

        } while (loop)

        return -1

    }

    fun nextButtonsCombination(currentCombination: Array<Int>): Boolean {
        currentCombination.forEachIndexed { index, _ ->
            if (index == currentCombination.size - 1) {
                return false
            }
            if (currentCombination[index] > 0) {
                currentCombination[index]--
                currentCombination[index + 1]++
                return true
            }
        }
        return false
    }

    fun firstSolution(): Int {
        val sortedButtons = buttons.sortedBy { it.size * 10000 + it.minOf { j -> joltage[j] } }.reversed()

        return minPressionsForJ(joltage, sortedButtons, 0)
    }

    fun minPressionsForJ(goals: Array<Int>, btns: List<Array<Int>>, btnIndex: Int): Int {
        if (goals.all { it == 0 }) {
            return 0
        }
        if (btnIndex >= btns.size) {
            return -1
        }
        val longestButton = btns[btnIndex]
        val maxPressions = longestButton.minOf { goals[it] }
 
        if (maxPressions == 0) {
            return minPressionsForJ(goals, btns, btnIndex + 1)
        }

        var pressions = maxPressions
        var result = 0
        do {
            longestButton.forEach { goals[it] -= pressions }

            result = minPressionsForJ(goals, btns, btnIndex + 1)
            longestButton.forEach { goals[it] += pressions }
            if (result < 0) {
                pressions--
            }
            if (pressions <= 0) {
                val res = minPressionsForJ(goals, btns, btnIndex + 1)
                longestButton.forEach { goals[it] += pressions }
                return res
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

class Joltage(val index: Int, val buttons: Array<Int>, val totalCost: Int)