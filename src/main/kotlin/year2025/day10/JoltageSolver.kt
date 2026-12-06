import year2025.day10.Machine
import java.lang.RuntimeException
import kotlin.collections.minOf


class JoltageSolver(private val buttons: Array<Button>, private val joltages: Array<Joltage>) {

    var completed = 0

    fun solve(): Int {
        val sortedButtons =
            buttons.sortedBy { it.joltages.size * 10000 + it.joltages.minOf { j -> j.value } }.reversed()

        return minPressionsForJ(sortedButtons, 0)
    }

    fun minPressionsForJ(btns: List<Button>, btnIndex: Int): Int {
//        if (Button.completed == joltages.size) {
//            return 0
//        }
        if (joltages.all { it.value == 0 }) {
            return 0
        }
        if (btnIndex >= btns.size) {
            return -1
        }


        val pressedButtons = mutableListOf<Pair<Button, Int>>()
        fun undoAll() {
            while (pressedButtons.isNotEmpty()) {
                val pair = pressedButtons.removeFirst()
                pair.first.undo(pair.second)
            }
        }

        var jPressions = 0

        val longestButton = btns[btnIndex]

        // Press buttons that are the only ones linked to a specific joltage
        joltages.forEach { j ->
            if (j.hasPressableButton()) {
                val pressable = j.buttons.filter { b -> !b.pressed }
                if (pressable.size != 1) {
                    throw RuntimeException("Ma che cazzo")
                }
                val b = pressable.first()
                b.updateMaxPressions()
                if (b.maxPressions < j.value) {
                    undoAll()
                    return -1
                } else if (b.maxPressions > j.value) {
                    throw RuntimeException("E come mai?")
                } else {
//                    if (b != longestButton) {
//                        jPressions += j.value
//                        b.press(j.value)
//                        pressedButtons.add(Pair(b, j.value))
//                    }
                }
            }
        }

        if (Button.completed == joltages.size) {
            undoAll()
            return 0
        }
        if (buttons.all { it.pressed }) {
            undoAll()
            return -1
        }



        longestButton.updateMaxPressions()
        val maxPressions = longestButton.maxPressions

        if (longestButton.pressed || maxPressions == 0) {
            undoAll()
            return minPressionsForJ(btns, btnIndex + 1) + jPressions
        }

        var pressions = maxPressions
        var result = 0
        do {

            var error = false

            longestButton.press(pressions)
            pressedButtons.add(Pair(longestButton, pressions))

//            btns.forEach { it.updateMaxPressions() }
//            if (joltages.any { it.isInvalid() }) {
//                 error = true
//            }

            if (!error) {
                result = minPressionsForJ(btns, btnIndex + 1)
                if (result < 0) {
                    error = true
                }
            }


            undoAll()
            if (result < 0) {
                pressions--
            }
            if (pressions <= 0) {
                longestButton.press(0)
                return minPressionsForJ(btns, btnIndex + 1) + jPressions
            }
        } while (error)


        return result + pressions + jPressions
    }

    fun reducePressionsBy(b: Button): Int {
        var bestDiff = 100000

        val other = joltages.filter { !b.joltages.contains(it) }
        for (o in other) {
            for (j in b.joltages) {
                val diff = j.value - o.value
                if (diff > 0 && diff < bestDiff) {
                    bestDiff = diff
                }
            }
        }

        return if (bestDiff == 100000) -1 else bestDiff * -1
    }


    class Button(val index: Int, var joltages: Array<Joltage>) {
        var maxPressions = 0
        var pressed = false

        fun press(times: Int) {
            joltages.forEach {
                it.value -= times
                if (it.value == 0 && times > 0) {
                    completed++
                }
                it.pressedButtons++
            }
            pressed = true
        }

        fun undo(times: Int) {
            joltages.forEach {
                if (it.value == 0) {
                    completed--
                }
                it.value += times
                it.pressedButtons--
            }
            pressed = false
        }

        fun updateMaxPressions() {
            maxPressions = joltages.minOf { it.value }

        }

        companion object {
            var completed = 0
        }

        override fun toString(): String {
            return joltages.map {
                it.index
            }.toString()
        }
    }

    class Joltage(val index: Int, var value: Int, var buttons: Array<Button>) {
        var pressedButtons = 0
        fun isInvalid(): Boolean {
            return buttons.sumOf { it.maxPressions } < value
        }

        fun hasPressableButton(): Boolean {
            return value > 0 && pressedButtons == buttons.size - 1
        }
    }


    companion object {
        fun create(machine: Machine): JoltageSolver {
            val buttons = machine.buttons.mapIndexed { i, _ -> Button(i, emptyArray()) }.toTypedArray()
            val joltages = machine.joltage.mapIndexed { i, it -> Joltage(i, it, emptyArray()) }.toTypedArray()

            buttons.forEachIndexed { i, button ->
                button.joltages = machine.buttons[i].map { j -> joltages[j] }.toTypedArray()
                button.updateMaxPressions()
            }
            joltages.forEachIndexed { _, joltage ->
                joltage.buttons = buttons.filter { b -> b.joltages.contains(joltage) }.toTypedArray()
            }

            return JoltageSolver(buttons, joltages)
        }
    }
}
