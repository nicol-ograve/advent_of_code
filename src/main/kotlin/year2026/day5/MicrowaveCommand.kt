package year2026.day5

sealed class MicrowaveCommand {
    abstract fun execute(currentValue: Int): Int

    class Append(val operator: Int) : MicrowaveCommand() {
        override fun execute(currentValue: Int): Int {
            return currentValue * 10 + operator
        }
    }

    class Multiply(val operator: Int) : MicrowaveCommand() {
        override fun execute(currentValue: Int): Int {
            return currentValue * operator
        }
    }

    open class Divide(val operator: Int) : MicrowaveCommand() {
        override fun execute(currentValue: Int): Int {
            return currentValue / operator
        }
    }

    class Replace(val replaced: Char, val newValue: Char) : MicrowaveCommand() {
        override fun execute(currentValue: Int): Int {
            return currentValue.toString().replace(replaced, newValue).toInt()
        }
    }

    class ToOctal() : MicrowaveCommand() {
        override fun execute(currentValue: Int): Int {
            return currentValue.toString(8).toInt()
        }
    }

    class Blankspace() : Divide(10)

    companion object {
        fun fromRawString(cmd: String): MicrowaveCommand {
            val normalizedCmd = cmd.replace("[", "").replace("]", "")
            return when {

                normalizedCmd == "bksp" -> Blankspace()

                normalizedCmd == "oct" -> ToOctal()

                normalizedCmd.startsWith("*") -> {
                    Multiply(normalizedCmd.replace("*", "").toInt())
                }

                normalizedCmd.startsWith("/") -> {
                    Divide(normalizedCmd.replace("/", "").toInt())
                }

                normalizedCmd.contains("->") -> {
                    normalizedCmd.split("->").let { Replace(it[0][0], it[1][0]) }
                }

                else -> Append(normalizedCmd.toInt())
            }
        }
    }

}

