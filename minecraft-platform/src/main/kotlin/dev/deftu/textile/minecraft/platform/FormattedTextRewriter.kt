//? if >=1.20 {
package dev.deftu.textile.minecraft.platform

import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink
import java.util.Optional

/**
 * Changes what drawn text says and keeps the style of every character.
 *
 * Can run on every frame. Text the [replacer] leaves alone comes back as the same object without an
 * allocation, and replaced text is only rebuilt when it or its replacement changes.
 */
public class FormattedTextRewriter(private val replacer: TextReplacer) {
    private companion object {
        private const val CACHE_SIZE = 256
        private const val INITIAL_BUFFER_SIZE = 128
        private const val MAX_KEPT_BUFFER_SIZE = 8192
    }

    private val buffers = ThreadLocal.withInitial(::PlainBuffer)
    private val sequences = Cache<FormattedCharSequence>()
    private val texts = Cache<FormattedText>()

    public fun rewrite(sequence: FormattedCharSequence): FormattedCharSequence {
        val plain = buffers.get().read(sequence)
        val length = plain.length
        val replacement = replacer.replace(plain) ?: return sequence
        sequences.get(sequence, replacement)?.let { cached -> return cached }

        val styles = StyleCollector(length)
        sequence.accept(styles)
        return sequences.put(sequence, replacement, RewrittenSequence(replacement, styles.styles))
    }

    public fun rewrite(text: FormattedText): FormattedText {
        val plain = buffers.get().read(text)
        val length = plain.length
        val replacement = replacer.replace(plain) ?: return text
        texts.get(text, replacement)?.let { cached -> return cached }

        val styles = StyleCollector(length)
        visit(text, styles)
        return texts.put(text, replacement, compose(replacement, styles.styles))
    }

    private fun compose(replacement: TextReplacement, styles: Array<Style>): FormattedText {
        val text = replacement.text
        val sources = replacement.sources
        val parts = ArrayList<FormattedText>()
        var start = 0
        while (start < text.length) {
            val style = styles[sources[start]]
            var end = start + 1
            while (end < text.length && styles[sources[end]] === style) {
                end++
            }

            parts.add(FormattedText.of(text.substring(start, end), style))
            start = end
        }

        return FormattedText.composite(parts)
    }

    private fun visit(text: FormattedText, consumer: FormattedText.StyledContentConsumer<Unit>) {
        //? if >=26.4 {
        /*text.visit(consumer, Unit, Style.EMPTY)
        *///?} else {
        text.visit(consumer, Style.EMPTY)
        //?}
    }

    /** A hit needs the same source and the same replacement, so text that changed never gets old output. */
    private class Cache<T : Any> {
        private class Entry<T>(val source: T, val replacement: TextReplacement, val result: T)

        private val entries = arrayOfNulls<Entry<T>>(CACHE_SIZE)

        fun get(source: T, replacement: TextReplacement): T? {
            val entry = entries[slot(source)]
            return if (entry != null && entry.source === source && entry.replacement === replacement) entry.result else null
        }

        fun put(source: T, replacement: TextReplacement, result: T): T {
            entries[slot(source)] = Entry(source, replacement, result)
            return result
        }

        private fun slot(source: T): Int {
            return System.identityHashCode(source) and (CACHE_SIZE - 1)
        }
    }

    private class PlainBuffer : FormattedCharSink, FormattedText.StyledContentConsumer<Unit> {
        private var text = StringBuilder(INITIAL_BUFFER_SIZE)

        fun read(sequence: FormattedCharSequence): CharSequence {
            reset()
            sequence.accept(this)
            return text
        }

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            text.appendCodePoint(codepoint)
            return true
        }

        override fun accept(style: Style, contents: String): Optional<Unit> {
            text.append(contents)
            return Optional.empty()
        }

        fun reset(): StringBuilder {
            if (text.capacity() > MAX_KEPT_BUFFER_SIZE) {
                text = StringBuilder(INITIAL_BUFFER_SIZE)
            } else {
                text.setLength(0)
            }

            return text
        }
    }

    private fun PlainBuffer.read(formatted: FormattedText): CharSequence {
        val text = reset()
        visit(formatted, this)
        return text
    }

    private class StyleCollector(length: Int) : FormattedCharSink, FormattedText.StyledContentConsumer<Unit> {
        val styles: Array<Style> = Array(length) { Style.EMPTY }
        private var count = 0

        override fun accept(index: Int, style: Style, codepoint: Int): Boolean {
            repeat(Character.charCount(codepoint)) {
                styles[count++] = style
            }

            return true
        }

        override fun accept(style: Style, contents: String): Optional<Unit> {
            styles.fill(style, count, count + contents.length)
            count += contents.length
            return Optional.empty()
        }
    }

    private class RewrittenSequence(
        replacement: TextReplacement,
        private val styles: Array<Style>
    ) : FormattedCharSequence {
        private val text = replacement.text
        private val sources = replacement.sources

        override fun accept(sink: FormattedCharSink): Boolean {
            var index = 0
            while (index < text.length) {
                val codepoint = text.codePointAt(index)
                if (!sink.accept(index, styles[sources[index]], codepoint)) {
                    return false
                }

                index += Character.charCount(codepoint)
            }

            return true
        }
    }
}
//?}
