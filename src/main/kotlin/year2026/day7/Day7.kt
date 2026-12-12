 package year2026.day7

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val lines = getDataLinesWithYear(7, 2026, if (isDemo) arrayOf("demo") else emptyArray())
    val locations = lines.map { ShovelLocation.parse(it) }
    
    val result = ShovelTracker().findShovel(locations)
    
    println(result)
}