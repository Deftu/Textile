package dev.deftu.textile.minecraft

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField

/** Shows the key bound to an action, such as `key.jump`. */
public class KeybindTextContent(
    public val key: String
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<KeybindTextContent> = TextContent.ContentType("keybind")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    /** The name of the key, or [key] itself outside of the game. */
    public val resolved: String
        get() = MinecraftPlatform.current.keybindName(key)

    override fun visit(visitor: StringVisitor.Plain) {
        visitor.visit(resolved)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        visitor.visit(resolved, style)
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is KeybindTextContent && key == other.key)
    }

    override fun hashCode(): Int {
        return key.hashCode()
    }

    override fun toString(): String {
        return "Keybind($key)"
    }
}
