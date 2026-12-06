package year2026.day3

import shared.Matrix
import shared.Point
import shared.get
import shared.inRange
import utils.getDataLinesWithYear

fun main() {
    val isDemo = false

    val trees = mutableListOf<Point>()

    val lines = getDataLinesWithYear(3, 2026, if (isDemo) arrayOf("demo") else emptyArray())
    val matrix = Array(lines.count()) { r ->
        Array(lines[0].count()) { c ->
            val containsTree = lines[r][c] == '#'
            if (containsTree) trees.add(Point(c, r))
            containsTree
        }
    }

    val result = Solver(matrix, trees).solve()
    println(result)
}

private class Solver(val matrix: Matrix<Boolean>, val trees: List<Point>) {

    fun solve(): Int {
        return trees.sumOf { countSquares(it) }
    }

    fun countSquares(tree: Point): Int {
        var squaresCount = 0

        val steps = matrix.size -1

        for (step in 1..steps) {
            for (rDelta in 0 until step) {

                val points = getPoints(tree, step, rDelta)

                if (allHasTree(points)) {
                    squaresCount++
                    println("$tree -> " + points.map { it } + " - (steps = $step, rd = $rDelta)")
                }
            }
        }

        return squaresCount
    }

    fun getPoints(tree: Point, step: Int, rDelta: Int): List<Point> {
        return listOf(
            Point(tree.x + step - rDelta, tree.y + rDelta),
            Point(tree.x + step - 2 * rDelta, tree.y + step),
            Point(tree.x - rDelta, tree.y + step - rDelta),
        )
    }

    fun allHasTree(points: List<Point>): Boolean {
        return points.all { matrix.inRange(it) && matrix.get(it) }
    }

}