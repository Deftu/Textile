//? if >=1.20 {
package dev.deftu.textile.minecraft.platform

/**
 * What a piece of text should say instead.
 *
 * Every character of [text] takes the style of the original character whose index is at the same
 * position in [sources].
 */
public class TextReplacement(
    public val text: String,
    internal val sources: IntArray
) {
    public companion object {
        /** Replaces every [target] in [source]. `null` if there is none. */
        @JvmStatic
        public fun replaceAll(source: CharSequence, target: String, replacement: String): TextReplacement? {
            require(target.isNotEmpty()) { "target must not be empty" }

            var match = source.indexOf(target)
            if (match == -1) {
                return null
            }

            val sources = IntArray(source.length + countOf(source, target) * (replacement.length - target.length))
            val text = StringBuilder(sources.size)
            var start = 0
            while (match != -1) {
                keep(source, start, match, text, sources)
                for (index in replacement.indices) {
                    sources[text.length + index] = match + minOf(index, target.length - 1)
                }

                text.append(replacement)
                start = match + target.length
                match = source.indexOf(target, start)
            }

            keep(source, start, source.length, text, sources)
            return TextReplacement(text.toString(), sources)
        }

        private fun countOf(source: CharSequence, target: String): Int {
            var count = 0
            var match = source.indexOf(target)
            while (match != -1) {
                count++
                match = source.indexOf(target, match + target.length)
            }

            return count
        }

        private fun keep(source: CharSequence, start: Int, end: Int, text: StringBuilder, sources: IntArray) {
            for (index in start until end) {
                sources[text.length] = index
                text.append(source[index])
            }
        }
    }

    init {
        require(text.length == sources.size) {
            "Expected one source per character, got ${sources.size} for ${text.length}"
        }
    }
}
//?}
