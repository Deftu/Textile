package dev.deftu.textile

import kotlin.jvm.JvmOverloads

public class TextBuilder @JvmOverloads public constructor(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<TextBuilder>(content, style) {
    override fun self(): TextBuilder {
        return this
    }

    override fun create(content: TextContent, style: TextStyle): TextBuilder {
        return TextBuilder(content, style)
    }
}
