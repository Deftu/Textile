package dev.deftu.textile

import kotlin.jvm.JvmField

/** What a [Text] node says. Must be safe to visit repeatedly and from several threads. */
public interface TextContent : StringVisitable {
    public companion object {
        @JvmField
        public val EMPTY_TYPE: ContentType<Empty> = ContentType("empty")
    }

    public data class ContentType<T : TextContent>(public val id: String) {
        override fun toString(): String {
            return id
        }
    }

    public data object Empty : Plain {
        override val type: ContentType<out TextContent>
            get() = EMPTY_TYPE

        override fun visit(visitor: StringVisitor.Plain) {
        }

        override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        }

        override fun toString(): String {
            return "Empty"
        }
    }

    public interface Plain : TextContent {
        public companion object {
            @JvmField
            public val TYPE: ContentType<Plain> = ContentType("text")
        }

        override val type: ContentType<out TextContent>
            get() = TYPE
    }

    public data class Literal(public val text: String) : Plain {
        override fun visit(visitor: StringVisitor.Plain) {
            if (text.isNotEmpty()) {
                visitor.visit(text)
            }
        }

        override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
            if (text.isNotEmpty()) {
                visitor.visit(text, style)
            }
        }

        override fun toString(): String {
            return "Literal(\"$text\")"
        }
    }

    public val type: ContentType<out TextContent>

    /** Whether cutting this content in half would break it. */
    public val isAtomic: Boolean
        get() = false

    /** The text nested in this content, such as the arguments of a translation. */
    public val children: List<Text>
        get() = emptyList()

    /** A copy with [children] in place of its own, which are as many and in the same order. */
    public fun withChildren(children: List<Text>): TextContent {
        return this
    }
}
