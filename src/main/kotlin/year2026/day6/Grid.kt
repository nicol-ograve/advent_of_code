package year2026.day6

import shared.Point
import kotlin.math.abs

class Grid(private val nodes: Set<Int>, val links: Map<Int, List<Int>>) {

    val corners = nodes.filter { links[it]!!.size == 2 }

    val sides = mutableListOf<List<Int>>()


    init {

        val sideNodesChecked = hashSetOf<Int>()
        corners.forEach {

            val startPoints = links[it]!!.filter { n -> !sideNodesChecked.contains(n) }


            startPoints.forEach { start ->

                var next: Int? = start
                val side = mutableListOf<Int>(start)
                sideNodesChecked.add(start)

                while (next != null) {

                    val neighbors = links[next]?.filter { node -> isSideNode(node) && !sideNodesChecked.contains(node) }
                    if (neighbors?.size == 1) {
                        next = neighbors[0]
                        side.add(next)
                        sideNodesChecked.add(next)
                    } else {
                        next = null
                    }
                }

                sides.add(side)
            }

        }
    }


    private fun isSideNode(node: Int): Boolean {
        return links[node]!!.size == 3
    }



    fun solve(): Int {

        val distances = corners.map {
            calculateAllDistancesFrom(it)
        }
        val center = nodes.filter { n ->
            distances[0][n] == distances[1][n] && distances[0][n] == distances[2][n] && distances[0][n] == distances[3][n]
        }

        part2()

        return center[0]
    }

    fun part2(){

        val sidesMinDistances1 = sides.map {
            it.minOf { sideNode ->
                val map = calculateAllDistancesFrom(sideNode)
                map[1]!!
            }
        }
        val sidesMinDistances3 = sides.map {
            it.minOf { sideNode ->
                calculateAllDistancesFrom(sideNode)[3]!!
            }
        }
        val sidesMinDistances2006 = sides.map {
            it.minOf { sideNode ->
                calculateAllDistancesFrom(sideNode)[2026]!!
            }
        }

        // 5 = 35 - 30, 9 = 56 - 47. Differences between point 3 and point 1 coordinates
        val topSideIndex = (0 until sides.size).first { sidesMinDistances3[it] - sidesMinDistances1[it] == 5 }
        val leftSideIndex = (0 until sides.size).first { sidesMinDistances3[it] - sidesMinDistances1[it] == 9 }

        val resultX = 56 - sidesMinDistances3[leftSideIndex] + sidesMinDistances2006[leftSideIndex]
        val resultY = 35 - sidesMinDistances3[topSideIndex] + sidesMinDistances2006[topSideIndex]
        println("($resultX, $resultY)")
    }

    fun calculateAllDistancesFrom(node: Int): Map<Int, Int> {

        val queue = ArrayDeque<DistanceNode>()
        queue.add(DistanceNode(node, 0))

        val distances = mutableMapOf<Int, Int>()
        distances[node] = 0

        while (queue.isNotEmpty()) {
            val item = queue.removeFirst()

            val neighbors = links[item.node]!!
            neighbors.forEach {
                if (distances[it] == null) {
                    val distance = item.distance + 1
                    distances[it] = distance
                    queue.addLast(DistanceNode(it, distance))
                }
            }
        }

        return distances
    }
}


data class DistanceNode(val node: Int, val distance: Int)


fun readGrid(lines: List<String>): Grid {

    val links = mutableMapOf<Int, MutableList<Int>>()
    val nodes = mutableSetOf<Int>()

    val addLink = { a: Int, b: Int ->
        if (links.containsKey(a)) links[a]!!.add(b) else links[a] = mutableListOf(b)
        if (links.containsKey(b)) links[b]!!.add(a) else links[b] = mutableListOf(a)
    }

    lines.forEach {
        val parts = it.split("-")
        val item = parts[0].toInt()
        nodes.add(item)
        parts[1].split(",").forEach { n ->
            val neighbor = n.toInt()
            nodes.add(neighbor)
            addLink(item, neighbor)
        }
    }

    return Grid(nodes, links)
}