package dev.deftu.textile.minecraft

/**
 * Splits text at its `§` codes.
 *
 * @param resetStyle what `§r` goes back to.
 * @param colorStyle what a colour code starts from, since it clears bold and the rest.
 */
internal class FormattingCodeReader(
    private val resetStyle: MCTextStyle,
    private val colorStyle: MCTextStyle
) {
    private companion object {
        private const val HEX_CODE_LENGTH = 14
    }

    fun read(input: String, emit: (String, MCTextStyle) -> Unit) {
        var style = resetStyle
        val builder = StringBuilder()

        fun flush() {
            if (builder.isNotEmpty()) {
                emit(builder.toString(), style)
                builder.setLength(0)
            }
        }

        var index = 0
        while (index < input.length) {
            val character = input[index]
            if (character != FormattingCodes.COLOR_CHAR || index + 1 >= input.length) {
                builder.append(character)
                index++
                continue
            }

            flush()
            val code = input[index + 1]
            val hex = if (code == 'x' || code == 'X') readHexColor(input, index) else null
            if (hex != null) {
                style = colorStyle.color(hex)
                index += HEX_CODE_LENGTH
                continue
            }

            val color = FormattingCodes.codeToColor(code)
            style = when {
                color != null -> colorStyle.color(color)
                code == 'r' || code == 'R' -> resetStyle
                else -> FormattingCodes.applyCode(code, style)
            }
            index += 2
        }

        flush()
    }

    /** The colour of the `§x§r§r§g§g§b§b` sequence at [start], or `null` if there is none. */
    private fun readHexColor(input: String, start: Int): Int? {
        if (start + HEX_CODE_LENGTH > input.length) {
            return null
        }

        var rgb = 0
        for (index in start + 2 until start + HEX_CODE_LENGTH step 2) {
            val digit = input[index + 1].digitToIntOrNull(16)
            if (input[index] != FormattingCodes.COLOR_CHAR || digit == null) {
                return null
            }

            rgb = (rgb shl 4) or digit
        }

        return rgb
    }
}
