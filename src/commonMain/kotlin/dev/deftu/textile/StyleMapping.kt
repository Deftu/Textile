package dev.deftu.textile

/**
 * Turns the styles of one target into those of another.
 *
 * Properties without a mapping stay as they are, and they win over a mapped one with the same key.
 */
public class StyleMapping private constructor(private val entries: List<Entry<*>>) {
    public companion object {
        public operator fun invoke(block: Builder.() -> Unit): StyleMapping {
            return Builder().apply(block).build()
        }
    }

    @TextBuilderDsl
    public class Builder {
        private val entries = mutableListOf<Entry<*>>()

        /**
         * Replaces [source] with what [transform] returns, or drops it for `null`. Text that drops a
         * property still inherits the mapped value of its parent.
         *
         * Mapping the same [source] again adds another property. The last one wins on conflict.
         */
        public fun <T> map(source: TextStyle.PropertyKey<T>, transform: (T) -> TextStyle.Property<*>?): Builder {
            entries.add(Entry(source, transform))
            return this
        }

        public fun <T> map(source: TextStyle.PropertyKey<T>, target: TextStyle.PropertyKey<T>): Builder {
            return map(source) { value -> TextStyle.Property(target, value) }
        }

        public fun build(): StyleMapping {
            return StyleMapping(entries.toList())
        }
    }

    private class Entry<T>(val source: TextStyle.PropertyKey<T>, private val transform: (T) -> TextStyle.Property<*>?) {
        fun map(style: TextStyle): TextStyle.Property<*>? {
            return style[source]?.let { property -> transform(property.value) }
        }
    }

    private val sources = entries.map { entry -> entry.source }.toTypedArray()

    /** If [style] has nothing to map, the result is [style]. */
    public fun apply(style: TextStyle): TextStyle {
        if (sources.none { source -> source in style }) {
            return style
        }

        val mapped = TextStyle.of(entries.mapNotNull { entry -> entry.map(style) })
        return style.without(*sources).inheritFrom(mapped)
    }
}
