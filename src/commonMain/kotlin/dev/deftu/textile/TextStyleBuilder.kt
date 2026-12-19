package dev.deftu.textile

import kotlin.jvm.JvmField

/** Anything that can produce a [TextStyle], so APIs accept `AnsiTextStyle().bold()` directly. */
public fun interface TextStyleBuilder {
    public companion object {
        @JvmField
        public val EMPTY: TextStyleBuilder = TextStyleBuilder { TextStyle.EMPTY }
    }

    public fun build(): TextStyle
}
