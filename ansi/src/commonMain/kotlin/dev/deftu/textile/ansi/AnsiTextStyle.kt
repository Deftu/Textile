package dev.deftu.textile.ansi

import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** `null` inherits from the surrounding text, `false` turns a style off. Colours are `0xRRGGBB`. */
public data class AnsiTextStyle @JvmOverloads public constructor(
    public val isBold: Boolean? = null,
    public val isDim: Boolean? = null,
    public val isItalic: Boolean? = null,
    public val isUnderlined: Boolean? = null,
    public val isBlinking: Boolean? = null,
    public val isInverse: Boolean? = null,
    public val isHidden: Boolean? = null,
    public val isStrikethrough: Boolean? = null,
    public val foreground: Int? = null,
    public val background: Int? = null,
    public val hyperlink: String? = null
) : TextStyleBuilder {
    public companion object {
        @JvmStatic
        public fun from(style: TextStyle): AnsiTextStyle {
            return AnsiTextStyle(
                isBold = style.valueOf(AnsiTextStyleProperties.BOLD_KEY),
                isDim = style.valueOf(AnsiTextStyleProperties.DIM_KEY),
                isItalic = style.valueOf(AnsiTextStyleProperties.ITALIC_KEY),
                isUnderlined = style.valueOf(AnsiTextStyleProperties.UNDERLINED_KEY),
                isBlinking = style.valueOf(AnsiTextStyleProperties.BLINKING_KEY),
                isInverse = style.valueOf(AnsiTextStyleProperties.INVERSE_KEY),
                isHidden = style.valueOf(AnsiTextStyleProperties.HIDDEN_KEY),
                isStrikethrough = style.valueOf(AnsiTextStyleProperties.STRIKETHROUGH_KEY),
                foreground = style.valueOf(AnsiTextStyleProperties.FOREGROUND_KEY),
                background = style.valueOf(AnsiTextStyleProperties.BACKGROUND_KEY),
                hyperlink = style.valueOf(AnsiTextStyleProperties.HYPERLINK_KEY)
            )
        }
    }

    @JvmOverloads
    public fun bold(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isBold = enabled)
    }

    @JvmOverloads
    public fun dim(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isDim = enabled)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isItalic = enabled)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isUnderlined = enabled)
    }

    @JvmOverloads
    public fun blinking(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isBlinking = enabled)
    }

    @JvmOverloads
    public fun inverse(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isInverse = enabled)
    }

    @JvmOverloads
    public fun hidden(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isHidden = enabled)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean? = true): AnsiTextStyle {
        return copy(isStrikethrough = enabled)
    }

    public fun foreground(foreground: Int?): AnsiTextStyle {
        return copy(foreground = foreground)
    }

    public fun background(background: Int?): AnsiTextStyle {
        return copy(background = background)
    }

    public fun hyperlink(hyperlink: String?): AnsiTextStyle {
        return copy(hyperlink = hyperlink)
    }

    override fun build(): TextStyle {
        val properties = mutableListOf<TextStyle.Property<*>>()
        isBold?.let { enabled -> properties.add(AnsiTextStyleProperties.bold(enabled)) }
        isDim?.let { enabled -> properties.add(AnsiTextStyleProperties.dim(enabled)) }
        isItalic?.let { enabled -> properties.add(AnsiTextStyleProperties.italic(enabled)) }
        isUnderlined?.let { enabled -> properties.add(AnsiTextStyleProperties.underlined(enabled)) }
        isBlinking?.let { enabled -> properties.add(AnsiTextStyleProperties.blinking(enabled)) }
        isInverse?.let { enabled -> properties.add(AnsiTextStyleProperties.inverse(enabled)) }
        isHidden?.let { enabled -> properties.add(AnsiTextStyleProperties.hidden(enabled)) }
        isStrikethrough?.let { enabled -> properties.add(AnsiTextStyleProperties.strikethrough(enabled)) }
        foreground?.let { value -> properties.add(AnsiTextStyleProperties.foreground(value)) }
        background?.let { value -> properties.add(AnsiTextStyleProperties.background(value)) }
        hyperlink?.let { value -> properties.add(AnsiTextStyleProperties.hyperlink(value)) }
        return TextStyle.of(properties)
    }
}
