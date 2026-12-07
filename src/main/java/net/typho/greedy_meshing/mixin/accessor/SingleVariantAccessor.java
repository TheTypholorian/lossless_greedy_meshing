package net.typho.greedy_meshing.mixin.accessor;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SingleVariant.class)
public interface SingleVariantAccessor {
    @Accessor("model")
    BlockStateModelPart lossless_greedy_meshing$model();
}
