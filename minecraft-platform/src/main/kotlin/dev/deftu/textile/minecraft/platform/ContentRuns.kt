package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.MutableText
import dev.deftu.textile.StringVisitor
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle

/** Reads content that the target has no type for, which may come from any other mod. */
internal object ContentRuns {
    /** The parts of [content] as siblings with their own styles, or `null` if none of them has one. */
    fun readStyled(content: TextContent): Text? {
        if (content is TextContent.Plain) {
            return null
        }

        val root: MutableText = Text.empty()
        var styled = false
        content.visit(StringVisitor.Styled { part, style ->
            if (part.isNotEmpty()) {
                styled = styled || !style.isEmpty()
                root.append(Text.literal(part, style))
            }
        }, TextStyle.EMPTY)
        return root.takeIf { styled }
    }
}
