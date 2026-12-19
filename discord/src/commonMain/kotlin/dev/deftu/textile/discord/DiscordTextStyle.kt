package dev.deftu.textile.discord

import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** `null` inherits from the surrounding text, `false` turns a style off. */
public data class DiscordTextStyle @JvmOverloads public constructor(
    public val isBold: Boolean? = null,
    public val isItalic: Boolean? = null,
    public val isUnderlined: Boolean? = null,
    public val isStrikethrough: Boolean? = null,
    public val isSpoiler: Boolean? = null,
    public val isInlineCode: Boolean? = null,
    public val isQuoteLine: Boolean? = null,
    public val isQuoteBlock: Boolean? = null,
    public val isSubtext: Boolean? = null,
    public val heading: Int? = null,
    public val codeBlock: CodeBlock? = null,
    public val hyperlink: String? = null
) : TextStyleBuilder {
    public companion object {
        @JvmStatic
        public fun from(style: TextStyle): DiscordTextStyle {
            return DiscordTextStyle(
                isBold = style.valueOf(DiscordTextStyleProperties.BOLD_KEY),
                isItalic = style.valueOf(DiscordTextStyleProperties.ITALIC_KEY),
                isUnderlined = style.valueOf(DiscordTextStyleProperties.UNDERLINED_KEY),
                isStrikethrough = style.valueOf(DiscordTextStyleProperties.STRIKETHROUGH_KEY),
                isSpoiler = style.valueOf(DiscordTextStyleProperties.SPOILER_KEY),
                isInlineCode = style.valueOf(DiscordTextStyleProperties.INLINE_CODE_KEY),
                isQuoteLine = style.valueOf(DiscordTextStyleProperties.QUOTE_LINE_KEY),
                isQuoteBlock = style.valueOf(DiscordTextStyleProperties.QUOTE_BLOCK_KEY),
                isSubtext = style.valueOf(DiscordTextStyleProperties.SUBTEXT_KEY),
                heading = style.valueOf(DiscordTextStyleProperties.HEADING_KEY),
                codeBlock = style.valueOf(DiscordTextStyleProperties.CODE_BLOCK_KEY),
                hyperlink = style.valueOf(DiscordTextStyleProperties.HYPERLINK_KEY)
            )
        }
    }

    @JvmOverloads
    public fun bold(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isBold = enabled)
    }

    @JvmOverloads
    public fun italic(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isItalic = enabled)
    }

    @JvmOverloads
    public fun underlined(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isUnderlined = enabled)
    }

    @JvmOverloads
    public fun strikethrough(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isStrikethrough = enabled)
    }

    @JvmOverloads
    public fun spoiler(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isSpoiler = enabled)
    }

    @JvmOverloads
    public fun inlineCode(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isInlineCode = enabled)
    }

    @JvmOverloads
    public fun quoteLine(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isQuoteLine = enabled)
    }

    @JvmOverloads
    public fun quoteBlock(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isQuoteBlock = enabled)
    }

    @JvmOverloads
    public fun subtext(enabled: Boolean? = true): DiscordTextStyle {
        return copy(isSubtext = enabled)
    }

    /** [level] goes from 1 to 3. */
    public fun heading(level: Int?): DiscordTextStyle {
        return copy(heading = level)
    }

    public fun codeBlock(codeBlock: CodeBlock?): DiscordTextStyle {
        return copy(codeBlock = codeBlock)
    }

    public fun codeBlock(): DiscordTextStyle {
        return codeBlock(CodeBlock())
    }

    public fun codeBlock(language: String): DiscordTextStyle {
        return codeBlock(CodeBlock(language))
    }

    public fun hyperlink(hyperlink: String?): DiscordTextStyle {
        return copy(hyperlink = hyperlink)
    }

    override fun build(): TextStyle {
        val properties = mutableListOf<TextStyle.Property<*>>()
        isBold?.let { enabled -> properties.add(DiscordTextStyleProperties.bold(enabled)) }
        isItalic?.let { enabled -> properties.add(DiscordTextStyleProperties.italic(enabled)) }
        isUnderlined?.let { enabled -> properties.add(DiscordTextStyleProperties.underlined(enabled)) }
        isStrikethrough?.let { enabled -> properties.add(DiscordTextStyleProperties.strikethrough(enabled)) }
        isSpoiler?.let { enabled -> properties.add(DiscordTextStyleProperties.spoiler(enabled)) }
        isInlineCode?.let { enabled -> properties.add(DiscordTextStyleProperties.inlineCode(enabled)) }
        isQuoteLine?.let { enabled -> properties.add(DiscordTextStyleProperties.quoteLine(enabled)) }
        isQuoteBlock?.let { enabled -> properties.add(DiscordTextStyleProperties.quoteBlock(enabled)) }
        isSubtext?.let { enabled -> properties.add(DiscordTextStyleProperties.subtext(enabled)) }
        heading?.let { value -> properties.add(DiscordTextStyleProperties.heading(value)) }
        codeBlock?.let { value -> properties.add(DiscordTextStyleProperties.codeBlock(value)) }
        hyperlink?.let { value -> properties.add(DiscordTextStyleProperties.hyperlink(value)) }
        return TextStyle.of(properties)
    }
}
