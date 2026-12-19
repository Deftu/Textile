package dev.deftu.textile.ansi

import dev.deftu.textile.TextStyle
import dev.deftu.textile.render.StyleSyntax
import kotlin.jvm.JvmOverloads

public class AnsiSyntax @JvmOverloads public constructor(
    public val colorLevel: ColorLevel = ColorLevel.TRUECOLOR
) : StyleSyntax {
    private companion object {
        private val ORDER = mapOf(
            AnsiTextStyleProperties.HYPERLINK_KEY.id to 0,
            AnsiTextStyleProperties.FOREGROUND_KEY.id to 10,
            AnsiTextStyleProperties.BACKGROUND_KEY.id to 20,
            AnsiTextStyleProperties.BOLD_KEY.id to 30,
            AnsiTextStyleProperties.DIM_KEY.id to 31,
            AnsiTextStyleProperties.ITALIC_KEY.id to 40,
            AnsiTextStyleProperties.UNDERLINED_KEY.id to 50,
            AnsiTextStyleProperties.BLINKING_KEY.id to 60,
            AnsiTextStyleProperties.INVERSE_KEY.id to 70,
            AnsiTextStyleProperties.HIDDEN_KEY.id to 80,
            AnsiTextStyleProperties.STRIKETHROUGH_KEY.id to 90
        )
    }

    override fun handles(key: TextStyle.PropertyKey<*>): Boolean {
        return key.namespace == AnsiTextStyleProperties.NAMESPACE
    }

    override fun order(key: TextStyle.PropertyKey<*>): Int {
        return ORDER[key.id] ?: 1000
    }

    override fun open(property: TextStyle.Property<*>): String? {
        if (colorLevel == ColorLevel.NONE) {
            return null
        }

        return when (property.key) {
            AnsiTextStyleProperties.FOREGROUND_KEY -> (property.value as? Int)?.let { rgb -> AnsiColors.code(rgb, colorLevel, foreground = true) }
            AnsiTextStyleProperties.BACKGROUND_KEY -> (property.value as? Int)?.let { rgb -> AnsiColors.code(rgb, colorLevel, foreground = false) }
            AnsiTextStyleProperties.BOLD_KEY -> attribute(property, 1)
            AnsiTextStyleProperties.DIM_KEY -> attribute(property, 2)
            AnsiTextStyleProperties.ITALIC_KEY -> attribute(property, 3)
            AnsiTextStyleProperties.UNDERLINED_KEY -> attribute(property, 4)
            AnsiTextStyleProperties.BLINKING_KEY -> attribute(property, 5)
            AnsiTextStyleProperties.INVERSE_KEY -> attribute(property, 7)
            AnsiTextStyleProperties.HIDDEN_KEY -> attribute(property, 8)
            AnsiTextStyleProperties.STRIKETHROUGH_KEY -> attribute(property, 9)
            AnsiTextStyleProperties.HYPERLINK_KEY -> (property.value as? String)?.let(::hyperlink)
            else -> null
        }
    }

    override fun close(property: TextStyle.Property<*>): String? {
        if (colorLevel == ColorLevel.NONE) {
            return null
        }

        return when (property.key) {
            AnsiTextStyleProperties.FOREGROUND_KEY -> AnsiText.sgr(39)
            AnsiTextStyleProperties.BACKGROUND_KEY -> AnsiText.sgr(49)
            AnsiTextStyleProperties.BOLD_KEY -> attribute(property, 22)
            AnsiTextStyleProperties.DIM_KEY -> attribute(property, 22)
            AnsiTextStyleProperties.ITALIC_KEY -> attribute(property, 23)
            AnsiTextStyleProperties.UNDERLINED_KEY -> attribute(property, 24)
            AnsiTextStyleProperties.BLINKING_KEY -> attribute(property, 25)
            AnsiTextStyleProperties.INVERSE_KEY -> attribute(property, 27)
            AnsiTextStyleProperties.HIDDEN_KEY -> attribute(property, 28)
            AnsiTextStyleProperties.STRIKETHROUGH_KEY -> attribute(property, 29)
            AnsiTextStyleProperties.HYPERLINK_KEY -> hyperlink("")
            else -> null
        }
    }

    override fun interrupts(
        closing: TextStyle.Property<*>,
        other: TextStyle.Property<*>,
        isInside: Boolean
    ): Boolean {
        // Bold and dim share SGR 22 as their off code.
        return (closing.key == AnsiTextStyleProperties.BOLD_KEY && other.key == AnsiTextStyleProperties.DIM_KEY) ||
            (closing.key == AnsiTextStyleProperties.DIM_KEY && other.key == AnsiTextStyleProperties.BOLD_KEY)
    }

    override fun escape(content: String, style: TextStyle): String {
        return AnsiText.sanitize(content)
    }

    private fun attribute(property: TextStyle.Property<*>, code: Int): String? {
        return if (property.value == true) AnsiText.sgr(code) else null
    }

    private fun hyperlink(url: String): String {
        return "${AnsiText.ESC}]8;;${AnsiText.sanitizeUrl(url)}${AnsiText.ESC}\\"
    }
}
