package dev.deftu.textile.discord

import dev.deftu.textile.Text
import dev.deftu.textile.TextRun
import dev.deftu.textile.render.TextRenderer

internal class MessageSplitter(private val renderer: TextRenderer, private val limit: Int) {
    private val chunks = mutableListOf<String>()
    private val pending = mutableListOf<TextRun>()

    // Rendering two pieces together never takes more characters than rendering them apart, so the
    // sum of the parts is a safe bound that avoids rendering the whole message for every run.
    private var pendingBound = 0

    init {
        require(limit > 0) { "limit must be positive, got $limit" }
    }

    fun split(text: Text): List<String> {
        text.forEachRun(::add)
        flush()
        return chunks
    }

    fun truncate(text: Text, ellipsis: String): String {
        val full = renderer.render(text)
        if (full.length <= limit) {
            return full
        }

        val runs = text.runs()
        var low = 0
        var high = limit
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (renderCut(runs, middle, ellipsis).length <= limit) low = middle else high = middle - 1
        }

        return renderCut(runs, low, ellipsis).also { result ->
            require(result.length <= limit) { "limit of $limit leaves no room for the ellipsis '$ellipsis'" }
        }
    }

    private fun renderCut(runs: List<TextRun>, length: Int, ellipsis: String): String {
        val kept = mutableListOf<TextRun>()
        var room = length
        for (run in runs) {
            val cut = if (run.content.length > room && isMarkup(run)) 0 else run.content.safeCut(room)
            if (cut > 0) {
                kept.add(TextRun(run.content.substring(0, cut), run.style))
            }

            room -= cut
            if (cut < run.content.length) {
                break
            }
        }

        val style = (kept.lastOrNull() ?: runs.first()).style.without(DiscordTextStyleProperties.MARKUP_KEY)
        kept.add(TextRun(ellipsis, style))
        return render(kept)
    }

    private fun add(run: TextRun) {
        var remaining = run
        while (remaining.content.isNotEmpty()) {
            if (tryAppend(remaining)) {
                return
            }

            val fits = if (isMarkup(run)) 0 else longestFit(remaining)
            if (fits == 0) {
                require(pending.isNotEmpty()) {
                    "'${remaining.content.take(16)}' does not fit within $limit characters once it is styled"
                }

                flush()
                continue
            }

            val breakAt = preferredBreak(remaining.content, fits)
            pending.add(TextRun(remaining.content.substring(0, breakAt), run.style))
            flush()
            remaining = TextRun(remaining.content.substring(breakAt).trimStart('\n', ' '), run.style)
        }
    }

    private fun tryAppend(run: TextRun): Boolean {
        // Markup and escapes only add characters.
        if (run.content.length > limit) {
            return false
        }

        val length = render(listOf(run)).length
        if (pendingBound + length > limit) {
            pendingBound = render(pending).length
            if (pendingBound + length > limit && render(pending + run).length > limit) {
                return false
            }
        }

        pending.add(run)
        pendingBound += length
        return true
    }

    private fun flush() {
        if (pending.isNotEmpty()) {
            chunks.add(render(pending))
            pending.clear()
            pendingBound = 0
        }
    }

    private fun longestFit(run: TextRun): Int {
        var low = 0
        var high = minOf(run.content.length, limit)
        while (low < high) {
            val middle = (low + high + 1) / 2
            val candidate = TextRun(run.content.substring(0, middle), run.style)
            if (render(pending + candidate).length <= limit) low = middle else high = middle - 1
        }

        return run.content.safeCut(low)
    }

    private fun preferredBreak(value: String, fits: Int): Int {
        if (fits >= value.length) {
            return fits
        }

        val whitespace = value.lastIndexOf('\n', fits - 1).takeIf { index -> index > 0 }
            ?: value.lastIndexOf(' ', fits - 1).takeIf { index -> index > 0 }
            ?: return fits

        return if (whitespace >= fits / 2) whitespace + 1 else fits
    }

    private fun render(runs: List<TextRun>): String {
        val root = Text.empty()
        for (run in runs) {
            root.append(Text.literal(run.content, run.style))
        }

        return renderer.render(root)
    }

    private fun isMarkup(run: TextRun): Boolean {
        return run.style.valueOf(DiscordTextStyleProperties.MARKUP_KEY) == true
    }

    /** At most [length] characters, without splitting a surrogate pair. */
    private fun String.safeCut(length: Int): Int {
        return when {
            length >= this.length -> this.length
            length > 0 && this[length - 1].isHighSurrogate() -> length - 1
            else -> length
        }
    }
}
