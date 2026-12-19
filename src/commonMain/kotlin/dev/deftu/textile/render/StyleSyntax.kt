package dev.deftu.textile.render

import dev.deftu.textile.TextStyle

/**
 * The codes one target uses for styles. The same property must always give the same codes.
 * [MarkupRenderer] decides when to write them.
 */
public interface StyleSyntax {
    /** Properties this rejects are dropped. Usually `key.namespace == "your-namespace"`. */
    public fun handles(key: TextStyle.PropertyKey<*>): Boolean

    /** Nesting order. Lower opens earlier and closes later. Ties are broken by key id. */
    public fun order(key: TextStyle.PropertyKey<*>): Int

    public fun open(property: TextStyle.Property<*>): String?

    /** `null` when the target has no way to turn this property off. */
    public fun close(property: TextStyle.Property<*>): String?

    /** For formatting that belongs to a line instead of a span, such as a Markdown quote. */
    public fun linePrefix(property: TextStyle.Property<*>): LinePrefix? {
        return null
    }

    /** Whether the target shows markup inside [property] as plain characters, such as a code span. */
    public fun isLiteral(property: TextStyle.Property<*>): Boolean {
        return false
    }

    /**
     * Whether [other] has to be closed and opened again when [closing] is closed.
     *
     * @param isInside whether [other] was opened after [closing].
     */
    public fun interrupts(
        closing: TextStyle.Property<*>,
        other: TextStyle.Property<*>,
        isInside: Boolean
    ): Boolean {
        return isInside
    }

    /** Neutralises markup in [content], which may come from anyone. [style] is its effective style. */
    public fun escape(content: String, style: TextStyle): String {
        return content
    }

    public data class LinePrefix(
        public val value: String,
        /** `false` writes the prefix once, on the first line. */
        public val perLine: Boolean = true
    )
}
