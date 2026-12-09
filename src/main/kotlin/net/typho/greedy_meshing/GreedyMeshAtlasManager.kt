package net.typho.greedy_meshing

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.textures.GpuTexture
import com.mojang.blaze3d.textures.TextureFormat
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion

class GreedyMeshAtlasManager(
    @JvmField
    val region: RenderRegion
) {
    companion object {
        /**
         * Double the perfect size for a superflat world, which is 16 blocks per section * 8 section region width * 2 pixels width per block * 2 faces (top and bottom)
         *
         * Two RGBA8 textures means 8 mib per region which is chill
         */
        const val INITIAL_SIZE = 1024
        const val MAX_SIZE = 0xFFFF
        @JvmField
        val lastAllocation = ThreadLocal<Allocation>()

        @JvmStatic
        fun createTexture(name: String, size: Int): GpuTexture {
            return RenderSystem.getDevice().createTexture(
                name,
                GpuTexture.USAGE_COPY_SRC or GpuTexture.USAGE_COPY_DST or GpuTexture.USAGE_TEXTURE_BINDING,
                // An ubyte per channel is fine for color and light, but could potentially cause problems for tex coords.
                // However, greedy mesh'd blocks must already be a full texture, and since we're only dealing with the corners of textures,
                // this will only cause problems if the blocks atlas is greater than 4096 pixels wide.
                // That size requires 65,536 16x16 block textures, which will likely never happen.
                // If it does somehow happen, we can compact light down to a single byte and expand tex coords to 12 bits per channel,
                // increasing the maximum atlas size to 65,536, which is above (or at) the maximum size for most GPUs.
                // But that would require removing hardware interpolation which would suck and I'm not going to do it right now.
                TextureFormat.RGBA8,
                size,
                size,
                1,
                1
            )
        }
    }

    @JvmField
    val colorAtlasName = "Greedy color atlas at (${region.x},${region.y},${region.z})"
    var colorAtlas = createTexture(colorAtlasName, INITIAL_SIZE)
        private set(value) {
            field.close()
            field = value
        }
    @JvmField
    val texAndLightAtlasName = "Greedy tex and light atlas at (${region.x},${region.y},${region.z})"
    var texAndLightAtlas = createTexture(texAndLightAtlasName, INITIAL_SIZE)
        private set(value) {
            field.close()
            field = value
        }
    private var nextSize = INITIAL_SIZE

    fun preFrame() {
        if (nextSize > colorAtlas.getWidth(0)) {
            if (nextSize > MAX_SIZE) {
                throw IllegalStateException()
            }

            val newColor = createTexture(colorAtlasName, nextSize)
            val newTexAndLight = createTexture(texAndLightAtlasName, nextSize)

            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                colorAtlas, newColor, 0,
                0, 0, 0, 0,
                colorAtlas.getWidth(0), colorAtlas.getHeight(0)
            )
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                texAndLightAtlas, newTexAndLight, 0,
                0, 0, 0, 0,
                texAndLightAtlas.getWidth(0), texAndLightAtlas.getHeight(0)
            )

            colorAtlas = newColor
            texAndLightAtlas = newTexAndLight
        }
    }

    fun clear(sectionIndex: Int) {
    }

    fun allocate(sectionIndex: Int, faces: List<Face>): List<Allocation> {
    }

    data class Face(
        @JvmField
        val width: Int,
        @JvmField
        val height: Int
    ) : Comparable<Face> {
        override fun compareTo(other: Face) = height.compareTo(other.height)
    }

    class PackingIterator(
        @JvmField
        val contents: Iterator<Face>,
        @JvmField
        val xOffset: Int,
        @JvmField
        val yOffset: Int,
        @JvmField
        val maxHeight: Int
    ) : Iterator<Allocation> {
        fun computeNext() {
        }

        override fun hasNext() = contents.hasNext()

        override fun next(): Allocation {
        }
    }

    /**
     * [u0] is not guaranteed to be less than [u1], and the same is true for [v0] and [v1].
     *
     * The atlas manager will rotate the allocation if the height is greater than the width, for a more optimal packing.
     */
    data class Allocation(
        @JvmField
        var u0: Int,
        @JvmField
        var v0: Int,
        @JvmField
        var u1: Int,
        @JvmField
        var v1: Int
    ) {
        fun getU(vertex: Int) = when (vertex) {
            0, 1 -> u0
            2, 3 -> u1
            else -> throw IllegalArgumentException()
        }

        fun getV(vertex: Int) = when (vertex) {
            0, 3 -> v0
            1, 2 -> v1
            else -> throw IllegalArgumentException()
        }
    }
}