package dev.deftu.textile.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder

/** `null` inherits from the surrounding text, `false` turns a style off. */
public data class ComposeTextStyle(
    public val color: Color? = null,
    public val background: Color? = null,
    public val fontSize: TextUnit? = null,
    public val fontWeight: FontWeight? = null,
    public val fontStyle: FontStyle? = null,
    public val fontFamily: FontFamily? = null,
    public val letterSpacing: TextUnit? = null,
    public val baselineShift: BaselineShift? = null,
    public val shadow: Shadow? = null,
    public val isUnderlined: Boolean? = null,
    public val isStrikethrough: Boolean? = null,
    public val link: LinkAnnotation? = null,
    /** For everything without a property of its own. The other properties win over it. */
    public val spanStyle: SpanStyle? = null
) : TextStyleBuilder {
    public companion object {
        public fun from(style: TextStyle): ComposeTextStyle {
            return ComposeTextStyle(
                color = style.valueOf(ComposeTextStyleProperties.COLOR_KEY),
                background = style.valueOf(ComposeTextStyleProperties.BACKGROUND_KEY),
                fontSize = style.valueOf(ComposeTextStyleProperties.FONT_SIZE_KEY),
                fontWeight = style.valueOf(ComposeTextStyleProperties.FONT_WEIGHT_KEY),
                fontStyle = style.valueOf(ComposeTextStyleProperties.FONT_STYLE_KEY),
                fontFamily = style.valueOf(ComposeTextStyleProperties.FONT_FAMILY_KEY),
                letterSpacing = style.valueOf(ComposeTextStyleProperties.LETTER_SPACING_KEY),
                baselineShift = style.valueOf(ComposeTextStyleProperties.BASELINE_SHIFT_KEY),
                shadow = style.valueOf(ComposeTextStyleProperties.SHADOW_KEY),
                isUnderlined = style.valueOf(ComposeTextStyleProperties.UNDERLINED_KEY),
                isStrikethrough = style.valueOf(ComposeTextStyleProperties.STRIKETHROUGH_KEY),
                link = style.valueOf(ComposeTextStyleProperties.LINK_KEY),
                spanStyle = style.valueOf(ComposeTextStyleProperties.SPAN_STYLE_KEY)
            )
        }
    }

    public fun color(color: Color?): ComposeTextStyle {
        return copy(color = color)
    }

    public fun background(background: Color?): ComposeTextStyle {
        return copy(background = background)
    }

    public fun fontSize(fontSize: TextUnit?): ComposeTextStyle {
        return copy(fontSize = fontSize)
    }

    public fun fontWeight(fontWeight: FontWeight?): ComposeTextStyle {
        return copy(fontWeight = fontWeight)
    }

    public fun fontStyle(fontStyle: FontStyle?): ComposeTextStyle {
        return copy(fontStyle = fontStyle)
    }

    public fun fontFamily(fontFamily: FontFamily?): ComposeTextStyle {
        return copy(fontFamily = fontFamily)
    }

    public fun letterSpacing(letterSpacing: TextUnit?): ComposeTextStyle {
        return copy(letterSpacing = letterSpacing)
    }

    public fun baselineShift(baselineShift: BaselineShift?): ComposeTextStyle {
        return copy(baselineShift = baselineShift)
    }

    public fun shadow(shadow: Shadow?): ComposeTextStyle {
        return copy(shadow = shadow)
    }

    /** Sets the font weight to bold or normal. */
    public fun bold(enabled: Boolean? = true): ComposeTextStyle {
        return fontWeight(enabled?.let { if (it) FontWeight.Bold else FontWeight.Normal })
    }

    /** Sets the font style to italic or normal. */
    public fun italic(enabled: Boolean? = true): ComposeTextStyle {
        return fontStyle(enabled?.let { if (it) FontStyle.Italic else FontStyle.Normal })
    }

    public fun underlined(enabled: Boolean? = true): ComposeTextStyle {
        return copy(isUnderlined = enabled)
    }

    public fun strikethrough(enabled: Boolean? = true): ComposeTextStyle {
        return copy(isStrikethrough = enabled)
    }

    public fun link(link: LinkAnnotation?): ComposeTextStyle {
        return copy(link = link)
    }

    public fun link(url: String): ComposeTextStyle {
        return link(LinkAnnotation.Url(url))
    }

    public fun spanStyle(spanStyle: SpanStyle?): ComposeTextStyle {
        return copy(spanStyle = spanStyle)
    }

    /** Everything but [link], which Compose keeps outside of its styles. */
    public fun toSpanStyle(): SpanStyle {
        val own = SpanStyle(
            color = color ?: Color.Unspecified,
            fontSize = fontSize ?: TextUnit.Unspecified,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing ?: TextUnit.Unspecified,
            baselineShift = baselineShift,
            background = background ?: Color.Unspecified,
            textDecoration = textDecoration(),
            shadow = shadow
        )
        return spanStyle?.merge(own) ?: own
    }

    override fun build(): TextStyle {
        val properties = mutableListOf<TextStyle.Property<*>>()
        color?.let { value -> properties.add(ComposeTextStyleProperties.color(value)) }
        background?.let { value -> properties.add(ComposeTextStyleProperties.background(value)) }
        fontSize?.let { value -> properties.add(ComposeTextStyleProperties.fontSize(value)) }
        fontWeight?.let { value -> properties.add(ComposeTextStyleProperties.fontWeight(value)) }
        fontStyle?.let { value -> properties.add(ComposeTextStyleProperties.fontStyle(value)) }
        fontFamily?.let { value -> properties.add(ComposeTextStyleProperties.fontFamily(value)) }
        letterSpacing?.let { value -> properties.add(ComposeTextStyleProperties.letterSpacing(value)) }
        baselineShift?.let { value -> properties.add(ComposeTextStyleProperties.baselineShift(value)) }
        shadow?.let { value -> properties.add(ComposeTextStyleProperties.shadow(value)) }
        isUnderlined?.let { value -> properties.add(ComposeTextStyleProperties.underlined(value)) }
        isStrikethrough?.let { value -> properties.add(ComposeTextStyleProperties.strikethrough(value)) }
        link?.let { value -> properties.add(ComposeTextStyleProperties.link(value)) }
        spanStyle?.let { value -> properties.add(ComposeTextStyleProperties.spanStyle(value)) }
        return TextStyle.of(properties)
    }

    private fun textDecoration(): TextDecoration? {
        if (isUnderlined == null && isStrikethrough == null) {
            return null
        }

        val decorations = buildList {
            if (isUnderlined == true) add(TextDecoration.Underline)
            if (isStrikethrough == true) add(TextDecoration.LineThrough)
        }
        return TextDecoration.combine(decorations)
    }
}
