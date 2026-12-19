//? if >=1.20 {
package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink
import java.util.Optional

internal object FormattedSequences {
    fun read(sequence: FormattedCharSequence): Text {
        val reader = Reader()
        sequence.accept(reader)
        return reader.finish()
    }

    fun read(text: FormattedText): Text {
        val reader = Reader()
        //? if >=26.4 {
        /*text.visit(reader, Unit, Style.EMPTY)
        *///?} else {
        text.visit(reader, Style.EMPTY)
        //?}
        return reader.finish()
    }

    fun mapStyles(sequence: FormattedCharSequence, transform: (Style) -> Style): FormattedCharSequence {
        return FormattedCharSequence { sink -> sequence.accept(StyleMapper(transform, sink)) }
    }

    private class StyleMapper(
        private val transform: (Style) -> Style,
        private val sink: FormattedCharSink
    ) : FormattedCharSink {
        private var source: Style? = null
        private var mapped = Style.EMPTY

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            if (style !== source) {
                source = style
                mapped = transform(style)
            }

            return sink.accept(index, mapped, codepoint)
        }
    }

    private class Reader : FormattedCharSink, FormattedText.StyledContentConsumer<Unit> {
        private val result = Text.empty()
        private val content = StringBuilder()
        private var contentStyle = Style.EMPTY

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            startStyle(style)
            content.appendCodePoint(codepoint)
            return true
        }

        override fun accept(style: Style, contents: String): Optional<Unit> {
            startStyle(style)
            content.append(contents)
            return Optional.empty()
        }

        fun finish(): Text {
            flush()
            return result
        }

        private fun startStyle(style: Style) {
            if (style != contentStyle) {
                flush()
                contentStyle = style
            }
        }

        private fun flush() {
            if (content.isNotEmpty()) {
                result.append(Text.literal(content.toString(), VanillaStyles.wrap(contentStyle)))
                content.setLength(0)
            }
        }
    }
}
//?}
