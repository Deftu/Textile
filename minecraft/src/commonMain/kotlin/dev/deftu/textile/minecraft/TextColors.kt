package dev.deftu.textile.minecraft

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

public object TextColors {
    @JvmField public val BLACK: TextColor = preset(0x000000, '0')

    @JvmField public val DARK_BLUE: TextColor = preset(0x0000AA, '1')

    @JvmField public val DARK_GREEN: TextColor = preset(0x00AA00, '2')

    @JvmField public val DARK_AQUA: TextColor = preset(0x00AAAA, '3')

    @JvmField public val DARK_RED: TextColor = preset(0xAA0000, '4')

    @JvmField public val DARK_PURPLE: TextColor = preset(0xAA00AA, '5')

    @JvmField public val GOLD: TextColor = preset(0xFFAA00, '6')

    @JvmField public val GRAY: TextColor = preset(0xAAAAAA, '7')

    @JvmField public val DARK_GRAY: TextColor = preset(0x555555, '8')

    @JvmField public val BLUE: TextColor = preset(0x5555FF, '9')

    @JvmField public val GREEN: TextColor = preset(0x55FF55, 'a')

    @JvmField public val AQUA: TextColor = preset(0x55FFFF, 'b')

    @JvmField public val RED: TextColor = preset(0xFF5555, 'c')

    @JvmField public val LIGHT_PURPLE: TextColor = preset(0xFF55FF, 'd')

    @JvmField public val YELLOW: TextColor = preset(0xFFFF55, 'e')

    @JvmField public val WHITE: TextColor = preset(0xFFFFFF, 'f')

    @JvmField
    public val PRESETS: List<TextColor> = listOf(
        BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA,
        DARK_RED, DARK_PURPLE, GOLD, GRAY,
        DARK_GRAY, BLUE, GREEN, AQUA,
        RED, LIGHT_PURPLE, YELLOW, WHITE
    )

    /**
     * Reads `#RGB`, `#RRGGBB` or `#RRGGBBAA`. Minecraft text has no alpha, so it is ignored.
     *
     * @throws IllegalArgumentException if [hex] is not a colour.
     */
    @JvmStatic
    public fun hex(hex: String): TextColor {
        val digits = hex.removePrefix("#")
        require(digits.length == 3 || digits.length == 6 || digits.length == 8) {
            "Invalid hex colour '$hex', expected 3, 6 or 8 digits"
        }

        require(digits.all { character -> character.isHexDigit() }) {
            "Invalid hex colour '$hex', expected hexadecimal digits"
        }

        val rgb = when (digits.length) {
            3 -> digits.fold(0) { accumulator, character ->
                val value = character.digitToInt(16)
                (accumulator shl 8) or (value shl 4) or value
            }

            // Parsed as a Long because #FFFFFFFF does not fit in a signed Int.
            8 -> (digits.toLong(16) ushr 8).toInt()

            else -> digits.toInt(16)
        }

        return TextColor(rgb and 0xFFFFFF)
    }

    @JvmStatic
    public fun hexOrNull(hex: String): TextColor? {
        return try {
            hex(hex)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    @JvmStatic
    public fun nearestPreset(rgb: Int): TextColor {
        val red = (rgb shr 16) and 0xFF
        val green = (rgb shr 8) and 0xFF
        val blue = rgb and 0xFF

        var nearest = WHITE
        var nearestDistance = Int.MAX_VALUE
        for (index in PRESETS.indices) {
            val preset = PRESETS[index]
            val deltaRed = red - preset.red
            val deltaGreen = green - preset.green
            val deltaBlue = blue - preset.blue
            val distance = deltaRed * deltaRed + deltaGreen * deltaGreen + deltaBlue * deltaBlue
            if (distance < nearestDistance) {
                nearest = preset
                nearestDistance = distance
            }
        }

        return nearest
    }

    /** The built-in colour that is exactly [rgb], if there is one. */
    @JvmStatic
    public fun presetOrNull(rgb: Int): TextColor? {
        for (index in PRESETS.indices) {
            if (PRESETS[index].rgb == rgb) {
                return PRESETS[index]
            }
        }

        return null
    }

    private fun preset(rgb: Int, code: Char): TextColor {
        return TextColor(rgb = rgb, code = code, isCodeStringifiable = true, isCustom = false)
    }

    private fun Char.isHexDigit(): Boolean {
        return this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
    }
}
