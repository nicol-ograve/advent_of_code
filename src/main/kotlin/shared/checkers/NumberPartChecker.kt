package shared.checkers

import shared.checkers.StringCharCheckResult.*

class NumberPartChecker(private val termination: Char) : StringPartChecker<Int> {
    private var currentValue = ""

    override fun checkNextChar(char: Char): StringCharCheckResult<Int> {

        if (char == termination && currentValue.isNotEmpty()) {
            return PartCompleted(currentValue.toInt())
        }

        if (char.isDigit()) {
            currentValue += char
            return CharValid
        }

        return Failed

    }

    override fun reset() {
        currentValue = ""
    }
}