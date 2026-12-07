package net.typho.greedy_meshing

import net.fabricmc.api.ClientModInitializer
import net.minecraft.resources.Identifier

object LosslessGreedyMeshing : ClientModInitializer {
	const val MOD_ID: String = "lossless_greedy_meshing"

	@JvmStatic
	fun id(path: String) = Identifier.fromNamespaceAndPath(MOD_ID, path)

	override fun onInitializeClient() {
	}
}
