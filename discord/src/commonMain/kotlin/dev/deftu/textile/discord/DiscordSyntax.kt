package dev.deftu.textile.discord

import dev.deftu.textile.TextStyle
import dev.deftu.textile.render.StyleSyntax
import kotlin.jvm.JvmOverloads

public class DiscordSyntax @JvmOverloads public constructor(
    /** Only turn this off for Markdown you wrote yourself. */
    public val escapeContent: Boolean = true
) : StyleSyntax {
    public companion object {
        public const val BOLD_FMT: String = "**"
        public const val ITALIC_FMT: String = "*"
        public const val UNDERLINED_FMT: String = "__"
        public const val STRIKETHROUGH_FMT: String = "~~"
        public const val SPOILER_FMT: String = "||"
        public const val INLINE_CODE_FMT: String = "`"
        public const val CODE_BLOCK_FMT: String = "```"
        public const val QUOTE_LINE_FMT: String = "> "
        public const val QUOTE_BLOCK_FMT: String = ">>> "
        public const val SUBTEXT_FMT: String = "-# "

        private val QUOTE_LINE = StyleSyntax.LinePrefix(QUOTE_LINE_FMT)
        private val QUOTE_BLOCK = StyleSyntax.LinePrefix(QUOTE_BLOCK_FMT, perLine = false)
        private val SUBTEXT = StyleSyntax.LinePrefix(SUBTEXT_FMT)
        private val HEADINGS = listOf("# ", "## ", "### ").map { prefix -> StyleSyntax.LinePrefix(prefix) }

        private val ORDER = mapOf(
            DiscordTextStyleProperties.QUOTE_BLOCK_KEY.id to 0,
            DiscordTextStyleProperties.QUOTE_LINE_KEY.id to 1,
            DiscordTextStyleProperties.HEADING_KEY.id to 2,
            DiscordTextStyleProperties.SUBTEXT_KEY.id to 3,
            DiscordTextStyleProperties.BOLD_KEY.id to 10,
            DiscordTextStyleProperties.ITALIC_KEY.id to 20,
            DiscordTextStyleProperties.UNDERLINED_KEY.id to 30,
            DiscordTextStyleProperties.STRIKETHROUGH_KEY.id to 40,
            DiscordTextStyleProperties.SPOILER_KEY.id to 50,
            DiscordTextStyleProperties.HYPERLINK_KEY.id to 60,
            // Discord shows markers inside code as plain characters, so code goes innermost.
            DiscordTextStyleProperties.CODE_BLOCK_KEY.id to 70,
            DiscordTextStyleProperties.INLINE_CODE_KEY.id to 80
        )
    }

    override fun handles(key: TextStyle.PropertyKey<*>): Boolean {
        return key.namespace == DiscordTextStyleProperties.NAMESPACE
    }

    override fun order(key: TextStyle.PropertyKey<*>): Int {
        return ORDER[key.id] ?: 1000
    }

    override fun open(property: TextStyle.Property<*>): String? {
        return when (property.key) {
            DiscordTextStyleProperties.CODE_BLOCK_KEY -> (property.value as? CodeBlock)?.openingTag
            DiscordTextStyleProperties.HYPERLINK_KEY -> if (property.value is String) "[" else null
            else -> marker(property)
        }
    }

    override fun close(property: TextStyle.Property<*>): String? {
        return when (property.key) {
            DiscordTextStyleProperties.CODE_BLOCK_KEY -> (property.value as? CodeBlock)?.closingTag

            DiscordTextStyleProperties.HYPERLINK_KEY -> (property.value as? String)?.let { url ->
                "](${DiscordText.sanitizeUrl(url)})"
            }

            else -> marker(property)
        }
    }

    override fun linePrefix(property: TextStyle.Property<*>): StyleSyntax.LinePrefix? {
        return when (property.key) {
            DiscordTextStyleProperties.HEADING_KEY -> (property.value as? Int)?.let { level -> HEADINGS.getOrNull(level - 1) }
            DiscordTextStyleProperties.QUOTE_LINE_KEY -> if (property.value == true) QUOTE_LINE else null
            DiscordTextStyleProperties.QUOTE_BLOCK_KEY -> if (property.value == true) QUOTE_BLOCK else null
            DiscordTextStyleProperties.SUBTEXT_KEY -> if (property.value == true) SUBTEXT else null
            else -> null
        }
    }

    override fun isLiteral(property: TextStyle.Property<*>): Boolean {
        return when (property.key) {
            DiscordTextStyleProperties.CODE_BLOCK_KEY -> true
            DiscordTextStyleProperties.INLINE_CODE_KEY -> property.value == true
            else -> false
        }
    }

    override fun escape(content: String, style: TextStyle): String {
        if (!escapeContent || style.valueOf(DiscordTextStyleProperties.MARKUP_KEY) == true) {
            return content
        }

        val isCode = style.valueOf(DiscordTextStyleProperties.INLINE_CODE_KEY) == true ||
            DiscordTextStyleProperties.CODE_BLOCK_KEY in style

        return if (isCode) DiscordText.escapeCode(content) else DiscordText.escape(content)
    }

    private fun marker(property: TextStyle.Property<*>): String? {
        if (property.value != true) {
            return null
        }

        return when (property.key) {
            DiscordTextStyleProperties.BOLD_KEY -> BOLD_FMT
            DiscordTextStyleProperties.ITALIC_KEY -> ITALIC_FMT
            DiscordTextStyleProperties.UNDERLINED_KEY -> UNDERLINED_FMT
            DiscordTextStyleProperties.STRIKETHROUGH_KEY -> STRIKETHROUGH_FMT
            DiscordTextStyleProperties.SPOILER_KEY -> SPOILER_FMT
            DiscordTextStyleProperties.INLINE_CODE_KEY -> INLINE_CODE_FMT
            else -> null
        }
    }
}
