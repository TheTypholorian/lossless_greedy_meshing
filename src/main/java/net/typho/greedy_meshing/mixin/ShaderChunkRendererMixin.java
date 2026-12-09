package net.typho.greedy_meshing.mixin;

import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import net.typho.greedy_meshing.GreedyChunkRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderChunkRenderer.class)
public class ShaderChunkRendererMixin {
    @Inject(
            method = "createShader",
            at = @At("HEAD"),
            cancellable = true
    )
    private void createShader(
            String path,
            ChunkShaderOptions options,
            CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir
    ) {
        //noinspection ConstantValue
        if ((Object) this instanceof GreedyChunkRenderer greedy) {
            cir.setReturnValue(greedy.overrideCreateShader(path, options));
        }
    }
}
