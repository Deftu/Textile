package dev.deftu.textile.minecraft

import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.render.TextRenderer
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads

/**
 * Renders text with `§` codes. Click and hover events have no legacy form and are dropped.
 *
 * No code turns off a single attribute, and a colour code clears all of them. Removing one or
 * changing colour therefore starts the style over.
 */
public class LegacyTextRenderer @JvmOverloads public constructor(
    /**
     * Writes custom colours as `§x§r§r§g§g§b§b`. When off, they become the nearest built-in colour.
     * `null` decides by what the running Minecraft version supports.
     */
    public val hexColors: Boolean? = null,
    /** Legacy text has no escape character, so removing `§` is the only way to stop content styling itself. */
    public val stripSectionSigns: Boolean = true,
    /** Ends every run with `§r`, so that text put after it starts clean. */
    public val resetEachRun: Boolean = false
) : TextRenderer {
    public companion object {
        @JvmField
        public val DEFAULT: LegacyTextRenderer = LegacyTextRenderer()

        private val ATTRIBUTE_KEYS = listOf(
            MCTextStyleProperties.OBFUSCATED_KEY,
            MCTextStyleProperties.BOLD_KEY,
            MCTextStyleProperties.STRIKETHROUGH_KEY,
            MCTextStyleProperties.UNDERLINED_KEY,
            MCTextStyleProperties.ITALIC_KEY
        )

        private val ATTRIBUTE_CODES = listOf(
            FormattingCodes.OBFUSCATED,
            FormattingCodes.BOLD,
            FormattingCodes.STRIKETHROUGH,
            FormattingCodes.UNDERLINED,
            FormattingCodes.ITALIC
        )
    }

    override fun render(text: Text): String {
        val builder = StringBuilder()
        var currentColor: TextColor? = null
        var currentAttributes = 0

        text.forEachRun { run ->
            val color = run.style.valueOf(MCTextStyleProperties.COLOR_KEY)
            val attributes = attributesOf(run.style)

            if (color != currentColor || (currentAttributes and attributes.inv()) != 0) {
                builder.append(if (color != null) colorCode(color) else FormattingCodes.RESET)
                currentAttributes = 0
            }

            appendAttributes(builder, attributes and currentAttributes.inv())
            currentColor = color
            currentAttributes = attributes
            appendContent(builder, run.content)
            if (resetEachRun) {
                builder.append(FormattingCodes.RESET)
                currentColor = null
                currentAttributes = 0
            }
        }

        return builder.toString()
    }

    /** One bit per entry of [ATTRIBUTE_KEYS]. */
    private fun attributesOf(style: TextStyle): Int {
        if (style.isEmpty()) {
            return 0
        }

        var attributes = 0
        for (index in ATTRIBUTE_KEYS.indices) {
            if (style.valueOf(ATTRIBUTE_KEYS[index]) == true) {
                attributes = attributes or (1 shl index)
            }
        }

        return attributes
    }

    private fun appendAttributes(builder: StringBuilder, attributes: Int) {
        for (index in ATTRIBUTE_CODES.indices) {
            if (attributes and (1 shl index) != 0) {
                builder.append(ATTRIBUTE_CODES[index])
            }
        }
    }

    private fun colorCode(color: TextColor): String {
        color.formattingString?.let { code -> return code }

        if (hexColors ?: MinecraftPlatform.current.hasHexColors) {
            return FormattingCodes.hexCode(color.rgb)
        }

        return TextColors.nearestPreset(color.rgb).formattingString ?: FormattingCodes.WHITE
    }

    private fun appendContent(builder: StringBuilder, content: String) {
        if (!stripSectionSigns || FormattingCodes.COLOR_CHAR !in content) {
            builder.append(content)
            return
        }

        for (character in content) {
            if (character != FormattingCodes.COLOR_CHAR) {
                builder.append(character)
            }
        }
    }
}
