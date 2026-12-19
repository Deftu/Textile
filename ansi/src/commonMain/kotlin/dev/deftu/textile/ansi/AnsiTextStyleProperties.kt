package dev.deftu.textile.ansi

import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

public object AnsiTextStyleProperties {
    public const val NAMESPACE: String = "ansi"

    @JvmField public val BOLD_KEY: TextStyle.PropertyKey<Boolean> = key("bold")
    @JvmField public val DIM_KEY: TextStyle.PropertyKey<Boolean> = key("dim")
    @JvmField public val ITALIC_KEY: TextStyle.PropertyKey<Boolean> = key("italic")
    @JvmField public val UNDERLINED_KEY: TextStyle.PropertyKey<Boolean> = key("underlined")
    @JvmField public val BLINKING_KEY: TextStyle.PropertyKey<Boolean> = key("blinking")
    @JvmField public val INVERSE_KEY: TextStyle.PropertyKey<Boolean> = key("inverse")
    @JvmField public val HIDDEN_KEY: TextStyle.PropertyKey<Boolean> = key("hidden")
    @JvmField public val STRIKETHROUGH_KEY: TextStyle.PropertyKey<Boolean> = key("strikethrough")
    @JvmField public val FOREGROUND_KEY: TextStyle.PropertyKey<Int> = key("foreground")
    @JvmField public val BACKGROUND_KEY: TextStyle.PropertyKey<Int> = key("background")
    @JvmField public val HYPERLINK_KEY: TextStyle.PropertyKey<String> = key("hyperlink")

    @JvmStatic
    @JvmOverloads
    public fun bold(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(BOLD_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun dim(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(DIM_KEY, enabled)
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
    public fun blinking(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(BLINKING_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun inverse(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(INVERSE_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun hidden(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(HIDDEN_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun strikethrough(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(STRIKETHROUGH_KEY, enabled)
    }

    @JvmStatic
    public fun foreground(foreground: Int): TextStyle.Property<Int> {
        return TextStyle.Property(FOREGROUND_KEY, foreground)
    }

    @JvmStatic
    public fun background(background: Int): TextStyle.Property<Int> {
        return TextStyle.Property(BACKGROUND_KEY, background)
    }

    @JvmStatic
    public fun hyperlink(hyperlink: String): TextStyle.Property<String> {
        return TextStyle.Property(HYPERLINK_KEY, hyperlink)
    }

    private fun <T> key(name: String): TextStyle.PropertyKey<T> {
        return TextStyle.PropertyKey(NAMESPACE, name)
    }
}
