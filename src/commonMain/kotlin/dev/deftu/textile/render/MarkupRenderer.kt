package dev.deftu.textile.render

import dev.deftu.textile.Text
import dev.deftu.textile.TextRun
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmOverloads

/** Renders text for any target that puts delimiters around content, as described by a [StyleSyntax]. */
public class MarkupRenderer @JvmOverloads public constructor(
    private val syntax: StyleSyntax,
    private val mode: CollapseMode = CollapseMode.AUTO
) : TextRenderer {
    private val openingOrder = Comparator<TextStyle.Property<*>> { first, second ->
        val byOrder = syntax.order(first.key).compareTo(syntax.order(second.key))
        if (byOrder != 0) byOrder else first.key.id.compareTo(second.key.id)
    }

    override fun render(text: Text): String {
        val pass = Pass(isScoped(text))
        text.forEachRun(pass::write)
        return pass.finish()
    }

    private fun isScoped(text: Text): Boolean {
        if (mode != CollapseMode.AUTO) {
            return mode == CollapseMode.SCOPED
        }

        var isCloseable = false
        text.forEachRun { run ->
            isCloseable = isCloseable || run.style.properties.any { property ->
                syntax.handles(property.key) && syntax.close(property) != null
            }
        }

        return isCloseable
    }

    private inner class Pass(private val isScoped: Boolean) {
        private val builder = StringBuilder()

        // Held back so that closing codes and line prefixes end up on the line they belong to.
        private val trailingLines = StringBuilder()

        private val open = ArrayList<TextStyle.Property<*>>()
        private val writtenOnce = mutableSetOf<TextStyle.PropertyKey<*>>()
        private var atLineStart = true

        private var sortedStyle = TextStyle.EMPTY
        private var sorted = emptyList<TextStyle.Property<*>>()

        fun write(run: TextRun) {
            val next = sort(run.style)
            val content = syntax.escape(run.content, run.style)
            val body = content.trimEnd('\n')

            if (body.isNotEmpty()) {
                closeOutdated(next)
                builder.append(trailingLines)
                trailingLines.setLength(0)
                if (atLineStart) {
                    writePrefixes(builder, next)
                    atLineStart = false
                }

                openMissing(next)
                writeLines(body, next)
                if (isScoped) {
                    closeAll()
                }
            }

            repeat(content.length - body.length) {
                if (atLineStart) {
                    writePrefixes(trailingLines, next)
                }

                trailingLines.append('\n')
                atLineStart = true
            }
        }

        fun finish(): String {
            closeAll()
            return builder.append(trailingLines).toString()
        }

        private fun sort(style: TextStyle): List<TextStyle.Property<*>> {
            if (style !== sortedStyle) {
                sortedStyle = style
                sorted = style.properties.filter { property -> syntax.handles(property.key) }.sortedWith(openingOrder)
            }

            return sorted
        }

        private fun closeOutdated(next: List<TextStyle.Property<*>>) {
            if (writtenOnce.isNotEmpty()) {
                writtenOnce.removeAll { key -> next.none { property -> property.key == key } }
            }

            if (open.isEmpty() || open == next) {
                return
            }

            val opensMore = next.any { property -> property !in open && syntax.open(property) != null }
            val changesLines = open.any { property -> property !in next && syntax.linePrefix(property) != null } ||
                next.any { property -> property !in open && syntax.linePrefix(property) != null }

            val closing = BooleanArray(open.size) { index ->
                val property = open[index]
                property !in next || changesLines || (opensMore && syntax.isLiteral(property))
            }

            spreadInterruptions(closing)
            for (index in open.indices.reversed()) {
                if (!closing[index]) {
                    continue
                }

                val property = open[index]
                val code = syntax.close(property)
                if (code != null || property !in next) {
                    code?.let(builder::append)
                    open.removeAt(index)
                }
            }
        }

        private fun spreadInterruptions(closing: BooleanArray) {
            var changed = true
            while (changed) {
                changed = false
                for (index in closing.indices) {
                    if (!closing[index] || syntax.close(open[index]) == null) {
                        continue
                    }

                    for (other in closing.indices) {
                        if (!closing[other] && syntax.interrupts(open[index], open[other], other > index)) {
                            closing[other] = true
                            changed = true
                        }
                    }
                }
            }
        }

        private fun openMissing(next: List<TextStyle.Property<*>>) {
            for (property in next) {
                if (property !in open) {
                    syntax.open(property)?.let(builder::append)
                    open.add(property)
                }
            }
        }

        private fun closeAll() {
            for (index in open.indices.reversed()) {
                val code = syntax.close(open[index]) ?: continue
                builder.append(code)
                open.removeAt(index)
            }
        }

        private fun writeLines(body: String, style: List<TextStyle.Property<*>>) {
            var start = 0
            while (true) {
                val newline = body.indexOf('\n', start)
                if (newline == -1) {
                    builder.append(body, start, body.length)
                    return
                }

                builder.append(body, start, newline + 1)
                writePrefixes(builder, style)
                start = newline + 1
            }
        }

        private fun writePrefixes(target: StringBuilder, style: List<TextStyle.Property<*>>) {
            for (property in style) {
                val prefix = syntax.linePrefix(property) ?: continue
                if (prefix.perLine || writtenOnce.add(property.key)) {
                    target.append(prefix.value)
                }
            }
        }
    }
}
