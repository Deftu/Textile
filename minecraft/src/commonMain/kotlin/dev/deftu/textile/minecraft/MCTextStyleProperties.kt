package dev.deftu.textile.minecraft

import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

public object MCTextStyleProperties {
    public const val NAMESPACE: String = "minecraft"

    @JvmField public val COLOR_KEY: TextStyle.PropertyKey<TextColor> = key("color")

    @JvmField public val OBFUSCATED_KEY: TextStyle.PropertyKey<Boolean> = key("obfuscated")

    @JvmField public val BOLD_KEY: TextStyle.PropertyKey<Boolean> = key("bold")

    @JvmField public val STRIKETHROUGH_KEY: TextStyle.PropertyKey<Boolean> = key("strikethrough")

    @JvmField public val UNDERLINED_KEY: TextStyle.PropertyKey<Boolean> = key("underlined")

    @JvmField public val ITALIC_KEY: TextStyle.PropertyKey<Boolean> = key("italic")

    @JvmField public val CLICK_EVENT_KEY: TextStyle.PropertyKey<ClickEvent> = key("click_event")

    @JvmField public val HOVER_EVENT_KEY: TextStyle.PropertyKey<HoverEvent> = key("hover_event")

    @JvmField public val INSERTION_KEY: TextStyle.PropertyKey<String> = key("insertion")

    @JvmField public val FONT_KEY: TextStyle.PropertyKey<String> = key("font")

    @JvmField public val SHADOW_COLOR_KEY: TextStyle.PropertyKey<Int> = key("shadow_color")

    @JvmStatic
    @JvmOverloads
    public fun bold(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(BOLD_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun italic(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(ITALIC_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun underlined(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(UNDERLINED_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun strikethrough(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(STRIKETHROUGH_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun obfuscated(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(OBFUSCATED_KEY, enabled)
    }

    @JvmStatic
    public fun color(color: TextColor): TextStyle.Property<TextColor> {
        return TextStyle.Property(COLOR_KEY, color)
    }

    @JvmStatic
    public fun clickEvent(clickEvent: ClickEvent): TextStyle.Property<ClickEvent> {
        return TextStyle.Property(CLICK_EVENT_KEY, clickEvent)
    }

    @JvmStatic
    public fun hoverEvent(hoverEvent: HoverEvent): TextStyle.Property<HoverEvent> {
        return TextStyle.Property(HOVER_EVENT_KEY, hoverEvent)
    }

    @JvmStatic
    public fun insertion(insertion: String): TextStyle.Property<String> {
        return TextStyle.Property(INSERTION_KEY, insertion)
    }

    /** [font] is an identifier, such as `minecraft:uniform`. */
    @JvmStatic
    public fun font(font: String): TextStyle.Property<String> {
        return TextStyle.Property(FONT_KEY, font)
    }

    /** [argb] is `0xAARRGGBB`. */
    @JvmStatic
    public fun shadowColor(argb: Int): TextStyle.Property<Int> {
        return TextStyle.Property(SHADOW_COLOR_KEY, argb)
    }

    private fun <T> key(name: String): TextStyle.PropertyKey<T> {
        return TextStyle.PropertyKey(NAMESPACE, name)
    }
}
