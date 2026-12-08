package net.typho.greedy_meshing

import net.caffeinemc.mods.sodium.client.gl.device.RenderDevice
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType

class GreedyChunkRenderer(
    device: RenderDevice,
    vertexType: ChunkVertexType
) : DefaultChunkRenderer(device, vertexType) {
}