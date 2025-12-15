package year2025.day11

fun parseInput(lines: List<String>): Device {
    val devices = lines.map { Device(it.split(":")[0], emptySet()) }
    val devicesMap = devices.associateBy { it.label }.toMutableMap()
    devicesMap["out"] = Device("out", emptySet())

    var a = 0
    lines.forEach {
        val parts = it.split(":")
        val device = devicesMap[parts[0]]!!

        device.links = parts[1].trim().split(" ").map { label ->
            devicesMap[label]!!
        }.toSet()
    }

    return devicesMap["you"]!!

}