 package year2026.day6

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val lines = getDataLinesWithYear(6, 2026, if (isDemo) arrayOf("demo") else emptyArray())

    val grid = readGrid(lines)
    
    val result = grid.solve()
    
    println(result)
}