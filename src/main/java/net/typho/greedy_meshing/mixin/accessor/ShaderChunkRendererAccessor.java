package net.typho.greedy_meshing.mixin.accessor;

import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ShaderChunkRenderer.class)
public interface ShaderChunkRendererAccessor {
    @Invoker("createShaderConstants")
    static ShaderConstants lossless_greedy_meshing$createShaderConstants(ChunkShaderOptions options) {
        return null;
    }
}
