package dev.deftu.textile.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.TextUnit
import dev.deftu.textile.AbstractTextBuilder
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle

/**
 * Builds text with Compose styles and content.
 *
 * `bold()` styles the whole block, `bold("text")` adds bold text, and `bold { }` adds a bold block.
 * Italic, underline and strikethrough work the same way. The other styles apply to the whole block.
 */
public class ComposeTextBuilder(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<ComposeTextBuilder>(content, style) {
    override fun self(): ComposeTextBuilder {
        return this
    }

    override fun create(content: TextContent, style: TextStyle): ComposeTextBuilder {
        return ComposeTextBuilder(content, style)
    }

    public fun bold(enabled: Boolean = true): ComposeTextBuilder {
        return style(ComposeTextStyle().bold(enabled))
    }

    public fun bold(content: String): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().bold())
    }

    public fun bold(block: ComposeTextBuilder.() -> Unit): ComposeTextBuilder {
        return append(ComposeTextStyle().bold(), block)
    }

    public fun italic(enabled: Boolean = true): ComposeTextBuilder {
        return style(ComposeTextStyle().italic(enabled))
    }

    public fun italic(content: String): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().italic())
    }

    public fun italic(block: ComposeTextBuilder.() -> Unit): ComposeTextBuilder {
        return append(ComposeTextStyle().italic(), block)
    }

    public fun underlined(enabled: Boolean = true): ComposeTextBuilder {
        return style(ComposeTextStyle().underlined(enabled))
    }

    public fun underlined(content: String): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().underlined())
    }

    public fun underlined(block: ComposeTextBuilder.() -> Unit): ComposeTextBuilder {
        return append(ComposeTextStyle().underlined(), block)
    }

    public fun strikethrough(enabled: Boolean = true): ComposeTextBuilder {
        return style(ComposeTextStyle().strikethrough(enabled))
    }

    public fun strikethrough(content: String): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().strikethrough())
    }

    public fun strikethrough(block: ComposeTextBuilder.() -> Unit): ComposeTextBuilder {
        return append(ComposeTextStyle().strikethrough(), block)
    }

    public fun color(color: Color): ComposeTextBuilder {
        return style(ComposeTextStyle().color(color))
    }

    public fun background(background: Color): ComposeTextBuilder {
        return style(ComposeTextStyle().background(background))
    }

    public fun fontSize(fontSize: TextUnit): ComposeTextBuilder {
        return style(ComposeTextStyle().fontSize(fontSize))
    }

    public fun fontWeight(fontWeight: FontWeight): ComposeTextBuilder {
        return style(ComposeTextStyle().fontWeight(fontWeight))
    }

    public fun fontStyle(fontStyle: FontStyle): ComposeTextBuilder {
        return style(ComposeTextStyle().fontStyle(fontStyle))
    }

    public fun fontFamily(fontFamily: FontFamily): ComposeTextBuilder {
        return style(ComposeTextStyle().fontFamily(fontFamily))
    }

    public fun letterSpacing(letterSpacing: TextUnit): ComposeTextBuilder {
        return style(ComposeTextStyle().letterSpacing(letterSpacing))
    }

    public fun baselineShift(baselineShift: BaselineShift): ComposeTextBuilder {
        return style(ComposeTextStyle().baselineShift(baselineShift))
    }

    public fun shadow(shadow: Shadow): ComposeTextBuilder {
        return style(ComposeTextStyle().shadow(shadow))
    }

    public fun link(link: LinkAnnotation): ComposeTextBuilder {
        return style(ComposeTextStyle().link(link))
    }

    public fun link(url: String): ComposeTextBuilder {
        return style(ComposeTextStyle().link(url))
    }

    public fun link(content: String, url: String): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().link(url))
    }

    public fun link(content: String, link: LinkAnnotation): ComposeTextBuilder {
        return literal(content, ComposeTextStyle().link(link))
    }

    public fun spanStyle(spanStyle: SpanStyle): ComposeTextBuilder {
        return style(ComposeTextStyle().spanStyle(spanStyle))
    }
}
