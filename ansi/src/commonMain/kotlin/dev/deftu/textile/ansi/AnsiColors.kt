package dev.deftu.textile.ansi

import kotlin.jvm.JvmStatic
import kotlin.math.roundToInt

/** Maps `0xRRGGBB` colours onto what a [ColorLevel] can display. */
public object AnsiColors {
    private val PALETTE_16 = intArrayOf(
        0x000000, 0x800000, 0x008000, 0x808000,
        0x000080, 0x800080, 0x008080, 0xC0C0C0,
        0x808080, 0xFF0000, 0x00FF00, 0xFFFF00,
        0x0000FF, 0xFF00FF, 0x00FFFF, 0xFFFFFF
    )

    @JvmStatic
    public fun code(rgb: Int, level: ColorLevel, foreground: Boolean): String? {
        return when (level) {
            ColorLevel.NONE -> null

            ColorLevel.COLOR_16 -> {
                val index = nearestIndex16(rgb)
                val base = when {
                    index < 8 && foreground -> 30 + index
                    index < 8 -> 40 + index
                    foreground -> 90 + (index - 8)
                    else -> 100 + (index - 8)
                }

                AnsiText.sgr(base)
            }

            ColorLevel.COLOR_256 -> AnsiText.sgr(if (foreground) 38 else 48, 5, toAnsi256(rgb))

            ColorLevel.TRUECOLOR -> AnsiText.sgr(
                if (foreground) 38 else 48,
                2,
                red(rgb),
                green(rgb),
                blue(rgb)
            )
        }
    }

    @JvmStatic
    public fun nearestIndex16(rgb: Int): Int {
        val r = red(rgb)
        val g = green(rgb)
        val b = blue(rgb)

        var best = 0
        var bestDistance = Int.MAX_VALUE
        for (index in PALETTE_16.indices) {
            val candidate = PALETTE_16[index]
            val dr = r - red(candidate)
            val dg = g - green(candidate)
            val db = b - blue(candidate)
            val distance = dr * dr + dg * dg + db * db
            if (distance < bestDistance) {
                bestDistance = distance
                best = index
            }
        }

        return best
    }

    @JvmStatic
    public fun toAnsi256(rgb: Int): Int {
        val r = red(rgb)
        val g = green(rgb)
        val b = blue(rgb)

        if (r == g && g == b) {
            return when {
                r < 8 -> 16
                r > 248 -> 231
                else -> 232 + ((r - 8) * 24 / 247)
            }
        }

        return 16 + (36 * cubeIndex(r)) + (6 * cubeIndex(g)) + cubeIndex(b)
    }

    private fun cubeIndex(value: Int): Int {
        return (value / 255.0 * 5.0).roundToInt()
    }

    private fun red(rgb: Int): Int = (rgb shr 16) and 0xFF

    private fun green(rgb: Int): Int = (rgb shr 8) and 0xFF

    private fun blue(rgb: Int): Int = rgb and 0xFF
}
