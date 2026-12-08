package net.typho.greedy_meshing.mixin.accessor;

import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockRenderer.class)
public interface BlockRendererAccessor {
    @Accessor("posOffset")
    Vector3f lossless_greedy_meshing$posOffset();

    @Invoker("bufferQuad")
    void lossless_greedy_meshing$bufferQuad(MutableQuadViewImpl quad, float[] brightnesses, Material material);
}
