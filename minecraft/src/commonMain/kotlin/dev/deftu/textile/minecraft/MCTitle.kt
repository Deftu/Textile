package dev.deftu.textile.minecraft

import dev.deftu.textile.Text
import kotlin.jvm.JvmOverloads

/** Large text in the middle of the screen, with a smaller line under it. Times are in ticks, 20 a second. */
public data class MCTitle @JvmOverloads public constructor(
    public val title: Text,
    public val subtitle: Text = Text.empty(),
    public val fadeIn: Int = DEFAULT_FADE_IN,
    public val stay: Int = DEFAULT_STAY,
    public val fadeOut: Int = DEFAULT_FADE_OUT
) {
    public companion object {
        public const val DEFAULT_FADE_IN: Int = 10
        public const val DEFAULT_STAY: Int = 70
        public const val DEFAULT_FADE_OUT: Int = 20
    }

    init {
        require(fadeIn >= 0 && stay >= 0 && fadeOut >= 0) {
            "Title times can't be negative: fadeIn=$fadeIn, stay=$stay, fadeOut=$fadeOut"
        }
    }
}
