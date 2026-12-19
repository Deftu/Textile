package dev.deftu.textile.compose

import dev.deftu.textile.MutableText
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder

public object ComposeText {
    public operator fun invoke(baseStyle: TextStyle = TextStyle.EMPTY, block: ComposeTextBuilder.() -> Unit): MutableText {
        return ComposeTextBuilder(style = baseStyle).apply(block).build()
    }

    public operator fun invoke(baseStyle: TextStyleBuilder, block: ComposeTextBuilder.() -> Unit): MutableText {
        return invoke(baseStyle.build(), block)
    }
}
