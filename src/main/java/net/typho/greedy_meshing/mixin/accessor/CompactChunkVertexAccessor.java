package net.typho.greedy_meshing.mixin.accessor;

import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.impl.CompactChunkVertex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CompactChunkVertex.class)
public interface CompactChunkVertexAccessor {
    @Invoker("packPositionHi")
    static int lossless_greedy_meshing$packPositionHi(int x, int y, int z) {
        return 0;
    }

    @Invoker("packPositionLo")
    static int lossless_greedy_meshing$packPositionLo(int x, int y, int z) {
        return 0;
    }

    @Invoker("quantizePosition")
    static int lossless_greedy_meshing$quantizePosition(float position) {
        return 0;
    }

    @Invoker("packLightAndData")
    static int lossless_greedy_meshing$packLightAndData(int light, int material, int section) {
        return 0;
    }
}
