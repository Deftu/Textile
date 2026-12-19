package dev.deftu.textile

import kotlin.jvm.JvmStatic

public interface StringVisitable {
    public companion object {
        @JvmStatic
        public fun plain(text: String): StringVisitable {
            return Plain(text)
        }
    }

    public data object Empty : StringVisitable {
        override fun visit(visitor: StringVisitor.Plain) {
        }

        override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        }
    }

    public data class Plain(public val text: String) : StringVisitable {
        override fun visit(visitor: StringVisitor.Plain) {
            visitor.visit(text)
        }

        override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
            visitor.visit(text, style)
        }

        override fun toString(): String {
            return "Plain(\"$text\")"
        }
    }

    public val string: String
        get() {
            return buildString {
                visit(StringVisitor.Plain { part -> append(part) })
            }
        }

    public fun visit(visitor: StringVisitor.Plain)

    public fun visit(visitor: StringVisitor.Styled, style: TextStyle)
}
