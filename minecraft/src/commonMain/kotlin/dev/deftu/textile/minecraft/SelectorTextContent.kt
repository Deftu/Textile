package dev.deftu.textile.minecraft

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads

/** Lists the entities a selector matches. Only the server can resolve it, so a client shows the [pattern]. */
public class SelectorTextContent @JvmOverloads public constructor(
    public val pattern: String,
    /** Minecraft uses `, ` when this is absent. 1.8.9 has no separators and ignores it. */
    public val separator: Text? = null
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<SelectorTextContent> = TextContent.ContentType("selector")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    override val children: List<Text>
        get() = listOfNotNull(separator)

    override fun withChildren(children: List<Text>): SelectorTextContent {
        return if (separator == null) this else SelectorTextContent(pattern, children.single())
    }

    override fun visit(visitor: StringVisitor.Plain) {
        visitor.visit(pattern)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        visitor.visit(pattern, style)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is SelectorTextContent && pattern == other.pattern && separator == other.separator
    }

    override fun hashCode(): Int {
        return 31 * pattern.hashCode() + (separator?.hashCode() ?: 0)
    }

    override fun toString(): String {
        return if (separator == null) "Selector($pattern)" else "Selector($pattern, separator=$separator)"
    }
}
