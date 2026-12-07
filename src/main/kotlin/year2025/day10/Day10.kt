package year2025.day10

import utils.getDataLinesWithYear
import java.util.Date

fun main() {
    val isDemo = true
    val machines =
        getDataLinesWithYear(10, 2025, if (isDemo) arrayOf("demo") else emptyArray()).map(Machine::fromString)
//            .take(1)

    var time = Date().time

    var index = 0

    val result = machines.sumOf {
        val solver = JoltageSolver.create(it)
        val minimum = solver.solve()
        val newTime = Date().time
        println()
        println("#$index - (${newTime - time})")
        time = newTime
        println(minimum)
        index++
        minimum
    }

    println()
    println()
    println()
    println(result)
}

//16322
//82
//
//15
//69
//
//3
//86