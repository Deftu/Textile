package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.TextContent
import kotlin.jvm.JvmField
import net.minecraft.network.chat.Component as VanillaComponent

/** Content Textile has no type for, kept as it came so that nothing is lost on the way back. */
public class VanillaTextContent(
    public val component: VanillaComponent
) : VanillaBackedTextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<VanillaTextContent> = TextContent.ContentType("vanilla")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    override val resolved: String
        get() = toVanillaComponent().string

    override fun toVanillaComponent(): VanillaComponent {
        return VanillaContents.plainCopy(component)
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is VanillaTextContent && component == other.component)
    }

    override fun hashCode(): Int {
        return component.hashCode()
    }

    override fun toString(): String {
        return "Vanilla(${component.string})"
    }
}
