package net.typho.greedy_meshing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.typho.greedy_meshing.GreedyBlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SingleVariant.Unbaked.class)
public class SingleVariantUnbakedMixin {
    @WrapOperation(
            method = "bake",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/block/dispatch/Variant;bake(Lnet/minecraft/client/resources/model/ModelBaker;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModelPart;"
            )
    )
    private BlockStateModelPart bake(
            Variant instance,
            ModelBaker modelBakery,
            Operation<BlockStateModelPart> original
    ) {
        var part = original.call(instance, modelBakery);
        var greedy = GreedyBlockStateModel.of(part);

        if (greedy != null) {
            return greedy;
        }

        return part;
    }
}
