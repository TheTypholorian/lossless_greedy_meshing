package net.typho.greedy_meshing

import net.caffeinemc.mods.sodium.api.memory.MemoryIntrinsics
import net.caffeinemc.mods.sodium.client.gl.attribute.GlVertexAttributeFormat
import net.caffeinemc.mods.sodium.client.gl.attribute.GlVertexFormat
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType
import net.caffeinemc.mods.sodium.client.render.vertex.VertexFormatAttribute

object GreedyChunkVertexType : ChunkVertexType, ChunkVertexEncoder {
    const val STRIDE = 8

    const val MAX_UV = 0xFFFF

    // 5 bits x (0-31, only uses 0-16)
    // 5 bits y (0-31, only uses 0-16)
    // 5 bits z (0-31, only uses 0-16)
    // 6 bits padding
    // 3 bits material
    // 8 bits section
    // 16 bits u (0-65535)
    // 16 bits v (0-65535)
    // total: 64 bits, 8 bytes, 6 bits of padding
    // we can take two bits from UV to get down to a tight 7 bytes, but Vibrancy needs normals so we leave a space open for it, and it's easier to deal with a uint instead of a uvec3

    @JvmField
    val vertexAttribute1 = VertexFormatAttribute("GREEDY_1", GlVertexAttributeFormat.UNSIGNED_INT, 1, false, true)
    @JvmField
    val vertexAttribute2 = VertexFormatAttribute("GREEDY_2", GlVertexAttributeFormat.UNSIGNED_INT, 1, false, true)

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

        val uv = GreedyMeshAtlasManager.lastAllocation.get()

        vertices.forEachIndexed { index, vertex ->
            val x = (vertex.x * 16).toInt()
            val y = (vertex.y * 16).toInt()
            val z = (vertex.z * 16).toInt()

            // store non-normalized with a uniform to scale so the entire region doesn't have to be reloaded if the atlas texture gets bigger
            val u = uv.getU(index)
            val v = uv.getV(index)

            MemoryIntrinsics.putInt(ptr, (x shl 27) or (y shl 22) or (z shl 17) or (materialBits shl 8) or sectionIndex)
            MemoryIntrinsics.putInt(ptr, (u shl 16) or v)

            ptr += STRIDE
        }

        return ptr
    }
}