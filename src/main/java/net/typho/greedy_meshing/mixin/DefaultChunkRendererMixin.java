package net.typho.greedy_meshing.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuSampler;
import net.caffeinemc.mods.sodium.client.gl.buffer.GlTexelBuffer;
import net.caffeinemc.mods.sodium.client.gl.device.CommandList;
import net.caffeinemc.mods.sodium.client.gl.device.RenderDevice;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.typho.greedy_meshing.GreedyChunkRenderer;
import net.typho.greedy_meshing.GreedyChunkVertexType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DefaultChunkRenderer.class)
public abstract class DefaultChunkRendererMixin extends ShaderChunkRenderer {
    @Unique
    private final GreedyChunkRenderer lossless_greedy_meshing$renderer = new GreedyChunkRenderer((DefaultChunkRenderer) (Object) this, device, GreedyChunkVertexType.INSTANCE);

    public DefaultChunkRendererMixin(RenderDevice device, ChunkVertexType vertexType) {
        super(device, vertexType);
    }

    @Inject(
            method = "render",
            at = @At("TAIL")
    )
    private void render(
            ChunkRenderMatrices matrices,
            CommandList commandList,
            ChunkRenderListIterable renderLists,
            TerrainRenderPass renderPass,
            CameraTransform camera,
            FogParameters parameters,
            boolean indexedRenderingEnabled,
            GpuSampler terrainSampler,
            GpuBufferSlice uniformBuffer,
            GlTexelBuffer sectionTimeInfoTexture,
            CallbackInfo ci
    ) {
        lossless_greedy_meshing$renderer.render(matrices, commandList, renderLists, renderPass, camera, parameters, indexedRenderingEnabled, terrainSampler, uniformBuffer, sectionTimeInfoTexture);
    }

    @Inject(
            method = "delete",
            at = @At("TAIL")
    )
    private void delete(CommandList commandList, CallbackInfo ci) {
        lossless_greedy_meshing$renderer.delete(commandList);
    }
}
