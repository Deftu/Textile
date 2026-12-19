package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import net.minecraft.network.chat.Component as VanillaComponent

/** Content that only exists as a vanilla component. */
public interface VanillaBackedTextContent : TextContent {
    public fun toVanillaComponent(): VanillaComponent

    public val resolved: String
        get() = toVanillaComponent().string

    override fun visit(visitor: StringVisitor.Plain) {
        val value = resolved
        if (value.isNotEmpty()) {
            visitor.visit(value)
        }
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        val value = resolved
        if (value.isNotEmpty()) {
            visitor.visit(value, style)
        }
    }
}
