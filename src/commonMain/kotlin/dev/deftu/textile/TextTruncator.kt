package dev.deftu.textile

internal class TextTruncator(private val limit: Int, private val ellipsis: String) {
    private val result = Text.empty()
    private var room = limit - ellipsis.length
    private var lastStyle = TextStyle.EMPTY
    private var isFull = false

    init {
        require(room >= 0) { "limit of $limit leaves no room for the ellipsis '$ellipsis'" }
    }

    fun truncate(text: Text): MutableText {
        if (text.string.length <= limit) {
            return text.deepCopy()
        }

        add(text, TextStyle.EMPTY)
        return result.append(Text.literal(ellipsis, lastStyle))
    }

    private fun add(node: Text, inherited: TextStyle) {
        val style = node.style.inheritFrom(inherited)
        addContent(node.content, style)
        for (sibling in node.siblings) {
            if (isFull) {
                return
            }

            add(sibling, style)
        }
    }

    private fun addContent(content: TextContent, style: TextStyle) {
        val length = content.string.length
        if (length == 0) {
            return
        }

        if (length <= room) {
            result.append(Text.of(content, style))
            room -= length
            lastStyle = style
            return
        }

        isFull = true
        if (content.isAtomic) {
            return
        }

        content.visit(StringVisitor.Styled { part, partStyle ->
            val cut = part.safeCut(room)
            if (cut > 0) {
                result.append(Text.literal(part.substring(0, cut), partStyle))
                lastStyle = partStyle
            }

            room = if (cut < part.length) 0 else room - cut
        }, style)
    }
}

/** At most [length] characters, without splitting a surrogate pair. */
private fun String.safeCut(length: Int): Int {
    return when {
        length >= this.length -> this.length
        length > 0 && this[length - 1].isHighSurrogate() -> length - 1
        else -> length
    }
}
