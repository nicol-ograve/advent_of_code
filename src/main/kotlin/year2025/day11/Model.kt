package year2025.day11

class Device(
    val label: String,
    var links: Set<Device>,
    var throughFft: Boolean = false,
    var throughDac: Boolean = false
) {
    override fun toString(): String {
        return label
    }
}