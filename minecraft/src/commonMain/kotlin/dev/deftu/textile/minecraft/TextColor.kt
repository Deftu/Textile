package dev.deftu.textile.minecraft

import kotlin.jvm.JvmOverloads

/**
 * An RGB colour with the legacy colour that stands in for it where RGB is not available.
 *
 * [TextColors.RED] and a custom colour with the same RGB are not equal, because only the first is
 * written as `§c`.
 */
public class TextColor @JvmOverloads public constructor(
    /** `0xRRGGBB` */
    public val rgb: Int,
    /** The `§` code, without the `§`. */
    public val code: Char? = null,
    /** Whether renderers may write [code] into a `§` string. If not, only components use it. */
    public val isCodeStringifiable: Boolean = code != null,
    /** `false` for the colours in [TextColors]. */
    public val isCustom: Boolean = true
) {
    private companion object {
        private const val CODES = "0123456789abcdef"

        private val NAMES = listOf(
            "black", "dark_blue", "dark_green", "dark_aqua",
            "dark_red", "dark_purple", "gold", "gray",
            "dark_gray", "blue", "green", "aqua",
            "red", "light_purple", "yellow", "white"
        )
    }

    public val hex: String
        get() = "#" + (rgb and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

    /** [code] with its `§`, or `null` if it may not be written into a `§` string. */
    public val formattingString: String?
        get() = if (!isCustom || isCodeStringifiable) code?.let { code -> "${FormattingCodes.COLOR_CHAR}$code" } else null

    /** What Minecraft calls the colour of [code], such as `dark_red`. */
    public val name: String?
        get() = code?.let { code -> NAMES.getOrNull(CODES.indexOf(code)) }

    public val red: Int
        get() = (rgb shr 16) and 0xFF

    public val green: Int
        get() = (rgb shr 8) and 0xFF

    public val blue: Int
        get() = rgb and 0xFF

    /** [fallback] is one of the colours in [TextColors]. */
    @JvmOverloads
    public fun withFallback(fallback: TextColor, stringified: Boolean = true): TextColor {
        return TextColor(
            rgb = rgb,
            code = fallback.code,
            isCodeStringifiable = stringified && fallback.code != null,
            isCustom = isCustom
        )
    }

    public fun withoutFallback(): TextColor {
        return TextColor(rgb = rgb, code = null, isCodeStringifiable = false, isCustom = isCustom)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is TextColor &&
            rgb == other.rgb &&
            code == other.code &&
            isCodeStringifiable == other.isCodeStringifiable &&
            isCustom == other.isCustom
    }

    override fun hashCode(): Int {
        var result = rgb
        result = 31 * result + (code?.hashCode() ?: 0)
        result = 31 * result + isCodeStringifiable.hashCode()
        result = 31 * result + isCustom.hashCode()
        return result
    }

    override fun toString(): String {
        if (!isCustom) {
            name?.let { name -> return name }
        }

        return buildString {
            append("TextColor(")
            append(hex)
            if (code != null) {
                append(", fallback=")
                append(name ?: code)
                if (!isCodeStringifiable) {
                    append(" (components only)")
                }
            }

            append(")")
        }
    }
}
