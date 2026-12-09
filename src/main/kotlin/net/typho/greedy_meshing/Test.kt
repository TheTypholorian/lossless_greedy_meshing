package net.typho.greedy_meshing

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlin.system.measureTimeMillis

object Test {
    @JvmStatic
    fun main(args: Array<String>) {
        val size = 256 * 8

        val used = IntArray(size)
        var y = 0
        val random = Random

        fun allocate(width: Int, height: Int): Pair<Int, Int>? {
            if ((y + height) > size) {
                y = 0
            }

            var x = 0

            repeat(height) {
                x = x.coerceAtLeast(used[y + it])
            }

            if (x + width > size) {
                return null
            }

            val pos = x to y

            repeat(height) {
                used[y + it] = x + width
            }

            y += height

            return pos
        }

        var i = 0
        val time = measureTimeMillis {
            while (true) {
                val width = random.nextInt(0, 16)
                val height = random.nextInt(0, 16)

                if (allocate(max(width, height), min(width, height)) == null) {
                    break
                }

                i++
            }
        }

        println("$time ms for $i faces")
    }
}