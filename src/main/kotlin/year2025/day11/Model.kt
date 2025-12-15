package year2025.day11

class Device(val label: String, var links: Set<Device>) {
    override fun toString(): String {
        return label
    }
}