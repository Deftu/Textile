package dev.deftu.textile.discord

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import dev.deftu.textile.render.CollapseMode
import dev.deftu.textile.render.MarkupRenderer
import dev.deftu.textile.render.TextRenderer
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

public object DiscordText {
    public const val MAX_MESSAGE_LENGTH: Int = 2000

    public const val ZERO_WIDTH_SPACE: Char = '\u200B'

    private const val INLINE_SPECIALS = "\\*_~`|<[]()"
    private const val LINE_SPECIALS = "#-+>"
    private const val LIST_MARKERS = ".)"

    private val MENTION_PATTERN = Regex("@(?=everyone\\b|here\\b)|<@(?=[!&]?\\d)|<(?=#\\d)")
    private val URL_MENTION_PATTERN = Regex("@(?=everyone\\b|here\\b)")

    public operator fun invoke(baseStyle: TextStyle = TextStyle.EMPTY, block: DiscordTextBuilder.() -> Unit): MutableText {
        return DiscordTextBuilder(style = baseStyle).apply(block).build()
    }

    public operator fun invoke(baseStyle: TextStyleBuilder, block: DiscordTextBuilder.() -> Unit): MutableText {
        return invoke(baseStyle.build(), block)
    }

    /**
     * [CollapseMode.DELTA] is the default because closing and reopening a marker between two spans
     * gives runs like `****`, which Discord reads as something else.
     */
    @JvmStatic
    @JvmOverloads
    public fun renderer(
        mode: CollapseMode = CollapseMode.DELTA,
        escapeContent: Boolean = true
    ): TextRenderer {
        return MarkupRenderer(DiscordSyntax(escapeContent), mode)
    }

    @JvmStatic
    @JvmOverloads
    public fun render(
        text: Text,
        mode: CollapseMode = CollapseMode.DELTA,
        escapeContent: Boolean = true
    ): String {
        return renderer(mode, escapeContent).render(text)
    }

    /** Makes [content] show up exactly as written: no formatting, links or mentions. */
    @JvmStatic
    public fun escape(content: String): String {
        val safe = suppressMentions(content)
        return buildString(safe.length) {
            var isLineStart = true
            var isNumbered = false
            for (character in safe) {
                val isSpecial = character in INLINE_SPECIALS ||
                    (isLineStart && character in LINE_SPECIALS) ||
                    (isNumbered && character in LIST_MARKERS)

                if (isSpecial) {
                    append('\\')
                }

                append(character)
                isNumbered = character in '0'..'9' && (isLineStart || isNumbered)
                isLineStart = character == '\n' || (isLineStart && (character == ' ' || character == '\t'))
            }
        }
    }

    /**
     * [escape] for content inside a code span or code block. Backslashes are plain characters there,
     * so each backtick gets a zero-width space after it instead.
     */
    @JvmStatic
    public fun escapeCode(content: String): String {
        return suppressMentions(content).replace("`", "`$ZERO_WIDTH_SPACE")
    }

    /**
     * Breaks up mentions with a zero-width space, because a backslash does not stop them. [escape]
     * and [escapeCode] already include this.
     */
    @JvmStatic
    public fun suppressMentions(content: String): String {
        if ('@' !in content && '#' !in content) {
            return content
        }

        return MENTION_PATTERN.replace(content) { match -> match.value + ZERO_WIDTH_SPACE }
    }

    /** Makes [url] safe as a link target, which an unencoded `)` would end early. */
    @JvmStatic
    public fun sanitizeUrl(url: String): String {
        val safe = if ('@' in url) URL_MENTION_PATTERN.replace(url, "%40") else url
        return buildString(safe.length) {
            for (character in safe) {
                when {
                    character == '(' -> append("%28")
                    character == ')' -> append("%29")
                    character == '<' -> append("%3C")
                    character == '>' -> append("%3E")
                    character == '|' -> append("%7C")
                    character == ' ' -> append("%20")
                    character.code < 0x20 || character.code == 0x7F -> Unit
                    else -> append(character)
                }
            }
        }
    }

    /** Renders [text] and cuts it so that the result, markup included, fits within [limit]. */
    @JvmStatic
    @JvmOverloads
    public fun truncate(
        text: Text,
        limit: Int = MAX_MESSAGE_LENGTH,
        ellipsis: String = "\u2026",
        escapeContent: Boolean = true
    ): String {
        return MessageSplitter(renderer(escapeContent = escapeContent), limit).truncate(text, ellipsis)
    }

    /**
     * Splits [text] into messages of at most [limit] characters. Each one is rendered on its own, so
     * prefer this over splitting a string that is already rendered.
     *
     * @throws IllegalArgumentException if [limit] cannot hold one styled character.
     */
    @JvmStatic
    @JvmOverloads
    public fun chunk(
        text: Text,
        limit: Int = MAX_MESSAGE_LENGTH,
        escapeContent: Boolean = true
    ): List<String> {
        return MessageSplitter(renderer(escapeContent = escapeContent), limit).split(text)
    }

    /**
     * Splits Markdown into messages of at most [limit] characters. Formatting that is open at a cut
     * is closed there and opened again in the next message.
     *
     * @throws IllegalArgumentException if [limit] has no room for the markup that has to be reopened.
     */
    @JvmStatic
    @JvmOverloads
    public fun chunk(content: String, limit: Int = MAX_MESSAGE_LENGTH): List<String> {
        require(limit > 0) { "limit must be positive, got $limit" }

        if (content.length <= limit) {
            return listOf(content)
        }

        val atoms = DiscordMarkdown.fit(DiscordMarkdown.scan(content), limit)
        val chunks = mutableListOf<String>()
        var start = 0

        while (start < atoms.size) {
            val carried = if (start == 0) emptyList() else atoms[start - 1].open
            val prefix = DiscordMarkdown.openersFor(carried)

            var length = prefix.length
            var end = start
            var lastFitting = -1
            var lastNatural = -1

            while (end < atoms.size) {
                val atom = atoms[end]
                val next = length + atom.text.length
                if (next + DiscordMarkdown.closersFor(atom.open).length > limit) {
                    break
                }

                length = next
                end++
                lastFitting = end
                if (DiscordMarkdown.isNaturalBreak(atom)) {
                    lastNatural = end
                }
            }

            require(lastFitting > start) {
                "limit of $limit is too small to reopen the markup at offset $start"
            }

            val cut = when {
                lastFitting == atoms.size -> lastFitting
                lastNatural > start -> lastNatural
                else -> lastFitting
            }

            val open = atoms[cut - 1].open
            val body = atoms.subList(start, cut).joinToString(separator = "") { atom -> atom.text }
            val trimmed = if (open.isEmpty()) body.trimEnd() else body
            chunks.add(prefix + trimmed + DiscordMarkdown.closersFor(open))
            start = cut
        }

        return chunks
    }
}

/** This string with its Discord markup and mentions neutralised, for use in a string template. */
public fun String.escapeDiscord(): String {
    return DiscordText.escape(this)
}
