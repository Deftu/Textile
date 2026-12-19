package dev.deftu.textile

/**
 * Builds one [Text] node and its siblings.
 *
 * Platform modules extend this with their own styles and content. Nested blocks keep the type [B],
 * so everything a platform adds stays available inside them.
 */
@TextBuilderDsl
public abstract class AbstractTextBuilder<B : AbstractTextBuilder<B>>(content: TextContent, style: TextStyle) {
    private val root = Text.of(content, style)

    protected abstract fun self(): B

    protected abstract fun create(content: TextContent, style: TextStyle): B

    /** Styles everything in this block, including what was added before the call. */
    public fun style(style: TextStyle): B {
        root.addStyle(style)
        return self()
    }

    public fun style(builder: TextStyleBuilder): B {
        return style(builder.build())
    }

    public fun of(content: TextContent): B {
        return append(Text.of(content))
    }

    public fun of(content: TextContent, style: TextStyle): B {
        return append(Text.of(content, style))
    }

    public fun of(content: TextContent, builder: TextStyleBuilder): B {
        return append(Text.of(content, builder))
    }

    public fun of(content: TextContent, block: B.() -> Unit): B {
        return append(create(content, TextStyle.EMPTY), block)
    }

    public fun literal(content: String): B {
        return append(Text.literal(content))
    }

    public fun literal(content: String, style: TextStyle): B {
        return append(Text.literal(content, style))
    }

    public fun literal(content: String, builder: TextStyleBuilder): B {
        return append(Text.literal(content, builder))
    }

    public fun literal(content: String, block: B.() -> Unit): B {
        return of(TextContent.Literal(content), block)
    }

    public fun append(text: Text): B {
        root.append(text)
        return self()
    }

    public fun append(block: B.() -> Unit): B {
        return append(create(TextContent.Empty, TextStyle.EMPTY), block)
    }

    public fun append(style: TextStyle, block: B.() -> Unit): B {
        return append(create(TextContent.Empty, style), block)
    }

    public fun append(builder: TextStyleBuilder, block: B.() -> Unit): B {
        return append(builder.build(), block)
    }

    public operator fun String.unaryPlus(): B {
        return literal(this)
    }

    public operator fun Text.unaryPlus(): B {
        return append(this)
    }

    public operator fun String.invoke(style: TextStyle): B {
        return literal(this, style)
    }

    public operator fun String.invoke(builder: TextStyleBuilder): B {
        return literal(this, builder)
    }

    /** A copy of the tree built so far. The builder stays usable. */
    public fun build(): MutableText {
        return root.deepCopy()
    }

    private fun append(child: B, block: B.() -> Unit): B {
        child.block()
        val builder: AbstractTextBuilder<B> = child
        return append(builder.root)
    }
}
