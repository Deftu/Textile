package dev.deftu.textile.minecraft

import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** `null` inherits from the surrounding text, `false` turns a style off. */
public data class MCTextStyle @JvmOverloads public constructor(
    public val isBold: Boolean? = null,
    public val isItalic: Boolean? = null,
    public val isUnderlined: Boolean? = null,
    public val isStrikethrough: Boolean? = null,
    public val isObfuscated: Boolean? = null,
    public val color: TextColor? = null,
    public val clickEvent: ClickEvent? = null,
    public val hoverEvent: HoverEvent? = null,
    /** Put into the chat box when the text is shift-clicked. */
    public val insertion: String? = null,
    /** An identifier, such as `minecraft:uniform`. 1.8.9 has no fonts and ignores it. */
    public val font: String? = null,
    /** `0xAARRGGBB`. Needs Minecraft 1.21.4 or newer, and is ignored on anything older. */
    public val shadowColor: Int? = null,
) : TextStyleBuilder {
    public companion object {
        @JvmStatic
        public fun from(style: TextStyle): MCTextStyle {
            return MCTextStyle(
                isBold = style.valueOf(MCTextStyleProperties.BOLD_KEY),
                isItalic = style.valueOf(MCTextStyleProperties.ITALIC_KEY),
                isUnderlined = style.valueOf(MCTextStyleProperties.UNDERLINED_KEY),
                isStrikethrough = style.valueOf(MCTextStyleProperties.STRIKETHROUGH_KEY),
                isObfuscated = style.valueOf(MCTextStyleProperties.OBFUSCATED_KEY),
                color = style.valueOf(MCTextStyleProperties.COLOR_KEY),
                clickEvent = style.valueOf(MCTextStyleProperties.CLICK_EVENT_KEY),
                hoverEvent = style.valueOf(MCTextStyleProperties.HOVER_EVENT_KEY),
                insertion = style.valueOf(MCTextStyleProperties.INSERTION_KEY),
                font = style.valueOf(MCTextStyleProperties.FONT_KEY),
                shadowColor = style.valueOf(MCTextStyleProperties.SHADOW_COLOR_KEY)
            )
        }
    }

    @JvmOverloads
    public fun bold(enabled: Boolean? = true): MCTextStyle {
        return copy(isBold = enabled)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean? = true): MCTextStyle {
        return copy(isItalic = enabled)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean? = true): MCTextStyle {
        return copy(isUnderlined = enabled)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean? = true): MCTextStyle {
        return copy(isStrikethrough = enabled)
    }

    @JvmOverloads
    public fun obfuscated(enabled: Boolean? = true): MCTextStyle {
        return copy(isObfuscated = enabled)
    }

    public fun color(color: TextColor?): MCTextStyle {
        return copy(color = color)
    }

    /** [rgb] is `0xRRGGBB`. */
    public fun color(rgb: Int): MCTextStyle {
        return color(TextColor(rgb))
    }

    public fun clickEvent(clickEvent: ClickEvent?): MCTextStyle {
        return copy(clickEvent = clickEvent)
    }

    public fun openUrl(url: String): MCTextStyle {
        return clickEvent(ClickEvent.OpenUrl(url))
    }

    public fun runCommand(command: String): MCTextStyle {
        return clickEvent(ClickEvent.RunCommand(command))
    }

    public fun suggestCommand(command: String): MCTextStyle {
        return clickEvent(ClickEvent.SuggestCommand(command))
    }

    public fun copyToClipboard(value: String): MCTextStyle {
        return clickEvent(ClickEvent.CopyToClipboard(value))
    }

    public fun hoverEvent(hoverEvent: HoverEvent?): MCTextStyle {
        return copy(hoverEvent = hoverEvent)
    }

    public fun hover(text: Text): MCTextStyle {
        return hoverEvent(HoverEvent.ShowText(text))
    }

    public fun hover(text: String): MCTextStyle {
        return hover(Text.literal(text))
    }

    public fun insertion(insertion: String?): MCTextStyle {
        return copy(insertion = insertion)
    }

    /** [font] is an identifier, such as `minecraft:uniform`. */
    public fun font(font: String?): MCTextStyle {
        return copy(font = font)
    }

    /** [argb] is `0xAARRGGBB`. `0` removes the shadow, and `null` keeps the normal one. */
    public fun shadowColor(argb: Int?): MCTextStyle {
        return copy(shadowColor = argb)
    }

    /** A copy without its colour, bold and the like. Events, insertion, font and shadow stay. */
    internal fun withoutFormatting(): MCTextStyle {
        return copy(
            isBold = null,
            isItalic = null,
            isUnderlined = null,
            isStrikethrough = null,
            isObfuscated = null,
            color = null
        )
    }

    override fun build(): TextStyle {
        val props = mutableListOf<TextStyle.Property<*>>()
        isBold?.let { value -> props.add(MCTextStyleProperties.bold(value)) }
        isItalic?.let { value -> props.add(MCTextStyleProperties.italic(value)) }
        isUnderlined?.let { value -> props.add(MCTextStyleProperties.underlined(value)) }
        isStrikethrough?.let { value -> props.add(MCTextStyleProperties.strikethrough(value)) }
        isObfuscated?.let { value -> props.add(MCTextStyleProperties.obfuscated(value)) }
        color?.let { value -> props.add(MCTextStyleProperties.color(value)) }
        clickEvent?.let { value -> props.add(MCTextStyleProperties.clickEvent(value)) }
        hoverEvent?.let { value -> props.add(MCTextStyleProperties.hoverEvent(value)) }
        insertion?.let { value -> props.add(MCTextStyleProperties.insertion(value)) }
        font?.let { value -> props.add(MCTextStyleProperties.font(value)) }
        shadowColor?.let { value -> props.add(MCTextStyleProperties.shadowColor(value)) }
        return TextStyle.of(props)
    }
}
