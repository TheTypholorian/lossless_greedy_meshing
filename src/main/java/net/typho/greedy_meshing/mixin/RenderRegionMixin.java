package net.typho.greedy_meshing.mixin;

import net.caffeinemc.mods.sodium.client.gl.device.MultiDrawBatch;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.typho.greedy_meshing.GreedyMeshAtlasManager;
import net.typho.greedy_meshing.ext.RenderRegionExt;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RenderRegion.class)
public class RenderRegionMixin implements RenderRegionExt {
    @Unique
    private final GreedyMeshAtlasManager lossless_greedy_meshing$atlasManager = new GreedyMeshAtlasManager((RenderRegion) (Object) this);

    @Override
    public GreedyMeshAtlasManager lossless_greedy_meshing$atlasManager() {
        return lossless_greedy_meshing$atlasManager;
    }

    @Override
    public @Nullable SectionRenderDataStorage lossless_greedy_meshing$getGreedyStorage(TerrainRenderPass pass) {
        return null;
    }

    @Override
    public void lossless_greedy_meshing$clearCachedGreedyBatchFor(TerrainRenderPass pass) {

    }

    @Override
    public MultiDrawBatch lossless_greedy_meshing$getCachedGreedyBatch(TerrainRenderPass pass) {
        return null;
    }
}
