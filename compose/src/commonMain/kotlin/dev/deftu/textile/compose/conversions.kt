package dev.deftu.textile.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import dev.deftu.textile.StyleMapping
import dev.deftu.textile.Text

private val UNSTYLED = SpanStyle()

/** Only shows Compose styles. Use [Text.mapStyles] first for text made for another target. */
public fun Text.toAnnotatedString(): AnnotatedString {
    return buildAnnotatedString {
        // Kept open across runs, so that a link with several styles in it stays one link.
        var openLink: LinkAnnotation? = null
        forEachRun { run ->
            val style = ComposeTextStyle.from(run.style)
            if (style.link != openLink) {
                if (openLink != null) {
                    pop()
                }

                style.link?.let(::pushLink)
                openLink = style.link
            }

            val spanStyle = style.toSpanStyle()
            if (spanStyle == UNSTYLED) {
                append(run.content)
            } else {
                withStyle(spanStyle) { append(run.content) }
            }
        }

        if (openLink != null) {
            pop()
        }
    }
}

/**
 * Converts [text] once, and again only when [text] or [mapping] is another one.
 *
 * It does not notice changes inside a mutable text, or another game language. Use the overload with
 * keys for those.
 */
@Composable
public fun rememberAnnotatedString(text: Text, mapping: StyleMapping? = null): AnnotatedString {
    return remember(text, mapping) { convert(text, mapping) }
}

/** Also converts again when one of [keys] changes. */
@Composable
public fun rememberAnnotatedString(text: Text, mapping: StyleMapping?, vararg keys: Any?): AnnotatedString {
    return remember(text, mapping, *keys) { convert(text, mapping) }
}

private fun convert(text: Text, mapping: StyleMapping?): AnnotatedString {
    val mapped = if (mapping == null) text else text.mapStyles(mapping)
    return mapped.toAnnotatedString()
}
