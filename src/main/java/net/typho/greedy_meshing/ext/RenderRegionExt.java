package net.typho.greedy_meshing.ext;

import net.caffeinemc.mods.sodium.client.gl.device.MultiDrawBatch;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.typho.greedy_meshing.GreedyMeshAtlasManager;
import org.jspecify.annotations.Nullable;

public interface RenderRegionExt {
    GreedyMeshAtlasManager lossless_greedy_meshing$atlasManager();

    @Nullable SectionRenderDataStorage lossless_greedy_meshing$getGreedyStorage(TerrainRenderPass pass);

    void lossless_greedy_meshing$clearCachedGreedyBatchFor(TerrainRenderPass pass);

    MultiDrawBatch lossless_greedy_meshing$getCachedGreedyBatch(TerrainRenderPass pass);
}
