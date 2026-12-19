package dev.deftu.textile

/** Walks and rebuilds text, including the text inside content. Unchanged parts keep their identity. */
internal object TextTree {
    fun find(node: Text, depth: Int, predicate: (Text) -> Boolean): Text? {
        checkDepth(depth)
        if (predicate(node)) {
            return node
        }

        for (child in node.content.children) {
            find(child, depth + 1, predicate)?.let { found -> return found }
        }

        for (sibling in node.siblings) {
            find(sibling, depth + 1, predicate)?.let { found -> return found }
        }

        return null
    }

    fun mapStyles(node: Text, depth: Int, transform: (TextStyle) -> TextStyle): Text {
        checkDepth(depth)
        val content = mapChildren(node.content) { child -> mapStyles(child, depth + 1, transform) }
        val siblings = mapEach(node.siblings) { sibling -> mapStyles(sibling, depth + 1, transform) }
        val style = transform(node.style)
        if (content === node.content && siblings === node.siblings && style == node.style) {
            return node
        }

        return MutableText(content, siblings, style)
    }

    fun replace(node: Text, depth: Int, regex: Regex, transform: (MatchResult) -> Text?): Text {
        checkDepth(depth)
        val content = node.content
        val siblings = mapEach(node.siblings) { sibling -> replace(sibling, depth + 1, regex, transform) }
        val pieces = if (content is TextContent.Literal) split(content.text, regex, transform) else emptyList()
        if (pieces.isNotEmpty()) {
            return MutableText(TextContent.Empty, pieces + siblings, node.style)
        }

        val mapped = mapChildren(content) { child -> replace(child, depth + 1, regex, transform) }
        if (mapped === content && siblings === node.siblings) {
            return node
        }

        return MutableText(mapped, siblings, node.style)
    }

    /** Empty if nothing is replaced. */
    private fun split(text: String, regex: Regex, transform: (MatchResult) -> Text?): List<Text> {
        var match = regex.find(text) ?: return emptyList()
        val pieces = ArrayList<Text>()
        var start = 0
        while (true) {
            val replacement = transform(match)
            if (replacement != null) {
                if (match.range.first > start) {
                    pieces.add(Text.literal(text.substring(start, match.range.first)))
                }

                pieces.add(replacement)
                start = match.range.last + 1
            }

            match = match.next() ?: break
        }

        if (pieces.isNotEmpty() && start < text.length) {
            pieces.add(Text.literal(text.substring(start)))
        }

        return pieces
    }

    private inline fun mapChildren(content: TextContent, transform: (Text) -> Text): TextContent {
        val children = content.children
        val mapped = mapEach(children, transform)
        return if (mapped === children) content else content.withChildren(mapped)
    }

    private inline fun mapEach(texts: List<Text>, transform: (Text) -> Text): List<Text> {
        var result: MutableList<Text>? = null
        for (index in texts.indices) {
            val text = texts[index]
            val mapped = transform(text)
            if (result == null && mapped !== text) {
                result = texts.toMutableList()
            }

            result?.set(index, mapped)
        }

        return result ?: texts
    }

    fun checkDepth(depth: Int) {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }
    }
}
