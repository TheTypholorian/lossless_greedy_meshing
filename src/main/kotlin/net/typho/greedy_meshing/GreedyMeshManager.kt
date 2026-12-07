package net.typho.greedy_meshing

import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.SingleVariant
import net.minecraft.client.renderer.block.dispatch.WeightedVariants
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunkSection
import net.typho.greedy_meshing.mixin.accessor.SingleVariantAccessor

class GreedyMeshManager {
    @JvmField
    val models = arrayOfNulls<GreedyBlockStateModel>(LevelChunkSection.SECTION_SIZE)

    fun modelIndex(x: Int, y: Int, z: Int) = x or (y shl 4) or (z shl 8)

    fun submit(
        model: GreedyBlockStateModel,
        state: BlockState,
        pos: BlockPos // mutable
    ) {
        models[modelIndex(pos.x and 15, pos.y and 15, pos.z and 15)] = model
    }

    fun trySubmitPart(
        model: BlockStateModelPart,
        state: BlockState,
        pos: BlockPos // mutable
    ): Boolean {
        return when (model) {
            is GreedyBlockStateModel -> {
                submit(model, state, pos)
                true
            }
            else -> false
        }
    }

    fun trySubmit(
        model: BlockStateModel,
        state: BlockState,
        pos: BlockPos // mutable
    ): Boolean {
        return when (model) {
            is SingleVariant -> trySubmitPart((model as SingleVariantAccessor).`lossless_greedy_meshing$model`(), state, pos)
            is WeightedVariants -> false // TODO
            is GreedyBlockStateModel -> {
                submit(model, state, pos)
                true
            }
            else -> false
        }
    }

    fun finish() {
        val count = models.sumOf { if (it == null) 0 else 1 }

        if (count != 0) {
            println(count)
        }
    }
}