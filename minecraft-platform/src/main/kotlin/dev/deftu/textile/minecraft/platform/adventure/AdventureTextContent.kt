package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent

/** A component Minecraft has no type for, kept without its style and children. */
public class AdventureTextContent(
    public val component: Component
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<AdventureTextContent> = TextContent.ContentType("adventure")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    private val plain: String
        get() = (component as? TextComponent)?.content().orEmpty()

    override fun visit(visitor: StringVisitor.Plain) {
        plain.takeIf { content -> content.isNotEmpty() }?.let(visitor::visit)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        plain.takeIf { content -> content.isNotEmpty() }?.let { content -> visitor.visit(content, style) }
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is AdventureTextContent && component == other.component)
    }

    override fun hashCode(): Int {
        return component.hashCode()
    }

    override fun toString(): String {
        return "Adventure($component)"
    }
}
