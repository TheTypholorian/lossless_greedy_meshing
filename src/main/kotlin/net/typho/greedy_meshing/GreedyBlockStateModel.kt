package net.typho.greedy_meshing

import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource

// TODO rotations
class GreedyBlockStateModel(
    @JvmField
    val north: BakedQuad,
    @JvmField
    val south: BakedQuad,
    @JvmField
    val east: BakedQuad,
    @JvmField
    val west: BakedQuad,
    @JvmField
    val up: BakedQuad,
    @JvmField
    val down: BakedQuad,
    @JvmField
    val useAmbientOcclusion: Boolean,
    @JvmField
    val particleMaterial: Material.Baked
) : BlockStateModel, BlockStateModelPart {
    companion object {
        @JvmStatic
        fun of(part: BlockStateModelPart): GreedyBlockStateModel? {
            val north = part.getQuads(Direction.NORTH).singleOrNull() ?: return null
            val south = part.getQuads(Direction.SOUTH).singleOrNull() ?: return null
            val east = part.getQuads(Direction.EAST).singleOrNull() ?: return null
            val west = part.getQuads(Direction.WEST).singleOrNull() ?: return null
            val up = part.getQuads(Direction.UP).singleOrNull() ?: return null
            val down = part.getQuads(Direction.DOWN).singleOrNull() ?: return null

            // TODO better checking if it's a box

            if (!north.position0.equals(1f, 1f, 0f) || !north.position1.equals(1f, 0f, 0f) || !north.position2.equals(0f, 0f, 0f) || !north.position3.equals(0f, 1f, 0f)) {
                return null
            }

            if (!south.position0.equals(0f, 1f, 1f) || !south.position1.equals(0f, 0f, 1f) || !south.position2.equals(1f, 0f, 1f) || !south.position3.equals(1f, 1f, 1f)) {
                return null
            }

            if (!east.position0.equals(1f, 1f, 1f) || !east.position1.equals(1f, 0f, 1f) || !east.position2.equals(1f, 0f, 0f) || !east.position3.equals(1f, 1f, 0f)) {
                return null
            }

            if (!west.position0.equals(0f, 1f, 0f) || !west.position1.equals(0f, 0f, 0f) || !west.position2.equals(0f, 0f, 1f) || !west.position3.equals(0f, 1f, 1f)) {
                return null
            }

            if (!up.position0.equals(0f, 1f, 0f) || !up.position1.equals(0f, 1f, 1f) || !up.position2.equals(1f, 1f, 1f) || !up.position3.equals(1f, 1f, 0f)) {
                return null
            }

            if (!down.position0.equals(0f, 0f, 1f) || !down.position1.equals(0f, 0f, 0f) || !down.position2.equals(1f, 0f, 0f) || !down.position3.equals(1f, 0f, 1f)) {
                return null
            }

            // TODO
            if (!north.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            if (!south.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            if (!east.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            if (!west.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            if (!up.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            if (!down.materialInfo.sprite.transparency().isOpaque) {
                return null
            }

            return GreedyBlockStateModel(north, south, east, west, up, down, part.useAmbientOcclusion(), part.particleMaterial())
        }

        @JvmStatic
        fun tryCompress(part: BlockStateModelPart) = of(part) ?: part
    }

    @JvmField
    val materialFlags = north.materialInfo.flags() or south.materialInfo.flags() or east.materialInfo.flags() or west.materialInfo.flags() or up.materialInfo.flags() or down.materialInfo.flags()

    override fun useAmbientOcclusion() = useAmbientOcclusion

    operator fun get(direction: Direction) = when (direction) {
        Direction.NORTH -> north
        Direction.SOUTH -> south
        Direction.EAST -> east
        Direction.WEST -> west
        Direction.UP -> up
        Direction.DOWN -> down
    }

    override fun getQuads(direction: Direction?): List<BakedQuad> {
        return if (direction == null) {
            listOf()
        } else {
            listOf(get(direction))
        }
    }

    override fun collectParts(
        random: RandomSource,
        output: MutableList<BlockStateModelPart>
    ) {
        output.add(this)
    }

    override fun particleMaterial() = particleMaterial

    override fun materialFlags() = materialFlags
}