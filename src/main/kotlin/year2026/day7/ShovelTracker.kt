package year2026.day7

import shared.Point
import java.util.Scanner

const val shovelId = "SHOVEL"

class ShovelTracker {

    val map = hashMapOf<String, Point>()

    fun findShovel(locations: List<ShovelLocation>): Point {

        locations.filter { it is ShovelLocationCoordinates }.forEach {
            map[it.id] = it.getPosition(map)!!
        }

        val locationsToFind = mutableListOf<ShovelLocation>()
        locationsToFind.addAll(locations.filter { it !is ShovelLocationCoordinates })

        while (map[shovelId] == null && locationsToFind.isNotEmpty()) {
            val newlyFoundLocations = mutableListOf<ShovelLocation>()

            locationsToFind.forEach {
                it.getPosition(map)?.let { point ->
                    map[it.id] = point
                    newlyFoundLocations.add(it)
                }

            }

            locationsToFind.removeAll(newlyFoundLocations)

        }

        return map[shovelId]!!
    }
}


sealed class ShovelLocation(val id: String) {
    abstract fun getPosition(map: Map<String, Point>): Point?

    companion object {
        fun parse(instruction: String): ShovelLocation {
            val scanner = Scanner(instruction)

            val id = scanner.next()
            scanner.next() // Always = "is"
            return when (val third = scanner.next()) {
                "at" -> ShovelLocationCoordinates(id, Point.fromString(scanner.next()))
                "between" -> ShovelLocationBetween(
                    id,
                    scanner.next().also { scanner.next() }, // 2nd read = "between"
                    scanner.next()
                )

                else -> {
                    val offset = Point.fromString(third)
                    scanner.next()// Always = "from"
                    ShovelLocationOffset(id, scanner.next(), offset)
                }
            }

        }
    }
}

class ShovelLocationCoordinates(id: String, val position: Point) : ShovelLocation(id) {
    override fun getPosition(map: Map<String, Point>): Point? {
        return position
    }
}

class ShovelLocationOffset(id: String, val refId: String, val offset: Point) : ShovelLocation(id) {
    override fun getPosition(map: Map<String, Point>): Point? {
        val refLocation = map[refId] ?: return null
        return Point(refLocation.x + offset.x, refLocation.y + offset.y)
    }
}

class ShovelLocationBetween(id: String, val ref1Id: String, val ref2Id: String) : ShovelLocation(id) {
    override fun getPosition(map: Map<String, Point>): Point? {
        val ref1Location = map[ref1Id] ?: return null
        val ref2Location = map[ref2Id] ?: return null
        return Point((ref1Location.x + ref2Location.x) / 2, (ref1Location.y + ref2Location.y) / 2)
    }
}