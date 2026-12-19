package dev.deftu.textile

internal class TextSlicer(private val start: Int, private val end: Int) {
    private val result = Text.empty()
    private var position = 0

    fun slice(text: Text): MutableText {
        add(text, TextStyle.EMPTY, 0)
        return result
    }

    private fun add(node: Text, inherited: TextStyle, depth: Int) {
        TextTree.checkDepth(depth)
        val style = node.style.inheritFrom(inherited)
        addContent(node.content, style)
        for (sibling in node.siblings) {
            if (position >= end) {
                return
            }

            add(sibling, style, depth + 1)
        }
    }

    private fun addContent(content: TextContent, style: TextStyle) {
        val contentStart = position
        val contentEnd = contentStart + content.string.length
        position = contentEnd
        if (contentEnd <= start || contentStart >= end || contentStart == contentEnd) {
            return
        }

        if (contentStart >= start && contentEnd <= end) {
            result.append(Text.of(content, style))
            return
        }

        if (content.isAtomic) {
            return
        }

        var partStart = contentStart
        content.visit(StringVisitor.Styled { part, partStyle ->
            val from = (start - partStart).coerceIn(0, part.length)
            val to = (end - partStart).coerceIn(0, part.length)
            if (from < to) {
                result.append(Text.literal(part.substring(from, to), partStyle))
            }

            partStart += part.length
        }, style)
    }
}
