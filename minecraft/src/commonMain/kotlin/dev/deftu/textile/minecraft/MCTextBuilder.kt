package dev.deftu.textile.minecraft

import dev.deftu.textile.AbstractTextBuilder
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmOverloads

/**
 * Builds text with Minecraft styles and content.
 *
 * `bold()` styles the whole block, `bold("text")` adds bold text, and `bold { }` adds a bold block.
 * The other styles work the same way. Colours and events always apply to the whole block.
 */
public class MCTextBuilder @JvmOverloads public constructor(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<MCTextBuilder>(content, style) {
    override fun self(): MCTextBuilder {
        return this
    }

    override fun create(content: TextContent, style: TextStyle): MCTextBuilder {
        return MCTextBuilder(content, style)
    }

    @JvmOverloads
    public fun bold(enabled: Boolean = true): MCTextBuilder {
        return style(MCTextStyle().bold(enabled))
    }

    public fun bold(content: String): MCTextBuilder {
        return literal(content, MCTextStyle().bold())
    }

    public fun bold(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return append(MCTextStyle().bold(), block)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean = true): MCTextBuilder {
        return style(MCTextStyle().italic(enabled))
    }

    public fun italic(content: String): MCTextBuilder {
        return literal(content, MCTextStyle().italic())
    }

    public fun italic(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return append(MCTextStyle().italic(), block)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean = true): MCTextBuilder {
        return style(MCTextStyle().underlined(enabled))
    }

    public fun underlined(content: String): MCTextBuilder {
        return literal(content, MCTextStyle().underlined())
    }

    public fun underlined(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return append(MCTextStyle().underlined(), block)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean = true): MCTextBuilder {
        return style(MCTextStyle().strikethrough(enabled))
    }

    public fun strikethrough(content: String): MCTextBuilder {
        return literal(content, MCTextStyle().strikethrough())
    }

    public fun strikethrough(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return append(MCTextStyle().strikethrough(), block)
    }

    @JvmOverloads
    public fun obfuscated(enabled: Boolean = true): MCTextBuilder {
        return style(MCTextStyle().obfuscated(enabled))
    }

    public fun obfuscated(content: String): MCTextBuilder {
        return literal(content, MCTextStyle().obfuscated())
    }

    public fun obfuscated(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return append(MCTextStyle().obfuscated(), block)
    }

    public fun color(color: TextColor): MCTextBuilder {
        return style(MCTextStyle().color(color))
    }

    /** [rgb] is `0xRRGGBB`. */
    public fun color(rgb: Int): MCTextBuilder {
        return style(MCTextStyle().color(rgb))
    }

    public fun literal(content: String, color: TextColor): MCTextBuilder {
        return literal(content, MCTextStyle().color(color))
    }

    public fun clickEvent(clickEvent: ClickEvent): MCTextBuilder {
        return style(MCTextStyle().clickEvent(clickEvent))
    }

    public fun openUrl(url: String): MCTextBuilder {
        return style(MCTextStyle().openUrl(url))
    }

    public fun runCommand(command: String): MCTextBuilder {
        return style(MCTextStyle().runCommand(command))
    }

    public fun suggestCommand(command: String): MCTextBuilder {
        return style(MCTextStyle().suggestCommand(command))
    }

    public fun copyToClipboard(value: String): MCTextBuilder {
        return style(MCTextStyle().copyToClipboard(value))
    }

    public fun hoverEvent(hoverEvent: HoverEvent): MCTextBuilder {
        return style(MCTextStyle().hoverEvent(hoverEvent))
    }

    public fun hover(text: Text): MCTextBuilder {
        return style(MCTextStyle().hover(text))
    }

    public fun hover(text: String): MCTextBuilder {
        return style(MCTextStyle().hover(text))
    }

    public fun hover(block: MCTextBuilder.() -> Unit): MCTextBuilder {
        return hover(MCText(block = block))
    }

    /** Put into the chat box when the text is shift-clicked. */
    public fun insertion(insertion: String): MCTextBuilder {
        return style(MCTextStyle().insertion(insertion))
    }

    /** [font] is an identifier, such as `minecraft:uniform`. 1.8.9 has no fonts and ignores it. */
    public fun font(font: String): MCTextBuilder {
        return style(MCTextStyle().font(font))
    }

    /** [argb] is `0xAARRGGBB`, and `0` removes the shadow. Ignored before Minecraft 1.21.4. */
    public fun shadowColor(argb: Int): MCTextBuilder {
        return style(MCTextStyle().shadowColor(argb))
    }

    public fun translatable(key: String, vararg replacements: Any): MCTextBuilder {
        return append(MCText.translatable(key, *replacements))
    }

    public fun translatableWithFallback(key: String, fallback: String?, vararg replacements: Any): MCTextBuilder {
        return append(MCText.translatableWithFallback(key, fallback, *replacements))
    }

    public fun keybind(key: String): MCTextBuilder {
        return append(MCText.keybind(key))
    }

    public fun score(holder: String, objective: String): MCTextBuilder {
        return append(MCText.score(holder, objective))
    }

    @JvmOverloads
    public fun selector(pattern: String, separator: Text? = null): MCTextBuilder {
        return append(MCText.selector(pattern, separator))
    }
}
