package dev.deftu.textile

/**
 * [equals] and [hashCode] may not throw, so they are the only recursive operations without a depth
 * limit. Call [deepCopy] on untrusted text before comparing it or using it as a key.
 */
public class MutableText(
    content: TextContent,
    siblings: List<Text>,
    style: TextStyle,
) : Text {
    private val mutableSiblings: MutableList<Text> = siblings.toMutableList()

    override var content: TextContent = content
        private set

    override var style: TextStyle = style
        private set

    override val siblings: List<Text>
        get() = mutableSiblings

    public fun setContent(content: TextContent): MutableText {
        this.content = content
        return this
    }

    public fun append(text: Text): MutableText {
        mutableSiblings.add(text)
        return this
    }

    public fun append(content: String?): MutableText {
        if (content.isNullOrEmpty()) {
            return this
        }

        return append(Text.literal(content))
    }

    public fun appendAll(texts: Iterable<Text>): MutableText {
        mutableSiblings.addAll(texts)
        return this
    }

    public fun insert(index: Int, text: Text): MutableText {
        mutableSiblings.add(index, text)
        return this
    }

    public fun removeSibling(index: Int): MutableText {
        mutableSiblings.removeAt(index)
        return this
    }

    public fun clearSiblings(): MutableText {
        mutableSiblings.clear()
        return this
    }

    /** Adds the properties this node does not have yet. */
    public fun fillStyle(style: TextStyle): MutableText {
        this.style = this.style.inheritFrom(style)
        return this
    }

    public fun fillStyle(builder: TextStyleBuilder): MutableText {
        return fillStyle(builder.build())
    }

    public fun setStyle(style: TextStyle): MutableText {
        this.style = style
        return this
    }

    public fun setStyle(builder: TextStyleBuilder): MutableText {
        return setStyle(builder.build())
    }

    /** Adds [style] and overrides the properties it shares with this node. */
    public fun addStyle(style: TextStyle): MutableText {
        this.style = style.inheritFrom(this.style)
        return this
    }

    public fun addStyle(builder: TextStyleBuilder): MutableText {
        return addStyle(builder.build())
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is Text &&
            content == other.content &&
            style == other.style &&
            siblings == other.siblings
    }

    override fun hashCode(): Int {
        var result = content.hashCode()
        result = 31 * result + style.hashCode()
        result = 31 * result + siblings.hashCode()
        return result
    }

    override fun toString(): String {
        return buildString {
            append(content.toString())

            val isStyled = style.isNotEmpty()
            val hasSiblings = siblings.isNotEmpty()
            if (isStyled || hasSiblings) {
                append(" { ")
                if (isStyled) {
                    append("style=$style")
                }

                if (hasSiblings) {
                    if (isStyled) {
                        append(", ")
                    }

                    append("siblings=$siblings")
                }

                append(" }")
            }
        }
    }
}
