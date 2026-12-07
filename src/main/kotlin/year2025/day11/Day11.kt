package year2025.day11

import utils.getDataLinesWithYear

fun main() {
    val isDemo = false
    val rootDevice = parseInput(
        getDataLinesWithYear(11, 2025, if (isDemo) arrayOf("demo") else emptyArray())
    )

    var result = 0

    val queue = mutableListOf(rootDevice)
    while (queue.isNotEmpty()) {
        val device = queue.removeFirst()
        val links = device.links

        links.forEach {
            if (it.label == "out") {
                if (device.throughDac && device.throughFft) {
                    result++
                }
            } else {

                val newDevice = Device(it.label, it.links, device.throughFft, device.throughDac)
                if (it.label == "dac") {
                    newDevice.throughDac = true
                }
                if (it.label == "fft") {
                    newDevice.throughFft = true
                }
                queue.add(newDevice)
            }
        }
    }


    println(result)
}