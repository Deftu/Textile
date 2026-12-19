package dev.deftu.textile

import kotlin.concurrent.Volatile
import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

/**
 * An immutable set of properties, such as bold or a colour. It holds no markup or escape codes.
 *
 * Keys are namespaced, and a renderer skips the namespaces it does not know.
 */
public class TextStyle private constructor(
    private val values: Map<PropertyKey<*>, Property<*>>
) {
    public companion object {
        @JvmField
        public val EMPTY: TextStyle = TextStyle(emptyMap())

        @JvmStatic
        public fun of(vararg properties: Property<*>): TextStyle {
            return of(properties.asIterable())
        }

        @JvmStatic
        public fun of(properties: Iterable<Property<*>>): TextStyle {
            val values = LinkedHashMap<PropertyKey<*>, Property<*>>()
            for (property in properties) {
                values[property.key] = property
            }

            return if (values.isEmpty()) EMPTY else TextStyle(values)
        }
    }

    /** Keys with the same [namespace] and [name] are equal, so they must agree on the value type. */
    public class PropertyKey<T>(
        public val namespace: String,
        public val name: String
    ) {
        public val id: String = "$namespace:$name"

        override fun equals(other: Any?): Boolean {
            return this === other || (other is PropertyKey<*> && id == other.id)
        }

        override fun hashCode(): Int {
            return id.hashCode()
        }

        override fun toString(): String {
            return id
        }
    }

    public class Property<T>(
        public val key: PropertyKey<T>,
        public val value: T
    ) {
        override fun equals(other: Any?): Boolean {
            return this === other || (other is Property<*> && key == other.key && value == other.value)
        }

        override fun hashCode(): Int {
            return 31 * key.hashCode() + value.hashCode()
        }

        override fun toString(): String {
            return "${key.id}=$value"
        }
    }

    @Volatile
    private var sortedProperties: List<Property<*>>? = null

    /** Ordered by key id. */
    public val properties: List<Property<*>>
        get() = sortedProperties
            ?: values.values.sortedBy { property -> property.key.id }.also { sorted -> sortedProperties = sorted }

    public val keys: Set<PropertyKey<*>>
        get() = values.keys

    public fun isEmpty(): Boolean {
        return values.isEmpty()
    }

    public fun isNotEmpty(): Boolean {
        return values.isNotEmpty()
    }

    // A property is only ever stored under its own key.
    @Suppress("UNCHECKED_CAST")
    public operator fun <T> get(key: PropertyKey<T>): Property<T>? {
        return values[key] as? Property<T>
    }

    public fun <T> valueOf(key: PropertyKey<T>): T? {
        return get(key)?.value
    }

    public operator fun contains(key: PropertyKey<*>): Boolean {
        return key in values
    }

    /** The given properties win on conflict. */
    public fun with(vararg properties: Property<*>): TextStyle {
        if (properties.isEmpty()) {
            return this
        }

        val values = LinkedHashMap(this.values)
        for (property in properties) {
            values[property.key] = property
        }

        return TextStyle(values)
    }

    public fun without(vararg keys: PropertyKey<*>): TextStyle {
        if (keys.isEmpty() || values.isEmpty()) {
            return this
        }

        val values = LinkedHashMap(this.values)
        var removed = false
        for (key in keys) {
            if (values.remove(key) != null) {
                removed = true
            }
        }

        if (!removed) {
            return this
        }

        return if (values.isEmpty()) EMPTY else TextStyle(values)
    }

    public fun filter(predicate: (Property<*>) -> Boolean): TextStyle {
        if (values.isEmpty()) {
            return this
        }

        val values = this.values.filterValues(predicate)
        return when {
            values.size == this.values.size -> this
            values.isEmpty() -> EMPTY
            else -> TextStyle(values)
        }
    }

    /** This style, with everything it does not declare taken from [parent]. */
    public fun inheritFrom(parent: TextStyle): TextStyle {
        if (parent.values.isEmpty() || parent === this) {
            return this
        }

        if (values.isEmpty()) {
            return parent
        }

        val values = LinkedHashMap(parent.values)
        values.putAll(this.values)
        return if (values.size == this.values.size) this else TextStyle(values)
    }

    public fun overriddenBy(other: TextStyle): TextStyle {
        return other.inheritFrom(this)
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is TextStyle && values == other.values)
    }

    override fun hashCode(): Int {
        return values.hashCode()
    }

    override fun toString(): String {
        return properties.joinToString(prefix = "Style[", postfix = "]")
    }
}
