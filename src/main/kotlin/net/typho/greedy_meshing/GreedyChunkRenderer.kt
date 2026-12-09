package net.typho.greedy_meshing

import com.mojang.blaze3d.buffers.GpuBufferSlice
import com.mojang.blaze3d.textures.GpuSampler
import net.caffeinemc.mods.sodium.client.SodiumClientMod
import net.caffeinemc.mods.sodium.client.gl.buffer.GlTexelBuffer
import net.caffeinemc.mods.sodium.client.gl.device.CommandList
import net.caffeinemc.mods.sodium.client.gl.device.RenderDevice
import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderType
import net.caffeinemc.mods.sodium.client.gl.tessellation.GlIndexType
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkFogMode
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderBindingPoints
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform
import net.caffeinemc.mods.sodium.client.util.FogParameters
import net.caffeinemc.mods.sodium.client.util.UInt32
import net.typho.greedy_meshing.ext.RenderRegionExt
import net.typho.greedy_meshing.mixin.accessor.DefaultChunkRendererAccessor
import net.typho.greedy_meshing.mixin.accessor.ShaderChunkRendererAccessor

class GreedyChunkRenderer(
    @JvmField
    val parent: DefaultChunkRenderer,
    device: RenderDevice,
    vertexType: ChunkVertexType
) : ShaderChunkRenderer(device, vertexType) {
    override fun render(
        matrices: ChunkRenderMatrices,
        commandList: CommandList,
        renderLists: ChunkRenderListIterable,
        renderPass: TerrainRenderPass,
        camera: CameraTransform,
        parameters: FogParameters,
        indexedRenderingEnabled: Boolean,
        terrainSampler: GpuSampler,
        uniformBuffer: GpuBufferSlice,
        sectionTimeInfoTexture: GlTexelBuffer
    ) {
        // TODO non-solid greedy meshing
        if (renderPass != DefaultTerrainRenderPasses.SOLID) {
            return
        }

        val useBlockFaceCulling = SodiumClientMod.options().performance.useBlockFaceCulling
        val useIndexedTessellation = renderPass.isTranslucent && indexedRenderingEnabled

        // gl state is still set for the render pass
        val options = ChunkShaderOptions(ChunkFogMode.SMOOTH, renderPass, vertexType, SodiumClientMod.options().performance.useSphericalRenderFog)
        activeProgram = compileProgram(options)
        activeProgram.bind()
        @Suppress("DEPRECATION")
        activeProgram.`interface`.setupState(renderPass, parameters, terrainSampler, uniformBuffer, sectionTimeInfoTexture)

        for (renderList in renderLists.iterator(renderPass.isTranslucent)) {
            val region = renderList.region
            region as RenderRegionExt
            val storage = region.`lossless_greedy_meshing$getGreedyStorage`(renderPass) ?: continue
            val resources = region.resources

            if (resources == null) {
                region.`lossless_greedy_meshing$clearCachedGreedyBatchFor`(renderPass)
                continue
            }

            val batch = region.`lossless_greedy_meshing$getCachedGreedyBatch`(renderPass)

            if (!batch.isFilled) {
                DefaultChunkRendererAccessor.`lossless_greedy_meshing$fillCommandBuffer`(
                    batch,
                    region,
                    storage,
                    renderList,
                    camera,
                    renderPass,
                    useBlockFaceCulling,
                    useIndexedTessellation
                )
            }

            if (batch.isEmpty) {
                continue
            }

            parent as DefaultChunkRendererAccessor

            if (!useIndexedTessellation) {
                parent.`lossless_greedy_meshing$sharedIndexBuffer`().ensureCapacity(commandList, UInt32.downcast(batch.maxElementCount))
            }

            val tessellation = if (useIndexedTessellation) {
                parent.`lossless_greedy_meshing$prepareIndexedTessellation`(commandList, resources)
            } else {
                parent.`lossless_greedy_meshing$prepareTessellation`(commandList, resources)
            }

            activeProgram.`interface`.setRegionData(camera, region)
            // TODO bind atlas textures
            commandList.beginTessellating(tessellation).use { it.multiDrawElementsBaseVertex(batch, GlIndexType.UNSIGNED_INT) }
        }

        end(renderPass)
    }

    fun overrideCreateShader(path: String, options: ChunkShaderOptions): GlProgram<ChunkShaderInterface> {
        val constants = ShaderChunkRendererAccessor.`lossless_greedy_meshing$createShaderConstants`(options)
        constants.defineStrings.addAll(
            ShaderConstants.builder()
                .apply {
                    add("GREEDY_MESHING")
                }
                .build()
                .defineStrings
        )

        val vertex = ShaderLoader.loadShader(ShaderType.VERTEX, LosslessGreedyMeshing.id("$path.vsh"), constants)
        val fragment = ShaderLoader.loadShader(ShaderType.FRAGMENT, LosslessGreedyMeshing.id("$path.fsh"), constants)

        try {
            return GlProgram.builder(LosslessGreedyMeshing.id("greedy_chunk_shader"))
                .attachShader(vertex)
                .attachShader(fragment)
                .bindAttribute("a_Data1", 0)
                .bindAttribute("a_Data2", 1)
                .bindFragmentData("fragColor", ChunkShaderBindingPoints.FRAG_COLOR)
                .link { GreedyShaderInterface(it, options) }
        } finally {
            vertex.delete()
            fragment.delete()
        }
    }
}