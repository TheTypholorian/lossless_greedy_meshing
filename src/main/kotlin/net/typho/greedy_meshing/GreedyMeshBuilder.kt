package net.typho.greedy_meshing

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.DefaultMaterials
import net.caffeinemc.mods.sodium.client.render.model.EncodingFormat
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl
import net.caffeinemc.mods.sodium.client.render.model.SodiumShadeMode
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.block.dispatch.SingleVariant
import net.minecraft.client.renderer.block.dispatch.WeightedVariants
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.LightCoordsUtil
import net.minecraft.util.TriState
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunkSection
import net.typho.greedy_meshing.mixin.accessor.BlockRendererAccessor
import net.typho.greedy_meshing.mixin.accessor.SingleVariantAccessor
import net.typho.greedy_meshing.mixin.accessor.WeightedVariantsAccessor

class GreedyMeshBuilder(
    @JvmField
    val context: ChunkBuildContext,
    @JvmField
    val section: RenderSection
) {
    companion object {
        @JvmField
        val yFaces = listOf(Direction.NORTH, Direction.SOUTH)
        @JvmField
        val zFaces = listOf(Direction.DOWN, Direction.UP, Direction.WEST, Direction.EAST)
    }

    data class ModelInstance(
        @JvmField
        val model: GreedyBlockStateModel,
        @JvmField
        val state: BlockState
    )

    @JvmField
    val models = arrayOfNulls<ModelInstance>(LevelChunkSection.SECTION_SIZE)

    fun modelIndex(x: Int, y: Int, z: Int) = x or (y shl 4) or (z shl 8)

    fun submit(
        model: GreedyBlockStateModel,
        state: BlockState,
        pos: BlockPos // mutable
    ) {
        models[modelIndex(pos.x and 15, pos.y and 15, pos.z and 15)] = ModelInstance(model, state)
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
            is WeightedVariants -> trySubmit((model as WeightedVariantsAccessor).`lossless_greedy_meshing$list`().unwrap().first().value /* TODO */, state, pos)
            is GreedyBlockStateModel -> {
                submit(model, state, pos)
                true
            }
            else -> false
        }
    }

    fun finish() {
        val blockRenderer = context.cache.blockRenderer
        blockRenderer as BlockRendererAccessor
        val absolute = BlockPos.MutableBlockPos()
        val relative = BlockPos.MutableBlockPos()
        val mutable = object : MutableQuadViewImpl() {
            init {
                data = IntArray(EncodingFormat.TOTAL_STRIDE)
                clear()
            }

            override fun emitDirectly() {
                throw UnsupportedOperationException()
            }
        }

        fun emit(
            direction: Direction,
            quad: BakedQuad,
            mx: Float, my: Float, mz: Float,
            ox: Float, oy: Float, oz: Float
        ) {
            mutable.fromBakedQuad(quad)
            mutable.cullFace = direction
            mutable.setAmbientOcclusion(TriState.FALSE)
            mutable.shadeMode = SodiumShadeMode.ENHANCED

            mutable.setColor(0, 0xFFFFFFFF.toInt())
            mutable.setColor(1, 0xFFFFFFFF.toInt())
            mutable.setColor(2, 0xFFFFFFFF.toInt())
            mutable.setColor(3, 0xFFFFFFFF.toInt())

            mutable.setLight(0, LightCoordsUtil.FULL_BRIGHT)
            mutable.setLight(1, LightCoordsUtil.FULL_BRIGHT)
            mutable.setLight(2, LightCoordsUtil.FULL_BRIGHT)
            mutable.setLight(3, LightCoordsUtil.FULL_BRIGHT)

            // TODO remove unnecessary multiplication
            //mutable.setPos(0, mutable.getX(0) * mx, mutable.getY(0) * my, mutable.getZ(0) * mz)
            //mutable.setPos(1, mutable.getX(1) * mx, mutable.getY(1) * my, mutable.getZ(1) * mz)
            //mutable.setPos(2, mutable.getX(2) * mx, mutable.getY(2) * my, mutable.getZ(2) * mz)
            //mutable.setPos(3, mutable.getX(3) * mx, mutable.getY(3) * my, mutable.getZ(3) * mz)

            blockRenderer.`lossless_greedy_meshing$posOffset`().set(ox, oy, oz)
            blockRenderer.`lossless_greedy_meshing$bufferQuad`(mutable, FloatArray(4) { 1f }, DefaultMaterials.forChunkLayer(quad.materialInfo.layer))
        }

        for (direction in zFaces) {
            repeat(16) { x ->
                repeat(16) { y ->
                    val yIndex = x or (y shl 4)
                    var startZ = -1
                    var quad: BakedQuad? = null

                    fun start(currentZ: Int, quad1: BakedQuad) {
                        startZ = currentZ
                        quad = quad1
                    }

                    fun end(currentZ: Int) {
                        if (startZ != -1) {
                            val length = currentZ - startZ

                            if (length != 0) {
                                emit(
                                    direction,
                                    quad!!,
                                    1f, 1f, length.toFloat(),
                                    x.toFloat(), y.toFloat(), startZ.toFloat()
                                )
                            }

                            startZ = -1
                        }
                    }

                    repeat(16) { z ->
                        val index = yIndex or (z shl 8)
                        val model = models[index]

                        if (model != null) {
                            absolute.x = section.originX + x
                            absolute.y = section.originY + y
                            absolute.z = section.originZ + z

                            relative.x = x
                            relative.y = y
                            relative.z = z

                            val face = model.model[direction]
                            val relativeState = context.cache.worldSlice.getBlockState(
                                absolute.x + direction.stepX,
                                absolute.y + direction.stepY,
                                absolute.z + direction.stepZ
                            )

                            if (face.materialInfo.layer != ChunkSectionLayer.SOLID) {
                                end(z)
                            } else {
                                // TODO
                                if (!relativeState.isSolidRender) {
                                    if (startZ == -1) {
                                        start(z, face)
                                    } else if (quad!!.materialInfo.sprite != face.materialInfo.sprite) {
                                        end(z)
                                        start(z, face)
                                    } else {
                                        // step
                                    }
                                } else {
                                    end(z)
                                }
                            }
                        } else {
                            end(z)
                        }
                    }

                    end(16)
                }
            }
        }

        for (direction in yFaces) {
            repeat(16) { x ->
                repeat(16) { z ->
                    val zIndex = x or (z shl 8)
                    var startY = -1
                    var quad: BakedQuad? = null

                    fun start(currentY: Int, quad1: BakedQuad) {
                        startY = currentY
                        quad = quad1
                    }

                    fun end(currentY: Int) {
                        if (startY != -1) {
                            val length = currentY - startY

                            if (length != 0) {
                                emit(
                                    direction,
                                    quad!!,
                                    1f, length.toFloat(), 1f,
                                    x.toFloat(), startY.toFloat(), z.toFloat()
                                )
                            }

                            startY = -1
                        }
                    }

                    repeat(16) { y ->
                        val index = zIndex or (y shl 4)
                        val model = models[index]

                        if (model != null) {
                            absolute.x = section.originX + x
                            absolute.y = section.originY + y
                            absolute.z = section.originZ + z

                            relative.x = x
                            relative.y = y
                            relative.z = z

                            val face = model.model[direction]
                            val relativeState = context.cache.worldSlice.getBlockState(
                                absolute.x + direction.stepX,
                                absolute.y + direction.stepY,
                                absolute.z + direction.stepZ
                            )

                            if (face.materialInfo.layer != ChunkSectionLayer.SOLID) {
                                end(y)
                            } else {
                                // TODO
                                if (!relativeState.isSolidRender) {
                                    if (startY == -1) {
                                        start(y, face)
                                    } else if (quad!!.materialInfo.sprite != face.materialInfo.sprite) {
                                        end(y)
                                        start(y, face)
                                    } else {
                                        // step
                                    }
                                } else {
                                    end(y)
                                }
                            }
                        } else {
                            end(y)
                        }
                    }

                    end(16)
                }
            }
        }
    }
}