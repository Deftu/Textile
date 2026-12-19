package dev.deftu.textile

import dev.deftu.textile.render.TextRenderer
import kotlin.jvm.JvmStatic

/**
 * A node in a text tree: [content], a [style], and the [siblings] that follow it.
 *
 * Siblings inherit the style of their parent and override the properties they declare themselves.
 * Every operation that walks the tree throws a [TextDepthException] past [TextLimits.MAX_DEPTH].
 */
public interface Text : StringVisitable {
    public companion object {
        public operator fun invoke(baseStyle: TextStyle = TextStyle.EMPTY, block: TextBuilder.() -> Unit): MutableText {
            return TextBuilder(style = baseStyle).apply(block).build()
        }

        public operator fun invoke(baseStyle: TextStyleBuilder, block: TextBuilder.() -> Unit): MutableText {
            return invoke(baseStyle.build(), block)
        }

        @JvmStatic
        public fun of(content: TextContent): MutableText {
            return MutableText(content, emptyList(), TextStyle.EMPTY)
        }

        @JvmStatic
        public fun of(content: TextContent, style: TextStyle): MutableText {
            return MutableText(content, emptyList(), style)
        }

        @JvmStatic
        public fun of(content: TextContent, builder: TextStyleBuilder): MutableText {
            return MutableText(content, emptyList(), builder.build())
        }

        @JvmStatic
        public fun empty(): MutableText {
            return of(TextContent.Empty)
        }

        @JvmStatic
        public fun literal(content: String): MutableText {
            return of(TextContent.Literal(content))
        }

        @JvmStatic
        public fun literal(content: String, style: TextStyle): MutableText {
            return of(TextContent.Literal(content), style)
        }

        @JvmStatic
        public fun literal(content: String, builder: TextStyleBuilder): MutableText {
            return of(TextContent.Literal(content), builder.build())
        }

        @JvmStatic
        public fun concat(vararg parts: Text): MutableText {
            if (parts.size == 1) {
                return parts[0].deepCopy()
            }

            val root = empty()
            for (part in parts) {
                root.append(part.deepCopy())
            }

            return root
        }

        @JvmStatic
        public fun join(separator: Text, parts: Iterable<Text>): MutableText {
            val root = empty()
            var first = true
            for (part in parts) {
                if (!first) {
                    root.append(separator.deepCopy())
                }

                root.append(part.deepCopy())
                first = false
            }

            return root
        }

        @JvmStatic
        public fun join(separator: Text, vararg parts: Text): MutableText {
            return join(separator, parts.asList())
        }

        @JvmStatic
        public fun join(separator: String, parts: Iterable<Text>): MutableText {
            return join(literal(separator), parts)
        }

        @JvmStatic
        public fun join(separator: String, vararg parts: Text): MutableText {
            return join(literal(separator), parts.asList())
        }
    }

    public val content: TextContent
    public val style: TextStyle
    public val siblings: List<Text>

    public fun isEmpty(): Boolean {
        var empty = true
        forEachRun { empty = false }
        return empty
    }

    public fun isNotEmpty(): Boolean {
        return !isEmpty()
    }

    override fun visit(visitor: StringVisitor.Plain) {
        visitPlainParts(this, 0, visitor)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        visitRuns(this, style, 0) { run -> visitor.visit(run.content, run.style) }
    }

    /** The non-empty parts of this tree with their inherited styles resolved. */
    public fun runs(): List<TextRun> {
        val runs = mutableListOf<TextRun>()
        forEachRun(runs::add)
        return runs
    }

    public fun forEachRun(action: (TextRun) -> Unit) {
        visitRuns(this, TextStyle.EMPTY, 0, action)
    }

    public fun render(renderer: TextRenderer): String {
        return renderer.render(this)
    }

    /** A copy with [style] applied over every node. */
    public fun withStyle(style: TextStyle): MutableText {
        return restyledCopy(this, 0) { own -> style.inheritFrom(own) }
    }

    public fun withStyle(builder: TextStyleBuilder): MutableText {
        return withStyle(builder.build())
    }

    public fun withoutStyle(): MutableText {
        return restyledCopy(this, 0) { TextStyle.EMPTY }
    }

    /** A copy that is at most [limit] characters long, ending in an ellipsis if it was cut. */
    public fun truncate(limit: Int): MutableText {
        return truncate(limit, "\u2026")
    }

    public fun truncate(limit: Int, ellipsis: String): MutableText {
        return TextTruncator(limit, ellipsis).truncate(this)
    }

    /**
     * This text with [transform] applied to the style of every node.
     *
     * What does not change is shared with this text, and if nothing changes the result is this text.
     */
    public fun mapStyles(transform: (TextStyle) -> TextStyle): Text {
        return TextTree.mapStyles(this, 0, transform)
    }

    public fun mapStyles(mapping: StyleMapping): Text {
        return mapStyles(mapping::apply)
    }

    /**
     * This text with every [target] replaced by [replacement], which inherits the style of the text
     * it replaces.
     *
     * A match cannot span two nodes. What does not change is shared with this text, and if there is
     * no match the result is this text.
     */
    public fun replace(target: String, replacement: Text): Text {
        require(target.isNotEmpty()) { "target must not be empty" }
        return replace(Regex.fromLiteral(target)) { replacement }
    }

    /** Like the other overload. [transform] returns `null` to keep a match. */
    public fun replace(regex: Regex, transform: (MatchResult) -> Text?): Text {
        return TextTree.replace(this, 0, regex, transform)
    }

    /**
     * The characters from [start] up to [end], with their styles.
     *
     * Content that cannot be cut, such as a Discord mention, is left out when only part of it is in range.
     */
    public fun subText(start: Int, end: Int): MutableText {
        val length = string.length
        require(start in 0..end && end <= length) { "Range $start..<$end is outside of text with length $length" }
        return TextSlicer(start, end).slice(this)
    }

    public fun subText(start: Int): MutableText {
        return subText(start, string.length)
    }

    /**
     * The first node that matches: this one, then the text inside its content, such as a translation
     * argument, then its siblings.
     */
    public fun findNode(predicate: (Text) -> Boolean): Text? {
        return TextTree.find(this, 0, predicate)
    }

    /** Visits every node, in the order of [findNode]. */
    public fun forEachNode(action: (Text) -> Unit) {
        TextTree.find(this, 0) { node ->
            action(node)
            false
        }
    }

    public fun deepCopy(): MutableText {
        return copyTree(this, 0)
    }

    /** A copy without the siblings. */
    public fun copyNode(): MutableText {
        return MutableText(content, emptyList(), style)
    }
}

private fun copyTree(node: Text, depth: Int): MutableText {
    TextTree.checkDepth(depth)
    return MutableText(
        content = node.content,
        siblings = node.siblings.map { sibling -> copyTree(sibling, depth + 1) },
        style = node.style
    )
}

private fun restyledCopy(node: Text, depth: Int, style: (TextStyle) -> TextStyle): MutableText {
    TextTree.checkDepth(depth)
    val content = node.content
    val children = content.children
    return MutableText(
        content = if (children.isEmpty()) {
            content
        } else {
            content.withChildren(children.map { child -> restyledCopy(child, depth + 1, style) })
        },
        siblings = node.siblings.map { sibling -> restyledCopy(sibling, depth + 1, style) },
        style = style(node.style)
    )
}

private fun visitRuns(node: Text, inherited: TextStyle, depth: Int, action: (TextRun) -> Unit) {
    TextTree.checkDepth(depth)

    val style = node.style.inheritFrom(inherited)
    node.content.visit(StringVisitor.Styled { content, contentStyle ->
        if (content.isNotEmpty()) {
            action(TextRun(content, contentStyle))
        }
    }, style)

    for (sibling in node.siblings) {
        visitRuns(sibling, style, depth + 1, action)
    }
}

private fun visitPlainParts(node: Text, depth: Int, visitor: StringVisitor.Plain) {
    TextTree.checkDepth(depth)

    node.content.visit(visitor)
    for (sibling in node.siblings) {
        visitPlainParts(sibling, depth + 1, visitor)
    }
}
