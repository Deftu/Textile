package dev.deftu.textile

/** Receives the strings of a [StringVisitable] in order. There is no way to stop early. */
public sealed interface StringVisitor {
    public fun interface Plain : StringVisitor {
        public fun visit(content: String)
    }

    public fun interface Styled : StringVisitor {
        public fun visit(content: String, style: TextStyle)
    }
}
