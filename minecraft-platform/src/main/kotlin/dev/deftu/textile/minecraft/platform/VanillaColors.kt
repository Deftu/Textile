package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.TextColor
import dev.deftu.textile.minecraft.TextColors
import net.minecraft.ChatFormatting

//? if >=1.20
import net.minecraft.network.chat.TextColor as VanillaTextColor

public object VanillaColors {
    private val FORMATTINGS: Map<Char?, ChatFormatting> = ChatFormatting.values().associateBy(::codeOf)

    //? if >=1.20 {
    @JvmStatic
    public fun wrap(color: VanillaTextColor): TextColor {
        val rgb = color.value and 0xFFFFFF
        return TextColors.presetOrNull(rgb) ?: TextColor(rgb)
    }

    @JvmStatic
    public fun convert(color: TextColor): VanillaTextColor {
        val preset = if (color.isCustom) null else FORMATTINGS[color.code]
        return preset?.let(VanillaTextColor::fromLegacyFormat) ?: VanillaTextColor.fromRgb(color.rgb)
    }
    //?}

    /** A formatting that is not a colour, such as `RESET`, becomes white and is kept as the fallback. */
    @JvmStatic
    public fun wrapFormatting(formatting: ChatFormatting): TextColor {
        val code = codeOf(formatting)
        return TextColors.PRESETS.firstOrNull { preset -> preset.code == code } ?: TextColor(TextColors.WHITE.rgb, code)
    }

    /** Falls back to the nearest built-in colour. */
    @JvmStatic
    public fun convertFormatting(color: TextColor): ChatFormatting {
        return FORMATTINGS[color.code] ?: FORMATTINGS.getValue(TextColors.nearestPreset(color.rgb).code)
    }

    // The only way to the code that every version has.
    private fun codeOf(formatting: ChatFormatting): Char? {
        return formatting.toString().getOrNull(1)
    }
}
