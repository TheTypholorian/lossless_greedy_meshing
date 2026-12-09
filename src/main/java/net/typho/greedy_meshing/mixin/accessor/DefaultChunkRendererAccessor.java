package net.typho.greedy_meshing.mixin.accessor;

import net.caffeinemc.mods.sodium.client.gl.device.CommandList;
import net.caffeinemc.mods.sodium.client.gl.device.MultiDrawBatch;
import net.caffeinemc.mods.sodium.client.gl.tessellation.GlTessellation;
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.SharedQuadIndexBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DefaultChunkRenderer.class)
public interface DefaultChunkRendererAccessor {
    @Invoker("fillCommandBuffer")
    static void lossless_greedy_meshing$fillCommandBuffer(MultiDrawBatch batch, RenderRegion renderRegion, SectionRenderDataStorage renderDataStorage, ChunkRenderList renderList, CameraTransform camera, TerrainRenderPass pass, boolean useBlockFaceCulling, boolean useIndexedTessellation) {
    }

    @Accessor("sharedIndexBuffer")
    SharedQuadIndexBuffer lossless_greedy_meshing$sharedIndexBuffer();

    @Invoker("prepareTessellation")
    GlTessellation lossless_greedy_meshing$prepareTessellation(CommandList commandList, RenderRegion.DeviceResources resources);

    @Invoker("prepareIndexedTessellation")
    GlTessellation lossless_greedy_meshing$prepareIndexedTessellation(CommandList commandList, RenderRegion.DeviceResources resources);
}
