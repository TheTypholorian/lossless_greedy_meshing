package net.typho.greedy_meshing

class GreedyMeshTextureAllocator {
    companion object {
        @JvmField
        val threadLocal = ThreadLocal<Allocation>()
    }

    data class Allocation(
        @JvmField
        val minU: Float,
        @JvmField
        val minV: Float,
        @JvmField
        val maxU: Float,
        @JvmField
        val maxV: Float
    ) {
        fun getU(vertex: Int) = when (vertex) {
            0, 1 -> minU
            2, 3 -> maxU
            else -> throw IllegalArgumentException()
        }

        fun getV(vertex: Int) = when (vertex) {
            0, 3 -> minV
            1, 2 -> maxV
            else -> throw IllegalArgumentException()
        }
    }
}