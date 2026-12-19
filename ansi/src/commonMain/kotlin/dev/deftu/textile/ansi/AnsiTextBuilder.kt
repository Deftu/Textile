package dev.deftu.textile.ansi

import dev.deftu.textile.AbstractTextBuilder
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmOverloads

/**
 * Builds text with terminal styles and content.
 *
 * `bold()` styles the whole block, `bold("text")` adds bold text, and `bold { }` adds a bold block.
 * The other styles work the same way.
 */
public class AnsiTextBuilder @JvmOverloads public constructor(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<AnsiTextBuilder>(content, style) {
    override fun self(): AnsiTextBuilder {
        return this
    }

    override fun create(content: TextContent, style: TextStyle): AnsiTextBuilder {
        return AnsiTextBuilder(content, style)
    }

    @JvmOverloads
    public fun bold(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().bold(enabled))
    }

    public fun bold(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().bold())
    }

    public fun bold(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().bold(), block)
    }

    @JvmOverloads
    public fun dim(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().dim(enabled))
    }

    public fun dim(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().dim())
    }

    public fun dim(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().dim(), block)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().italic(enabled))
    }

    public fun italic(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().italic())
    }

    public fun italic(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().italic(), block)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().underlined(enabled))
    }

    public fun underlined(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().underlined())
    }

    public fun underlined(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().underlined(), block)
    }

    @JvmOverloads
    public fun blinking(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().blinking(enabled))
    }

    public fun blinking(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().blinking())
    }

    public fun blinking(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().blinking(), block)
    }

    @JvmOverloads
    public fun inverse(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().inverse(enabled))
    }

    public fun inverse(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().inverse())
    }

    public fun inverse(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().inverse(), block)
    }

    @JvmOverloads
    public fun hidden(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().hidden(enabled))
    }

    public fun hidden(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().hidden())
    }

    public fun hidden(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().hidden(), block)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean = true): AnsiTextBuilder {
        return style(AnsiTextStyle().strikethrough(enabled))
    }

    public fun strikethrough(content: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().strikethrough())
    }

    public fun strikethrough(block: AnsiTextBuilder.() -> Unit): AnsiTextBuilder {
        return append(AnsiTextStyle().strikethrough(), block)
    }

    public fun foreground(rgb: Int): AnsiTextBuilder {
        return style(AnsiTextStyle().foreground(rgb))
    }

    public fun background(rgb: Int): AnsiTextBuilder {
        return style(AnsiTextStyle().background(rgb))
    }

    public fun hyperlink(url: String): AnsiTextBuilder {
        return style(AnsiTextStyle().hyperlink(url))
    }

    public fun hyperlink(content: String, url: String): AnsiTextBuilder {
        return literal(content, AnsiTextStyle().hyperlink(url))
    }
}
