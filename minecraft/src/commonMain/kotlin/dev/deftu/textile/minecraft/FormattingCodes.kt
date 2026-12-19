package dev.deftu.textile.minecraft

import kotlin.jvm.JvmStatic

public object FormattingCodes {
    public const val COLOR_CHAR: Char = '\u00A7'

    public const val BLACK: String = "${COLOR_CHAR}0"
    public const val DARK_BLUE: String = "${COLOR_CHAR}1"
    public const val DARK_GREEN: String = "${COLOR_CHAR}2"
    public const val DARK_AQUA: String = "${COLOR_CHAR}3"
    public const val DARK_RED: String = "${COLOR_CHAR}4"
    public const val DARK_PURPLE: String = "${COLOR_CHAR}5"
    public const val GOLD: String = "${COLOR_CHAR}6"
    public const val GRAY: String = "${COLOR_CHAR}7"
    public const val DARK_GRAY: String = "${COLOR_CHAR}8"
    public const val BLUE: String = "${COLOR_CHAR}9"
    public const val GREEN: String = "${COLOR_CHAR}a"
    public const val AQUA: String = "${COLOR_CHAR}b"
    public const val RED: String = "${COLOR_CHAR}c"
    public const val LIGHT_PURPLE: String = "${COLOR_CHAR}d"
    public const val YELLOW: String = "${COLOR_CHAR}e"
    public const val WHITE: String = "${COLOR_CHAR}f"
    public const val OBFUSCATED: String = "${COLOR_CHAR}k"
    public const val BOLD: String = "${COLOR_CHAR}l"
    public const val STRIKETHROUGH: String = "${COLOR_CHAR}m"
    public const val UNDERLINED: String = "${COLOR_CHAR}n"
    public const val ITALIC: String = "${COLOR_CHAR}o"
    public const val RESET: String = "${COLOR_CHAR}r"

    /** Starts a hex colour, written as `§x§r§r§g§g§b§b`. */
    public const val HEX: String = "${COLOR_CHAR}x"

    public val COLOR_CODE_PATTERN: Regex = "${COLOR_CHAR}[0-9a-fk-orx]".toRegex(RegexOption.IGNORE_CASE)

    public val HEX_CODE_PATTERN: Regex =
        "${COLOR_CHAR}x(?:${COLOR_CHAR}[0-9a-f]){6}".toRegex(RegexOption.IGNORE_CASE)

    @JvmStatic
    public fun codeToColor(code: Char): TextColor? {
        return when (code.lowercaseChar()) {
            '0' -> TextColors.BLACK
            '1' -> TextColors.DARK_BLUE
            '2' -> TextColors.DARK_GREEN
            '3' -> TextColors.DARK_AQUA
            '4' -> TextColors.DARK_RED
            '5' -> TextColors.DARK_PURPLE
            '6' -> TextColors.GOLD
            '7' -> TextColors.GRAY
            '8' -> TextColors.DARK_GRAY
            '9' -> TextColors.BLUE
            'a' -> TextColors.GREEN
            'b' -> TextColors.AQUA
            'c' -> TextColors.RED
            'd' -> TextColors.LIGHT_PURPLE
            'e' -> TextColors.YELLOW
            'f' -> TextColors.WHITE
            else -> null
        }
    }

    @JvmStatic
    public fun codeToColor(code: String): TextColor? {
        if (code.length != 2 || code[0] != COLOR_CHAR) {
            return null
        }

        return codeToColor(code[1])
    }

    @JvmStatic
    public fun hexCode(rgb: Int): String {
        val digits = (rgb and 0xFFFFFF).toString(16).padStart(6, '0')
        return buildString(HEX.length + digits.length * 2) {
            append(HEX)
            for (digit in digits) {
                append(COLOR_CHAR)
                append(digit)
            }
        }
    }

    /** A colour code also clears bold and the rest, as it does in Minecraft. Events and fonts stay. */
    @JvmStatic
    public fun applyCode(code: Char, style: MCTextStyle): MCTextStyle {
        val normalized = code.lowercaseChar()
        codeToColor(normalized)?.let { color -> return style.withoutFormatting().color(color) }

        return when (normalized) {
            'k' -> style.obfuscated()
            'l' -> style.bold()
            'm' -> style.strikethrough()
            'n' -> style.underlined()
            'o' -> style.italic()
            'r' -> style.withoutFormatting()
            else -> style
        }
    }

    @JvmStatic
    public fun applyCode(input: String, style: MCTextStyle): MCTextStyle {
        if (input.length != 2 || input[0] != COLOR_CHAR) {
            return style
        }

        return applyCode(input[1], style)
    }

    @JvmStatic
    public fun strip(text: String): String {
        if (COLOR_CHAR !in text) {
            return text
        }

        return COLOR_CODE_PATTERN.replace(HEX_CODE_PATTERN.replace(text, ""), "")
    }

    /** Keeps the attribute codes. */
    @JvmStatic
    public fun stripColor(text: String): String {
        if (COLOR_CHAR !in text) {
            return text
        }

        return COLOR_CODE_PATTERN.replace(HEX_CODE_PATTERN.replace(text, "")) { match ->
            val code = match.value[1].lowercaseChar()
            if (code in '0'..'9' || code in 'a'..'f') "" else match.value
        }
    }

    /** Keeps the colour codes. */
    @JvmStatic
    public fun stripFormatting(text: String): String {
        if (COLOR_CHAR !in text) {
            return text
        }

        return COLOR_CODE_PATTERN.replace(text) { match ->
            val code = match.value[1].lowercaseChar()
            if (code in "klmnor") "" else match.value
        }
    }

    /**
     * Turns codes written with [altColorChar], such as `&c`, into `§` codes. Doubling the character
     * escapes it.
     */
    @JvmStatic
    public fun translateAlternateColorCodes(altColorChar: Char, textToTranslate: String): String {
        val characters = textToTranslate.toCharArray()
        val builder = StringBuilder(characters.size)

        var index = 0
        while (index < characters.size) {
            val character = characters[index]
            if (character != altColorChar || index == characters.size - 1) {
                builder.append(character)
                index++
                continue
            }

            val next = characters[index + 1]
            when {
                next == altColorChar -> {
                    builder.append(altColorChar)
                    index += 2
                }

                "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx".indexOf(next) > -1 -> {
                    builder.append(COLOR_CHAR).append(next.lowercaseChar())
                    index += 2
                }

                else -> {
                    builder.append(character)
                    index++
                }
            }
        }

        return builder.toString()
    }
}
