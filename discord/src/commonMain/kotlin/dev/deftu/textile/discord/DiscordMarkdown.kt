package dev.deftu.textile.discord

/**
 * A minimal model of Discord's Markdown, used to cut a rendered message without breaking it.
 * Anything it does not recognise is treated as ordinary text.
 */
internal object DiscordMarkdown {
    class Marker(
        val open: String,
        val close: String,
        val token: String,
        val isCode: Boolean = false
    )

    /** A piece that must not be cut, and the constructs that are open after it. */
    class Atom(val text: String, val open: List<Marker>)

    // Longest first, so `**` is found before `*`.
    private val PAIRED = listOf(
        DiscordSyntax.CODE_BLOCK_FMT,
        DiscordSyntax.BOLD_FMT,
        DiscordSyntax.UNDERLINED_FMT,
        DiscordSyntax.STRIKETHROUGH_FMT,
        DiscordSyntax.SPOILER_FMT,
        DiscordSyntax.INLINE_CODE_FMT,
        DiscordSyntax.ITALIC_FMT,
        "_"
    )

    private val MENTION_STARTS = listOf("<@", "<#", "<:", "<a:", "<t:", "</")
    private const val MAX_MENTION_LENGTH = 128

    // A block quote runs to the end of the message, so nothing in the source ever closes it.
    private const val QUOTE_BLOCK_TOKEN = "\u0000quote-block"

    fun scan(content: String): List<Atom> {
        val atoms = mutableListOf<Atom>()
        val open = ArrayDeque<Marker>()
        var snapshot: List<Marker> = emptyList()
        var index = 0
        var atLineStart = true

        fun resnapshot() {
            snapshot = open.toList()
        }

        fun emit(text: String) {
            atoms.add(Atom(text, snapshot))
        }

        while (index < content.length) {
            val top = open.lastOrNull()
            val inCode = top?.isCode == true
            val character = content[index]

            if (!inCode && atLineStart && content.startsWith(DiscordSyntax.QUOTE_BLOCK_FMT, index)) {
                open.addLast(
                    Marker(
                        open = DiscordSyntax.QUOTE_BLOCK_FMT,
                        close = "",
                        token = QUOTE_BLOCK_TOKEN
                    )
                )

                resnapshot()
                emit(DiscordSyntax.QUOTE_BLOCK_FMT)
                index += DiscordSyntax.QUOTE_BLOCK_FMT.length
                atLineStart = false
                continue
            }

            if (!inCode && character == '\\' && index + 1 < content.length) {
                emit(content.substring(index, index + 2))
                index += 2
                atLineStart = false
                continue
            }

            val unit = when {
                inCode -> null
                character == '[' -> matchLink(content, index)
                character == '<' -> matchMention(content, index)
                else -> null
            }

            if (unit != null) {
                emit(unit)
                index += unit.length
                atLineStart = false
                continue
            }

            val token = matchToken(content, index, top, inCode)
            if (token != null) {
                index += if (top != null && token == top.token) {
                    open.removeLast()
                    resnapshot()
                    emit(token)
                    token.length
                } else {
                    val marker = openMarker(content, index, token)
                    open.addLast(marker)
                    resnapshot()
                    emit(marker.open)
                    marker.open.length
                }

                atLineStart = false
                continue
            }

            val isPair = character.isHighSurrogate() && content.getOrNull(index + 1)?.isLowSurrogate() == true
            val text = if (isPair) content.substring(index, index + 2) else character.toString()
            emit(text)
            atLineStart = character == '\n'
            index += text.length
        }

        return atoms
    }

    /**
     * Splits text that is longer than [limit] on its own, such as an enormous URL. Delimiters are
     * left alone, because half of one means something else.
     */
    fun fit(atoms: List<Atom>, limit: Int): List<Atom> {
        val result = mutableListOf<Atom>()
        var previous: List<Marker> = emptyList()

        for (atom in atoms) {
            val isContent = atom.open == previous
            previous = atom.open

            val room = limit - openersFor(atom.open).length - closersFor(atom.open).length
            if (!isContent || atom.text.length <= room || room <= 0) {
                result.add(atom)
                continue
            }

            var index = 0
            while (index < atom.text.length) {
                val end = minOf(index + room, atom.text.length)
                result.add(Atom(atom.text.substring(index, end), atom.open))
                index = end
            }
        }

        return result
    }

    fun closersFor(open: List<Marker>): String {
        return open.asReversed().joinToString(separator = "") { marker -> marker.close }
    }

    fun openersFor(open: List<Marker>): String {
        return open.joinToString(separator = "") { marker -> marker.open }
    }

    /** Whether a cut after [atom] splits no word and leaves nothing to reopen. */
    fun isNaturalBreak(atom: Atom): Boolean {
        return atom.open.isEmpty() && atom.text.isNotEmpty() && atom.text.isBlank()
    }

    // The open construct goes first so that `***text***` closes its italic before its bold.
    private fun matchToken(content: String, index: Int, top: Marker?, inCode: Boolean): String? {
        if (top != null && top.token != QUOTE_BLOCK_TOKEN && content.startsWith(top.token, index)) {
            return top.token
        }

        if (inCode) {
            return null
        }

        return PAIRED.firstOrNull { token -> content.startsWith(token, index) }
    }

    private fun openMarker(content: String, index: Int, token: String): Marker {
        if (token != DiscordSyntax.CODE_BLOCK_FMT) {
            val isInline = token == DiscordSyntax.INLINE_CODE_FMT
            return Marker(open = token, close = token, token = token, isCode = isInline)
        }

        // A fence carries its language on the opening line, and a continuation has to repeat it.
        val newline = content.indexOf('\n', index + token.length)
        val opener = if (newline == -1) token else content.substring(index, newline + 1)
        return Marker(
            open = opener,
            close = "\n${DiscordSyntax.CODE_BLOCK_FMT}",
            token = token,
            isCode = true
        )
    }

    private fun matchLink(content: String, index: Int): String? {
        val line = content.substring(index, lineEnd(content, index, DiscordText.MAX_MESSAGE_LENGTH))
        val label = line.indexOf("](")
        if (label == -1) {
            return null
        }

        val end = line.indexOf(')', label + 2)
        return if (end == -1) null else line.substring(0, end + 1)
    }

    private fun matchMention(content: String, index: Int): String? {
        val isMention = MENTION_STARTS.any { start -> content.startsWith(start, index) }
        if (!isMention) {
            return null
        }

        for (end in index until lineEnd(content, index, MAX_MENTION_LENGTH)) {
            if (content[end] == '>') {
                return content.substring(index, end + 1)
            }
        }

        return null
    }

    private fun lineEnd(content: String, index: Int, limit: Int): Int {
        var end = index
        while (end < content.length && end - index < limit && content[end] != '\n') {
            end++
        }

        return end
    }
}
