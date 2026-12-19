package dev.deftu.textile.minecraft

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** Builds Minecraft text, and reads and writes `§` codes. */
public object MCText {
    public operator fun invoke(baseStyle: TextStyle = TextStyle.EMPTY, block: MCTextBuilder.() -> Unit): MutableText {
        return MCTextBuilder(style = baseStyle).apply(block).build()
    }

    public operator fun invoke(baseStyle: TextStyleBuilder, block: MCTextBuilder.() -> Unit): MutableText {
        return invoke(baseStyle.build(), block)
    }

    @JvmStatic
    public fun empty(): MutableText {
        return Text.empty()
    }

    @JvmStatic
    public fun literal(content: String): MutableText {
        return Text.literal(content)
    }

    @JvmStatic
    public fun literal(content: String, style: TextStyle): MutableText {
        return Text.literal(content, style)
    }

    @JvmStatic
    public fun literal(content: String, style: MCTextStyle): MutableText {
        return Text.literal(content, style)
    }

    @JvmStatic
    public fun literal(content: String, color: TextColor): MutableText {
        return Text.literal(content, MCTextStyle().color(color))
    }

    @JvmStatic
    public fun translatable(key: String, vararg replacements: Any): MutableText {
        return Text.of(TranslatableTextContent(key, replacements))
    }

    @JvmStatic
    public fun translatable(key: String, style: TextStyle, vararg replacements: Any): MutableText {
        return Text.of(TranslatableTextContent(key, replacements), style)
    }

    /**
     * Not an overload of [translatable], which would silently take a string replacement as the
     * fallback.
     */
    @JvmStatic
    public fun translatableWithFallback(key: String, fallback: String?, vararg replacements: Any): MutableText {
        return Text.of(TranslatableTextContent(key, fallback, replacements))
    }

    @JvmStatic
    public fun translatableWithFallback(
        key: String,
        fallback: String?,
        style: TextStyle,
        vararg replacements: Any
    ): MutableText {
        return Text.of(TranslatableTextContent(key, fallback, replacements), style)
    }

    @JvmStatic
    public fun keybind(key: String): MutableText {
        return Text.of(KeybindTextContent(key))
    }

    @JvmStatic
    public fun keybind(key: String, style: TextStyle): MutableText {
        return Text.of(KeybindTextContent(key), style)
    }

    @JvmStatic
    public fun score(holder: String, objective: String): MutableText {
        return Text.of(ScoreTextContent(holder, objective))
    }

    @JvmStatic
    public fun score(holder: String, objective: String, style: TextStyle): MutableText {
        return Text.of(ScoreTextContent(holder, objective), style)
    }

    @JvmStatic
    @JvmOverloads
    public fun selector(pattern: String, separator: Text? = null): MutableText {
        return Text.of(SelectorTextContent(pattern, separator))
    }

    @JvmStatic
    @JvmOverloads
    public fun render(text: Text, renderer: LegacyTextRenderer = LegacyTextRenderer.DEFAULT): String {
        return renderer.render(text)
    }

    /**
     * Reads `§` codes. Only for text that may control its own formatting; run anything untrusted
     * through [FormattingCodes.strip] first.
     */
    @JvmStatic
    @JvmOverloads
    public fun parse(input: String, baseStyle: MCTextStyle = MCTextStyle()): Text {
        val root = Text.empty()
        FormattingCodeReader(baseStyle, baseStyle.withoutFormatting()).read(input) { content, style ->
            root.append(Text.literal(content, style.build()))
        }

        return root
    }

    /**
     * Turns the `§` codes inside the nodes of [text] into styles, as Minecraft does when it draws.
     * A code lasts until the end of its node.
     *
     * If there are no codes, the result is [text] itself.
     */
    @JvmStatic
    public fun expandCodes(text: Text): Text {
        val hasCodes = text.findNode(FormattingCodeExpander::hasCodes) != null
        return if (hasCodes) FormattingCodeExpander.expand(text, TextStyle.EMPTY, 0) else text
    }
}
