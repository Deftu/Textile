package dev.deftu.textile.discord

import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

public object DiscordTextStyleProperties {
    public const val NAMESPACE: String = "discord"

    @JvmField public val BOLD_KEY: TextStyle.PropertyKey<Boolean> = key("bold")
    @JvmField public val ITALIC_KEY: TextStyle.PropertyKey<Boolean> = key("italic")
    @JvmField public val UNDERLINED_KEY: TextStyle.PropertyKey<Boolean> = key("underlined")
    @JvmField public val STRIKETHROUGH_KEY: TextStyle.PropertyKey<Boolean> = key("strikethrough")
    @JvmField public val SPOILER_KEY: TextStyle.PropertyKey<Boolean> = key("spoiler")
    @JvmField public val INLINE_CODE_KEY: TextStyle.PropertyKey<Boolean> = key("inline_code")
    @JvmField public val QUOTE_LINE_KEY: TextStyle.PropertyKey<Boolean> = key("quote_line")
    @JvmField public val QUOTE_BLOCK_KEY: TextStyle.PropertyKey<Boolean> = key("quote_block")
    @JvmField public val SUBTEXT_KEY: TextStyle.PropertyKey<Boolean> = key("subtext")
    @JvmField public val HEADING_KEY: TextStyle.PropertyKey<Int> = key("heading")
    @JvmField public val CODE_BLOCK_KEY: TextStyle.PropertyKey<CodeBlock> = key("code_block")
    @JvmField public val HYPERLINK_KEY: TextStyle.PropertyKey<String> = key("hyperlink")

    /** Marks content that already is Discord markup, such as a mention, and must not be escaped. */
    @JvmField public val MARKUP_KEY: TextStyle.PropertyKey<Boolean> = key("markup")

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
    public fun spoiler(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(SPOILER_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun inlineCode(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(INLINE_CODE_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun quoteLine(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(QUOTE_LINE_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun quoteBlock(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(QUOTE_BLOCK_KEY, enabled)
    }

    @JvmStatic
    @JvmOverloads
    public fun subtext(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(SUBTEXT_KEY, enabled)
    }

    /** [level] goes from 1 to 3. */
    @JvmStatic
    public fun heading(level: Int): TextStyle.Property<Int> {
        require(level in 1..3) { "Discord has heading levels 1 to 3, got $level" }
        return TextStyle.Property(HEADING_KEY, level)
    }

    @JvmStatic
    public fun codeBlock(codeBlock: CodeBlock): TextStyle.Property<CodeBlock> {
        return TextStyle.Property(CODE_BLOCK_KEY, codeBlock)
    }

    @JvmStatic
    public fun hyperlink(hyperlink: String): TextStyle.Property<String> {
        return TextStyle.Property(HYPERLINK_KEY, hyperlink)
    }

    private fun <T> key(name: String): TextStyle.PropertyKey<T> {
        return TextStyle.PropertyKey(NAMESPACE, name)
    }
}
