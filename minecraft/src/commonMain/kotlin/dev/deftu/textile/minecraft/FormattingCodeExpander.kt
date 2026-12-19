package dev.deftu.textile.minecraft

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextDepthException
import dev.deftu.textile.TextLimits
import dev.deftu.textile.TextStyle

internal object FormattingCodeExpander {
    fun hasCodes(node: Text): Boolean {
        val content = node.content
        return content is TextContent.Literal && FormattingCodes.COLOR_CHAR in content.text
    }

    fun expand(node: Text, inherited: TextStyle, depth: Int): Text {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        val content = node.content
        val style = node.style.inheritFrom(inherited)
        val siblings = expandEach(node.siblings, style, depth)
        if (content is TextContent.Literal && hasCodes(node)) {
            return MutableText(TextContent.Empty, split(content.text, style) + siblings, node.style)
        }

        val children = content.children
        val expanded = expandEach(children, style, depth)
        if (expanded === children && siblings === node.siblings) {
            return node
        }

        return MutableText(if (expanded === children) content else content.withChildren(expanded), siblings, node.style)
    }

    private fun expandEach(texts: List<Text>, style: TextStyle, depth: Int): List<Text> {
        val expanded = texts.map { text -> expand(text, style, depth + 1) }
        return if (expanded.indices.all { index -> expanded[index] === texts[index] }) texts else expanded
    }

    private fun split(content: String, inherited: TextStyle): List<Text> {
        val own = MCTextStyle.from(inherited)
        val cleared = MCTextStyle(
            isBold = turnedOff(own.isBold),
            isItalic = turnedOff(own.isItalic),
            isUnderlined = turnedOff(own.isUnderlined),
            isStrikethrough = turnedOff(own.isStrikethrough),
            isObfuscated = turnedOff(own.isObfuscated)
        )
        val parts = ArrayList<Text>()
        FormattingCodeReader(MCTextStyle(), cleared).read(content) { part, style ->
            parts.add(Text.literal(part, style.build()))
        }
        return parts
    }

    private fun turnedOff(isInherited: Boolean?): Boolean? {
        return if (isInherited == true) false else null
    }
}
