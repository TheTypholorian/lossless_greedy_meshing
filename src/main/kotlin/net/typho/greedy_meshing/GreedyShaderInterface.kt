package net.typho.greedy_meshing

import com.mojang.blaze3d.opengl.GlSampler
import com.mojang.blaze3d.opengl.GlStateManager
import com.mojang.blaze3d.opengl.GlTexture
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.textures.AddressMode
import com.mojang.blaze3d.textures.FilterMode
import com.mojang.blaze3d.textures.GpuTexture
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat2v
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformInt
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderTextureSlot
import net.caffeinemc.mods.sodium.client.render.chunk.shader.DefaultShaderInterface
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderBindingContext
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform
import net.typho.greedy_meshing.ext.RenderRegionExt
import org.lwjgl.opengl.GL13.GL_TEXTURE0
import org.lwjgl.opengl.GL33.glBindSampler

class GreedyShaderInterface(
    context: ShaderBindingContext,
    options: ChunkShaderOptions
) : DefaultShaderInterface(context, options) {
    companion object {
        @JvmField
        val atlasSampler = RenderSystem.getSamplerCache().getSampler(
            AddressMode.CLAMP_TO_EDGE,
            AddressMode.CLAMP_TO_EDGE,
            FilterMode.LINEAR,
            FilterMode.LINEAR,
            false
        ) as GlSampler
    }

    private val atlasScale = context.bindUniform("u_AtlasScale", ::GlUniformFloat2v)
    private val colorAtlas = context.bindUniform("u_ColorAtlas", ::GlUniformInt)
    private val texAndLightAtlas = context.bindUniform("u_TexAndLightAtlas", ::GlUniformInt)

    override fun setRegionData(camera: CameraTransform, region: RenderRegion) {
        super.setRegionData(camera, region)
        region as RenderRegionExt
        val atlases = region.`lossless_greedy_meshing$atlasManager`()
        val color = atlases.colorAtlas
        val texAndLight = atlases.texAndLightAtlas
        bindAtlases(color, texAndLight)
    }

    fun bindAtlases(
        color: GpuTexture,
        texAndLight: GpuTexture
    ) {
        atlasScale.set(
            color.getWidth(0).toFloat() / GreedyMeshAtlasManager.MAX_SIZE,
            color.getHeight(0).toFloat() / GreedyMeshAtlasManager.MAX_SIZE
        )

        val baseIndex = ChunkShaderTextureSlot.entries.size

        GlStateManager._activeTexture(GL_TEXTURE0 + baseIndex)
        GlStateManager._bindTexture((color as GlTexture).glId())
        glBindSampler(baseIndex, atlasSampler.id)
        colorAtlas.setInt(baseIndex)

        GlStateManager._activeTexture(GL_TEXTURE0 + baseIndex + 1)
        GlStateManager._bindTexture((texAndLight as GlTexture).glId())
        glBindSampler(baseIndex + 1, atlasSampler.id)
        texAndLightAtlas.setInt(baseIndex + 1)
    }
}