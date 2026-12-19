package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.TextDepthException
import dev.deftu.textile.TextLimits
import net.minecraft.network.chat.Component as VanillaComponent

public object VanillaText {
    /** @throws TextDepthException if [text] nests deeper than [TextLimits.MAX_DEPTH]. */
    @JvmStatic
    public fun wrap(text: VanillaComponent): Text {
        return wrapAt(text, 0)
    }

    /** @throws TextDepthException if [text] nests deeper than [TextLimits.MAX_DEPTH]. */
    @JvmStatic
    public fun convert(text: Text): VanillaComponent {
        return convertAt(text, 0)
    }

    internal fun wrapAt(text: VanillaComponent, depth: Int): Text {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        val result = Text.of(VanillaContents.wrap(text, depth), VanillaStyles.wrapAt(text.style, depth))
        for (sibling in text.siblings) {
            result.append(wrapAt(sibling, depth + 1))
        }

        return result
    }

    internal fun convertAt(text: Text, depth: Int): VanillaComponent {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        val component = VanillaContents.convert(text.content, depth)
        VanillaContents.applyStyle(component, text.style)
        for (sibling in text.siblings) {
            component.append(convertAt(sibling, depth + 1))
        }

        return component
    }
}
