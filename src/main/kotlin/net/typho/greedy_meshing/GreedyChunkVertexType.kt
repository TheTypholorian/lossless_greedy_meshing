package net.typho.greedy_meshing

import net.caffeinemc.mods.sodium.api.memory.MemoryIntrinsics
import net.caffeinemc.mods.sodium.client.gl.attribute.GlVertexAttributeFormat
import net.caffeinemc.mods.sodium.client.gl.attribute.GlVertexFormat
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType
import net.caffeinemc.mods.sodium.client.render.vertex.VertexFormatAttribute

object GreedyChunkVertexType : ChunkVertexType, ChunkVertexEncoder {
    const val STRIDE = 7

    const val MAX_UV = 0x7FFF

    // 5 bits x (0-31, only uses 0-16)
    // 5 bits y (0-31, only uses 0-16)
    // 5 bits z (0-31, only uses 0-16)
    // 3 bits material
    // 8 bits section
    // 15 bits u (0-32767)
    // 15 bits v (0-32767)
    // total: 56 bits, 7 bytes

    @JvmField
    val vertexAttribute1 = VertexFormatAttribute("GREEDY_1", GlVertexAttributeFormat.UNSIGNED_INT, 1, false, true)
    @JvmField
    val vertexAttribute2 = VertexFormatAttribute("GREEDY_2", GlVertexAttributeFormat.UNSIGNED_BYTE, 3, false, true)

    @JvmField
    val vertexFormat = GlVertexFormat.builder(STRIDE)
        .addElement(vertexAttribute1, 0, 0)
        .addElement(vertexAttribute2, 1, 4)
        .build()

    override fun getVertexFormat() = vertexFormat

    override fun getEncoder() = this

    override fun write(
        ptr: Long,
        materialBits: Int,
        vertices: Array<ChunkVertexEncoder.Vertex>,
        sectionIndex: Int
    ): Long {
        var ptr = ptr

        val uv = GreedyMeshTextureAllocator.threadLocal.get()

        vertices.forEachIndexed { index, vertex ->
            val x = (vertex.x * 16).toInt()
            val y = (vertex.y * 16).toInt()
            val z = (vertex.z * 16).toInt()

            val u = (uv.getU(index) * MAX_UV).toInt()
            val v = (uv.getV(index) * MAX_UV).toInt()

            MemoryIntrinsics.putInt(ptr, (x shl 27) or (y shl 22) or (z shl 17) or (materialBits shl 14) or (sectionIndex shl 6) or (u ushr 9))
            MemoryIntrinsics.putByte(ptr, (u ushr 1).toByte())
            MemoryIntrinsics.putByte(ptr, ((u shl 7) or (v ushr 8)).toByte())
            MemoryIntrinsics.putByte(ptr, v.toByte())

            ptr += STRIDE
        }

        return ptr
    }
}