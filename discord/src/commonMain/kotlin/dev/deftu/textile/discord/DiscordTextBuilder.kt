package dev.deftu.textile.discord

import dev.deftu.textile.AbstractTextBuilder
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmOverloads

/**
 * Builds text with Discord styles and content.
 *
 * `bold()` styles the whole block, `bold("text")` adds bold text, and `bold { }` adds a bold block.
 * The other styles work the same way.
 */
public class DiscordTextBuilder @JvmOverloads public constructor(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<DiscordTextBuilder>(content, style) {
    override fun self(): DiscordTextBuilder {
        return this
    }

    override fun create(content: TextContent, style: TextStyle): DiscordTextBuilder {
        return DiscordTextBuilder(content, style)
    }

    @JvmOverloads
    public fun bold(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().bold(enabled))
    }

    public fun bold(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().bold())
    }

    public fun bold(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().bold(), block)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().italic(enabled))
    }

    public fun italic(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().italic())
    }

    public fun italic(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().italic(), block)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().underlined(enabled))
    }

    public fun underlined(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().underlined())
    }

    public fun underlined(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().underlined(), block)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().strikethrough(enabled))
    }

    public fun strikethrough(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().strikethrough())
    }

    public fun strikethrough(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().strikethrough(), block)
    }

    @JvmOverloads
    public fun spoiler(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().spoiler(enabled))
    }

    public fun spoiler(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().spoiler())
    }

    public fun spoiler(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().spoiler(), block)
    }

    @JvmOverloads
    public fun inlineCode(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().inlineCode(enabled))
    }

    public fun inlineCode(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().inlineCode())
    }

    public fun inlineCode(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().inlineCode(), block)
    }

    @JvmOverloads
    public fun quoteLine(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().quoteLine(enabled))
    }

    public fun quoteLine(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().quoteLine())
    }

    public fun quoteLine(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().quoteLine(), block)
    }

    @JvmOverloads
    public fun quoteBlock(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().quoteBlock(enabled))
    }

    public fun quoteBlock(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().quoteBlock())
    }

    public fun quoteBlock(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().quoteBlock(), block)
    }

    @JvmOverloads
    public fun subtext(enabled: Boolean = true): DiscordTextBuilder {
        return style(DiscordTextStyle().subtext(enabled))
    }

    public fun subtext(content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().subtext())
    }

    public fun subtext(block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().subtext(), block)
    }

    /** [level] goes from 1 to 3. */
    public fun heading(level: Int, content: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().heading(level))
    }

    public fun heading(level: Int, block: DiscordTextBuilder.() -> Unit): DiscordTextBuilder {
        return append(DiscordTextStyle().heading(level), block)
    }

    @JvmOverloads
    public fun codeBlock(content: String, language: String? = null): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().codeBlock(CodeBlock(language)))
    }

    public fun hyperlink(url: String): DiscordTextBuilder {
        return style(DiscordTextStyle().hyperlink(url))
    }

    public fun hyperlink(content: String, url: String): DiscordTextBuilder {
        return literal(content, DiscordTextStyle().hyperlink(url))
    }

    /** A link that shows its own address. */
    public fun url(url: String): DiscordTextBuilder {
        return markup(DiscordText.sanitizeUrl(url))
    }

    /** Adds Markdown that is written out as is. Never pass text from a user. */
    public fun markup(markup: String): DiscordTextBuilder {
        return of(DiscordMarkup(markup))
    }

    public fun user(id: Long): DiscordTextBuilder {
        return of(DiscordMarkup.user(id))
    }

    public fun user(id: String): DiscordTextBuilder {
        return of(DiscordMarkup.user(id))
    }

    public fun role(id: Long): DiscordTextBuilder {
        return of(DiscordMarkup.role(id))
    }

    public fun role(id: String): DiscordTextBuilder {
        return of(DiscordMarkup.role(id))
    }

    public fun channel(id: Long): DiscordTextBuilder {
        return of(DiscordMarkup.channel(id))
    }

    public fun channel(id: String): DiscordTextBuilder {
        return of(DiscordMarkup.channel(id))
    }

    public fun slashCommand(name: String, id: Long): DiscordTextBuilder {
        return of(DiscordMarkup.slashCommand(name, id))
    }

    public fun slashCommand(name: String, id: String): DiscordTextBuilder {
        return of(DiscordMarkup.slashCommand(name, id))
    }

    @JvmOverloads
    public fun emoji(name: String, id: Long, animated: Boolean = false): DiscordTextBuilder {
        return of(DiscordMarkup.emoji(name, id, animated))
    }

    @JvmOverloads
    public fun emoji(name: String, id: String, animated: Boolean = false): DiscordTextBuilder {
        return of(DiscordMarkup.emoji(name, id, animated))
    }

    /** A moment each reader sees in their own time zone. */
    @JvmOverloads
    public fun timestamp(
        epochSeconds: Long,
        format: TimestampFormat = TimestampFormat.SHORT_DATE_TIME
    ): DiscordTextBuilder {
        return of(DiscordMarkup.timestamp(epochSeconds, format))
    }
}
